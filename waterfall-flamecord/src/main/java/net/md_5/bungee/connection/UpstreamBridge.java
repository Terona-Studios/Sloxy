package net.md_5.bungee.connection;

import com.google.common.base.Preconditions;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.CheckManager;
import io.netty.channel.Channel;
import java.net.SocketAddress;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.ServerConnection;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.Util;
import net.md_5.bungee.ServerConnection.KeepAliveData;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.event.AsyncChatEvent;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.event.CustomClickEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.event.ResourcePackStatusEvent;
import net.md_5.bungee.api.event.SettingsChangedEvent;
import net.md_5.bungee.api.event.TabCompleteEvent;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.netty.PacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.PacketWrapper;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.packet.Chat;
import net.md_5.bungee.protocol.packet.ClientChat;
import net.md_5.bungee.protocol.packet.ClientChatAcknowledgement;
import net.md_5.bungee.protocol.packet.ClientCommand;
import net.md_5.bungee.protocol.packet.ClientSettings;
import net.md_5.bungee.protocol.packet.CookieResponse;
import net.md_5.bungee.protocol.packet.CustomClickAction;
import net.md_5.bungee.protocol.packet.KeepAlive;
import net.md_5.bungee.protocol.packet.LoginAcknowledged;
import net.md_5.bungee.protocol.packet.LoginPayloadResponse;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.protocol.packet.ResourcePackResponse;
import net.md_5.bungee.protocol.packet.StartConfiguration;
import net.md_5.bungee.protocol.packet.TabCompleteRequest;
import net.md_5.bungee.protocol.packet.TabCompleteResponse;
import net.md_5.bungee.protocol.packet.UnsignedClientCommand;
import net.md_5.bungee.protocol.util.TagUtil;
import net.md_5.bungee.util.AllowedCharacters;

public class UpstreamBridge extends PacketHandler {
   private final ProxyServer bungee;
   private final UserConnection con;
   private long lastTabCompletion = -1L;
   private final UpstreamBridge.SerialQueue<UpstreamBridge.PendingChat> asyncChatQueue = new UpstreamBridge.SerialQueue<>();

   public UpstreamBridge(ProxyServer bungee, UserConnection con) {
      this.bungee = bungee;
      this.con = con;
      con.getTabListHandler().onConnect();
   }

   private void fireAsyncChat(UpstreamBridge.PendingChat pending) {
      AsyncChatEvent asyncEvent = new AsyncChatEvent(
         this.con,
         pending.server,
         pending.chatEvent.getMessage(),
         (result, error) -> this.con.getCh().scheduleIfNecessary(() -> this.completeAsyncChat(pending, result, error))
      );
      this.bungee.getPluginManager().callEvent(asyncEvent);
   }

   private void completeAsyncChat(UpstreamBridge.PendingChat pending, AsyncChatEvent result, Throwable error) {
      try {
         if (error != null) {
            this.con.getCh().getHandle().pipeline().fireExceptionCaught(error);
            return;
         }

         if (result == null) {
            return;
         }

         if (!this.con.isConnected()) {
            return;
         }

         if (this.con.getServer() != pending.server) {
            return;
         }

         if (!pending.server.isConnected()) {
            return;
         }

         if (result.isCancelled()) {
            return;
         }

         String message = pending.chatEvent.getMessage();
         if (!pending.chatEvent.isCommand() || !this.bungee.getPluginManager().dispatchCommand(this.con, message.substring(1))) {
            if (pending.packet instanceof Chat) {
               ((Chat)pending.packet).setMessage(message);
            }

            pending.server.unsafe().sendPacket(pending.packet);
            return;
         }

         if (pending.packet instanceof ClientCommand clientCommand
            && clientCommand.isSigned()
            && clientCommand.getSeenMessages() != null
            && this.con.getPendingConnection().getVersion() >= 761) {
            pending.server.unsafe().sendPacket(new ClientChatAcknowledgement(clientCommand.getSeenMessages().getOffset()));
         }
      } finally {
         Optional<UpstreamBridge.PendingChat> next = this.asyncChatQueue.complete(pending);
         if (next.isPresent()) {
            this.fireAsyncChat(next.get());
         }
      }
   }

   public void exception(Throwable t) throws Exception {
      this.con.disconnect(Util.exception(t));
   }

   public void disconnected(ChannelWrapper channel) throws Exception {
      PlayerDisconnectEvent event = new PlayerDisconnectEvent(this.con);
      this.bungee.getPluginManager().callEvent(event);
      this.con.getTabListHandler().onDisconnect();
      BungeeCord.getInstance().removeConnection(this.con);
      if (this.con.getServer() != null) {
         this.con.getServer().disconnect("Quitting");
      }
   }

   public void writabilityChanged(ChannelWrapper channel) throws Exception {
      if (this.con.getServer() != null) {
         Channel server = this.con.getServer().getCh().getHandle();
         if (channel.getHandle().isWritable()) {
            server.config().setAutoRead(true);
         } else {
            server.config().setAutoRead(false);
         }
      }
   }

   public boolean shouldHandle(PacketWrapper packet) throws Exception {
      return this.con.getServer() != null
         || packet.packet instanceof PluginMessage
         || packet.packet instanceof CookieResponse
         || packet.packet instanceof LoginPayloadResponse;
   }

   public void handle(PacketWrapper packet) throws Exception {
      ServerConnection server = this.con.getServer();
      if (server != null && server.isConnected()) {
         Protocol serverEncode = server.getCh().getEncodeProtocol();
         if (packet.protocol != serverEncode) {
            return;
         }

         server.getCh().write(packet);
      }
   }

   public void handle(KeepAlive alive) throws Exception {
      if (this.con.getServer() == null) {
         throw CancelSendSignal.INSTANCE;
      } else {
         KeepAliveData keepAliveData = (KeepAliveData)this.con.getServer().getKeepAlives().peek();
         if (keepAliveData != null && alive.getRandomId() == keepAliveData.getId()) {
            Preconditions.checkState(keepAliveData == this.con.getServer().getKeepAlives().poll(), "keepalive queue mismatch");
            int newPing = (int)(System.currentTimeMillis() - keepAliveData.getTime());
            this.con.getTabListHandler().onPingChange(newPing);
            this.con.setPing(newPing);
         } else {
            throw CancelSendSignal.INSTANCE;
         }
      }
   }

   public void handle(Chat chat) throws Exception {
      this.handleChat(chat.getMessage(), chat);
      throw CancelSendSignal.INSTANCE;
   }

   public void handle(ClientChat chat) throws Exception {
      this.handleChat(chat.getMessage(), chat);
      throw CancelSendSignal.INSTANCE;
   }

   public void handle(ClientCommand command) throws Exception {
      this.handleChat("/" + command.getCommand(), command);
      throw CancelSendSignal.INSTANCE;
   }

   public void handle(UnsignedClientCommand command) throws Exception {
      this.handleChat("/" + command.getCommand(), command);
      throw CancelSendSignal.INSTANCE;
   }

   private void handleChat(String message, DefinedPacket packet) {
      int index = 0;

      for (int length = message.length(); index < length; index++) {
         char c = message.charAt(index);
         if (!AllowedCharacters.isChatAllowedCharacter(c)) {
            this.con.disconnect(this.bungee.getTranslation("illegal_chat_characters", new Object[]{Util.unicode(c)}));
            throw CancelSendSignal.INSTANCE;
         }
      }

      CheckManager checkManager = FlameCord.getInstance().getCheckManager();
      SocketAddress socketAddress = this.con.getSocketAddress();
      if (checkManager.getFastChatCheck().isChattingTooFast(socketAddress)) {
         this.con.disconnect(this.bungee.getTranslation("antibot_fastchat", new Object[0]));
         throw CancelSendSignal.INSTANCE;
      } else {
         boolean isCommand = message.length() > 0 && message.charAt(0) == '/';
         if (checkManager.getFastChatCheck().isCommandRepetitive(socketAddress, message, isCommand)) {
            if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotFastChatRepetitionKick()) {
               this.con.disconnect(this.bungee.getTranslation("antibot_fastchat", new Object[0]));
               throw CancelSendSignal.INSTANCE;
            } else {
               this.con.sendMessage(this.bungee.getTranslation("antibot_fastchat_cancel", new Object[0]));
               throw CancelSendSignal.INSTANCE;
            }
         } else if (checkManager.getPasswordCheck().check(socketAddress, message)) {
            this.con
               .disconnect(
                  this.bungee.getTranslation("antibot_password", new Object[]{FlameCord.getInstance().getFlameCordConfiguration().getAntibotPasswordLimit()})
               );
            throw CancelSendSignal.INSTANCE;
         } else {
            ServerConnection server = this.con.getServer();
            if (server != null && server.isConnected()) {
               ChatEvent chatEvent = new ChatEvent(this.con, server, message);
               this.bungee.getPluginManager().callEvent(chatEvent);
               if (!chatEvent.isCancelled()) {
                  if (this.con.isConnected() && this.con.getServer() == server && server.isConnected()) {
                     UpstreamBridge.PendingChat pending = new UpstreamBridge.PendingChat(chatEvent, server, packet);
                     if (this.asyncChatQueue.enqueue(pending)) {
                        this.fireAsyncChat(pending);
                     }
                  }
               }
            }
         }
      }
   }

   public void handle(TabCompleteRequest tabComplete) throws Exception {
      if (this.bungee.getConfig().getTabThrottle() > 0
         && this.con.getPendingConnection().getVersion() >= 393
         && !this.bungee.getConfig().isDisableModernTabLimiter()) {
         long now = System.currentTimeMillis();
         if (this.lastTabCompletion > 0L && now - this.lastTabCompletion <= this.bungee.getConfig().getTabThrottle()) {
            throw CancelSendSignal.INSTANCE;
         }

         this.lastTabCompletion = now;
      }

      List<String> suggestions = new ArrayList<>();
      boolean isRegisteredCommand = false;
      boolean isCommand = tabComplete.getCursor().startsWith("/");
      if (isCommand) {
         isRegisteredCommand = this.bungee.getPluginManager().dispatchCommand(this.con, tabComplete.getCursor().substring(1), suggestions);
      }

      TabCompleteEvent tabCompleteEvent = new TabCompleteEvent(this.con, this.con.getServer(), tabComplete.getCursor(), suggestions);
      this.bungee.getPluginManager().callEvent(tabCompleteEvent);
      if (tabCompleteEvent.isCancelled()) {
         throw CancelSendSignal.INSTANCE;
      } else {
         List<String> results = tabCompleteEvent.getSuggestions();
         if (results.isEmpty()) {
            if (isRegisteredCommand) {
               throw CancelSendSignal.INSTANCE;
            } else {
               if (isCommand && this.con.getPendingConnection().getVersion() < 393) {
                  int lastSpace = tabComplete.getCursor().lastIndexOf(32);
                  if (lastSpace == -1) {
                     this.con.setLastCommandTabbed(tabComplete.getCursor().substring(1));
                  }
               }
            }
         } else {
            if (this.con.getPendingConnection().getVersion() < 393) {
               this.con.unsafe().sendPacket(new TabCompleteResponse(results));
            } else {
               int start = tabComplete.getCursor().lastIndexOf(32) + 1;
               int end = tabComplete.getCursor().length();
               StringRange range = StringRange.between(start, end);
               List<Suggestion> brigadier = new LinkedList<>();

               for (String s : results) {
                  brigadier.add(new Suggestion(range, s));
               }

               this.con.unsafe().sendPacket(new TabCompleteResponse(tabComplete.getTransactionId(), new Suggestions(range, brigadier)));
            }

            throw CancelSendSignal.INSTANCE;
         }
      }
   }

   public void handle(ClientSettings settings) throws Exception {
      this.con.setSettings(settings);
      SettingsChangedEvent settingsEvent = new SettingsChangedEvent(this.con);
      this.bungee.getPluginManager().callEvent(settingsEvent);
   }

   public void handle(PluginMessage pluginMessage) throws Exception {
      if (!pluginMessage.getTag().equals("BungeeCord") && !pluginMessage.getTag().equals("bungeecord:main")) {
         if (BungeeCord.getInstance().config.isForgeSupport()) {
            if (pluginMessage.getTag().equals("FML") && pluginMessage.getStream().readUnsignedByte() == 1) {
               throw CancelSendSignal.INSTANCE;
            }

            if (pluginMessage.getTag().equals("FML|HS")) {
               this.con.getForgeClientHandler().handle(pluginMessage);
               throw CancelSendSignal.INSTANCE;
            }

            if (this.con.getServer() != null && !this.con.getServer().isForgeServer() && pluginMessage.getData().length > 32767) {
               boolean largePayloads = FlameCord.getInstance().getFlameCordConfiguration().isLargePayloads();
               if (!largePayloads) {
                  throw CancelSendSignal.INSTANCE;
               }
            }
         }

         PluginMessageEvent event = new PluginMessageEvent(this.con, this.con.getServer(), pluginMessage.getTag(), (byte[])pluginMessage.getData().clone());
         if (((PluginMessageEvent)this.bungee.getPluginManager().callEvent(event)).isCancelled()) {
            throw CancelSendSignal.INSTANCE;
         } else {
            this.con.getPendingConnection().relayMessage(pluginMessage);
         }
      } else {
         throw CancelSendSignal.INSTANCE;
      }
   }

   public void handle(LoginAcknowledged loginAcknowledged) throws Exception {
      this.con.getServer().setFirstLogin(true);
      this.configureServer();
   }

   public void handle(StartConfiguration startConfiguration) throws Exception {
      this.configureServer();
   }

   private void configureServer() {
      ChannelWrapper ch = this.con.getServer().getCh();
      if (ch.getDecodeProtocol() == Protocol.LOGIN) {
         ch.setDecodeProtocol(Protocol.CONFIGURATION);
         ch.write(new LoginAcknowledged());
         ch.setEncodeProtocol(Protocol.CONFIGURATION);
         ch.write(BungeeCord.getInstance().registerChannels(this.con.getPendingConnection().getVersion()));
         if (this.con.getSettings() != null) {
            ch.write(this.con.getSettings());
         }

         if (this.con.getPendingConnection().getBrandMessage() != null) {
            ch.write(this.con.getPendingConnection().getBrandMessage());
         }

         this.con.getServer().sendQueuedPackets();
         throw CancelSendSignal.INSTANCE;
      }
   }

   public void handle(CookieResponse cookieResponse) throws Exception {
      this.con.getPendingConnection().handle(cookieResponse);
   }

   public void handle(LoginPayloadResponse loginPayloadResponse) throws Exception {
      this.con.getPendingConnection().handle(loginPayloadResponse);
   }

   public void handle(CustomClickAction customClickAction) throws Exception {
      CustomClickEvent event = new CustomClickEvent(this.con, customClickAction.getId(), TagUtil.toJson(customClickAction.getData()));
      if (((CustomClickEvent)this.bungee.getPluginManager().callEvent(event)).isCancelled()) {
         throw CancelSendSignal.INSTANCE;
      }
   }

   public void handle(ResourcePackResponse resourcePackResponse) throws Exception {
      ResourcePackStatusEvent.Status status = ResourcePackStatusEvent.Status.fromProtocolResult(resourcePackResponse.getResult());
      UUID packId = resourcePackResponse.getUuid() != null ? resourcePackResponse.getUuid() : this.con.getPendingResourcePackId();
      this.bungee.getPluginManager().callEvent(new ResourcePackStatusEvent(this.con, packId, status));
   }

   public String toString() {
      return "[" + this.con.getAddress() + "|" + this.con.getName() + "] -> UpstreamBridge";
   }

   static final class PendingChat {
      final ChatEvent chatEvent;
      final ServerConnection server;
      final DefinedPacket packet;

      PendingChat(ChatEvent chatEvent, ServerConnection server, DefinedPacket packet) {
         this.chatEvent = chatEvent;
         this.server = server;
         this.packet = packet;
      }
   }

   static final class SerialQueue<T> {
      private final Queue<T> entries = new ArrayDeque<>();
      private boolean active;

      boolean enqueue(T entry) {
         Objects.requireNonNull(entry);
         if (entry == null) {
            return false;
         } else {
            this.entries.add(entry);
            if (this.active) {
               return false;
            } else {
               this.active = true;
               return true;
            }
         }
      }

      Optional<T> complete(T expected) {
         if (!this.active) {
            throw new IllegalStateException("Not active");
         } else if (this.entries.peek() != expected) {
            throw new IllegalStateException("Not head");
         } else {
            this.entries.poll();
            if (this.entries.isEmpty()) {
               this.active = false;
               return Optional.empty();
            } else {
               return Optional.of(this.entries.peek());
            }
         }
      }
   }
}
