package net.md_5.bungee;

import com.google.common.base.Preconditions;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.forge.ModernForgeClientHandler;
import dev._2lstudios.flamecord.forge.ModernForgeServerConnector;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelOption;
import io.netty.util.internal.PlatformDependent;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import lombok.Generated;
import lombok.NonNull;
import net.md_5.bungee.api.Callback;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ServerConnectRequest;
import net.md_5.bungee.api.ServerLink;
import net.md_5.bungee.api.SkinConfiguration;
import net.md_5.bungee.api.ServerConnectRequest.Builder;
import net.md_5.bungee.api.ServerConnectRequest.Result;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ListenerInfo;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Connection.Unsafe;
import net.md_5.bungee.api.connection.ProxiedPlayer.ChatMode;
import net.md_5.bungee.api.connection.ProxiedPlayer.MainHand;
import net.md_5.bungee.api.dialog.Dialog;
import net.md_5.bungee.api.event.PermissionCheckEvent;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.event.ServerConnectEvent.Reason;
import net.md_5.bungee.api.score.Scoreboard;
import net.md_5.bungee.chat.VersionedComponentSerializer;
import net.md_5.bungee.connection.InitialHandler;
import net.md_5.bungee.forge.ForgeClientHandler;
import net.md_5.bungee.forge.ForgeConstants;
import net.md_5.bungee.forge.ForgeServerHandler;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.netty.HandlerBoss;
import net.md_5.bungee.netty.PipelineUtils;
import net.md_5.bungee.protocol.ChatSerializer;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.MinecraftEncoder;
import net.md_5.bungee.protocol.PacketWrapper;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.packet.Chat;
import net.md_5.bungee.protocol.packet.ClearDialog;
import net.md_5.bungee.protocol.packet.ClientSettings;
import net.md_5.bungee.protocol.packet.Kick;
import net.md_5.bungee.protocol.packet.PlayerListHeaderFooter;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.protocol.packet.ServerLinks;
import net.md_5.bungee.protocol.packet.SetCompression;
import net.md_5.bungee.protocol.packet.ShowDialog;
import net.md_5.bungee.protocol.packet.ShowDialogDirect;
import net.md_5.bungee.protocol.packet.ResourcePackSend;
import net.md_5.bungee.protocol.packet.StoreCookie;
import net.md_5.bungee.protocol.packet.SystemChat;
import net.md_5.bungee.protocol.packet.Title;
import net.md_5.bungee.protocol.packet.Transfer;
import net.md_5.bungee.protocol.packet.ServerLinks.Link;
import net.md_5.bungee.protocol.packet.Title.Action;
import net.md_5.bungee.protocol.util.Either;
import net.md_5.bungee.tab.ServerUnique;
import net.md_5.bungee.tab.TabList;
import net.md_5.bungee.util.CaseInsensitiveSet;
import net.md_5.bungee.util.ChatComponentTransformer;
import net.md_5.bungee.util.QuietException;

public final class UserConnection implements ProxiedPlayer {
   private static final String LOG_PREFIX = ChatColor.DARK_PURPLE + "[" + ChatColor.AQUA + "Sloxy" + ChatColor.DARK_PURPLE + "] " + ChatColor.RESET;
   @NonNull
   private final ProxyServer bungee;
   @NonNull
   private final ChannelWrapper ch;
   @NonNull
   private final String name;
   private final InitialHandler pendingConnection;
   private ServerConnection server;
   private Object dimension;
   private boolean dimensionChange = true;
   private final Collection<ServerInfo> pendingConnects = new HashSet<>();
   private int ping = 100;
   private ServerInfo reconnectServer;
   private TabList tabListHandler;
   private int gamemode;
   private int compressionThreshold = -1;
   private Queue<String> serverJoinQueue;
   private boolean bundling;
   private final Collection<String> groups = new CaseInsensitiveSet();
   private final Collection<String> permissions = new CaseInsensitiveSet();
   private final UUID sessionId = UUID.randomUUID();
   private int clientEntityId;
   private int serverEntityId;
   private ClientSettings settings;
   private final Scoreboard serverSentScoreboard = new Scoreboard();
   private final Collection<UUID> sentBossBars = new HashSet<>();
   private final Multimap<Integer, Integer> potions = HashMultimap.create();
   private String lastCommandTabbed;
   private String displayName;
   private VersionedComponentSerializer chatSerializer;
   private Locale locale;
   private ForgeClientHandler forgeClientHandler;
   private ForgeServerHandler forgeServerHandler;
   private volatile UUID pendingResourcePackId;
   private final Queue<DefinedPacket> packetQueue = new ArrayDeque<>();
   private final Unsafe unsafe = new Unsafe() {
      @Override
      public void sendPacket(DefinedPacket packet) {
         UserConnection.this.ch.write(packet);
      }

      @Override
      public void sendPacketQueued(DefinedPacket packet) {
         if (UserConnection.this.pendingConnection.getVersion() >= 764) {
            UserConnection.this.sendPacketQueued(packet);
         } else {
            this.sendPacket(packet);
         }
      }
   };
   private boolean needLogin = true;
   private boolean modernForge = false;

   public void toggleBundling() {
      this.bundling = !this.bundling;
   }

   public boolean init() {
      this.chatSerializer = ChatSerializer.forVersion(this.getPendingConnection().getVersion());
      this.displayName = this.name;
      this.tabListHandler = new ServerUnique(this);
      Collection<String> g = this.bungee.getConfigurationAdapter().getGroups(this.name);
      g.addAll(this.bungee.getConfigurationAdapter().getGroups(this.getUniqueId().toString()));

      for (String s : g) {
         this.addGroups(s);
      }

      if (ForgeConstants.FORGE_1_20_4_TOKEN.matcher(this.getPendingConnection().getExtraDataInHandshake()).find()) {
         this.forgeClientHandler = new ModernForgeClientHandler(this);
         this.forgeClientHandler.setFmlTokenInHandshake(true);
      } else if (!this.getPendingConnection().getExtraDataInHandshake().contains("\u0000FML2\u0000")
         && !this.getPendingConnection().getExtraDataInHandshake().contains("\u0000FML3\u0000")) {
         this.forgeClientHandler = new ForgeClientHandler(this);
         if (this.getPendingConnection().getExtraDataInHandshake().contains("\u0000FML\u0000")) {
            this.forgeClientHandler.setFmlTokenInHandshake(true);
         }
      } else {
         this.forgeClientHandler = new ModernForgeClientHandler(this);
         this.forgeClientHandler.setFmlTokenInHandshake(true);
         this.modernForge = true;
      }

      return BungeeCord.getInstance().addConnection(this);
   }

   public void sendPacket(PacketWrapper packet) {
      this.ch.write(packet);
   }

   public void sendPacketQueued(DefinedPacket packet) {
      this.ch.scheduleIfNecessary(() -> {
         if (!this.ch.isClosed()) {
            Protocol encodeProtocol = this.ch.getEncodeProtocol();
            if (!encodeProtocol.TO_CLIENT.hasPacket((Class<? extends DefinedPacket>)packet.getClass(), this.getPendingConnection().getVersion())) {
               Preconditions.checkState(this.packetQueue.size() <= 4096, "too many queued packets");
               this.packetQueue.add(packet);
            } else {
               this.unsafe().sendPacket(packet);
            }
         }
      });
   }

   public void sendQueuedPackets() {
      this.ch.scheduleIfNecessary(() -> {
         if (!this.ch.isClosed()) {
            DefinedPacket packet;
            while ((packet = this.packetQueue.poll()) != null) {
               this.unsafe().sendPacket(packet);
            }
         }
      });
   }

   @Deprecated
   public boolean isActive() {
      return !this.ch.isClosed();
   }

   @Override
   public void setDisplayName(String name) {
      Preconditions.checkNotNull(name, "displayName");
      this.displayName = name;
   }

   @Override
   public void connect(ServerInfo target) {
      this.connect(target, null, Reason.PLUGIN);
   }

   @Override
   public void connect(ServerInfo target, Reason reason) {
      this.connect(target, null, false, reason);
   }

   @Override
   public void connect(ServerInfo target, Callback<Boolean> callback) {
      this.connect(target, callback, false, Reason.PLUGIN);
   }

   @Override
   public void connect(ServerInfo target, Callback<Boolean> callback, Reason reason) {
      this.connect(target, callback, false, reason);
   }

   @Deprecated
   public void connectNow(ServerInfo target) {
      this.connectNow(target, Reason.UNKNOWN);
   }

   public void connectNow(ServerInfo target, Reason reason) {
      this.dimensionChange = true;
      this.connect(target, reason);
   }

   public ServerInfo updateAndGetNextServer(ServerInfo currentTarget) {
      if (this.serverJoinQueue == null) {
         this.serverJoinQueue = new LinkedList<>(this.getPendingConnection().getListener().getServerPriority());
      }

      ServerInfo next = null;

      while (!this.serverJoinQueue.isEmpty()) {
         ServerInfo candidate = ProxyServer.getInstance().getServerInfo(this.serverJoinQueue.remove());
         if (!Objects.equals(currentTarget, candidate)) {
            next = candidate;
            break;
         }
      }

      return next;
   }

   @Override
   public void connect(ServerInfo info, Callback<Boolean> callback, boolean retry) {
      this.connect(info, callback, retry, Reason.PLUGIN);
   }

   public void connect(ServerInfo info, Callback<Boolean> callback, boolean retry, Reason reason) {
      this.connect(info, callback, retry, reason, this.bungee.getConfig().getServerConnectTimeout());
   }

   @Override
   public void connect(ServerInfo info, Callback<Boolean> callback, boolean retry, int timeout) {
      this.connect(info, callback, retry, Reason.PLUGIN, timeout);
   }

   @Override
   public void connect(ServerInfo info, Callback<Boolean> callback, boolean retry, Reason reason, int timeout) {
      this.connect(info, callback, retry, reason, timeout, true);
   }

   public void connect(ServerInfo info, final Callback<Boolean> callback, boolean retry, Reason reason, int timeout, boolean sendFeedback) {
      Preconditions.checkNotNull(info, "info");
      if (this.isActive()) {
         Builder builder = ServerConnectRequest.builder().retry(retry).reason(reason).target(info).sendFeedback(sendFeedback);
         builder.connectTimeout(timeout);
         if (callback != null) {
            builder.callback(new Callback<Result>() {
               public void done(Result result, Throwable error) {
                  callback.done(result == Result.SUCCESS ? Boolean.TRUE : Boolean.FALSE, error);
               }
            });
         }

         this.connect(builder.build());
      }
   }

   @Override
   public void connect(ServerConnectRequest request) {
      Preconditions.checkNotNull(request, "request");
      this.ch.scheduleIfNecessary(() -> this.connect0(request));
   }

   private void connect0(final ServerConnectRequest request) {
      final Callback<Result> callback = request.getCallback();
      ServerConnectEvent event = new ServerConnectEvent(this, request.getTarget(), request.getReason(), request);
      if (this.bungee.getPluginManager().callEvent(event).isCancelled()) {
         if (callback != null) {
            callback.done(Result.EVENT_CANCEL, null);
         }

         if (this.getServer() == null && !this.ch.isClosing()) {
            throw new QuietException("A plugin cancelled ServerConnectEvent with no server or disconnect.");
         }
      } else {
         final BungeeServerInfo target = (BungeeServerInfo)event.getTarget();
         if (this.getServer() != null && Objects.equals(this.getServer().getInfo(), target)) {
            if (callback != null) {
               callback.done(Result.ALREADY_CONNECTED, null);
            }

            if (request.isSendFeedback()) {
               this.sendMessage(this.bungee.getTranslation("already_connected"));
            }
         } else if (this.pendingConnects.contains(target)) {
            if (callback != null) {
               callback.done(Result.ALREADY_CONNECTING, null);
            }

            if (request.isSendFeedback()) {
               this.sendMessage(this.bungee.getTranslation("already_connecting"));
            }
         } else {
            this.pendingConnects.add(target);
            ChannelFutureListener listener = new ChannelFutureListener() {
               public void operationComplete(ChannelFuture future) throws Exception {
                  if (callback != null) {
                     callback.done(future.isSuccess() ? Result.SUCCESS : Result.FAIL, future.cause());
                  }

                  if (!future.isSuccess()) {
                     future.channel().close();
                     UserConnection.this.pendingConnects.remove(target);
                     InetSocketAddress targetAddress = target.getAddress();
                     InetAddress targetInetAddress = targetAddress.getAddress();
                     InetSocketAddress updated = (InetSocketAddress)Util.getAddr(targetAddress.getHostName() + ":" + targetAddress.getPort());
                     InetAddress updatedAddress = updated.getAddress();
                     if (updatedAddress != null && targetInetAddress != null && !updatedAddress.getHostAddress().equals(targetInetAddress.getHostAddress())) {
                        ServerInfo updatedInfo = ProxyServer.getInstance()
                           .constructServerInfo(target.getName(), updated, target.getMotd(), target.isRestricted());
                        ProxyServer.getInstance().getConfig().addServer(updatedInfo);
                        UserConnection.this.connect(updatedInfo, null, false, Reason.UNKNOWN);
                     } else {
                        UserConnection.this.bungee
                           .getLogger()
                           .log(
                              Level.WARNING,
                              LOG_PREFIX + "Backend connection failed for player: "
                                 + (UserConnection.this.getName() != null ? UserConnection.this.getName() : "unknown")
                           );
                        UserConnection.this.bungee.getLogger().log(Level.WARNING, LOG_PREFIX + "Target server: " + target.getName());
                        UserConnection.this.bungee
                           .getLogger()
                           .log(Level.WARNING, LOG_PREFIX + "Configured address: " + targetAddress.getHostString() + ":" + targetAddress.getPort());
                        UserConnection.this.bungee
                           .getLogger()
                           .log(Level.WARNING, LOG_PREFIX + "Re-resolved address: " + updated.getHostString() + ":" + updated.getPort());
                        UserConnection.this.bungee
                           .getLogger()
                           .log(
                              Level.WARNING,
                              LOG_PREFIX
                                 + "Exception: "
                                 + future.cause().getClass().getName()
                                 + " - "
                                 + (future.cause().getMessage() != null ? future.cause().getMessage() : "no message")
                           );
                        UserConnection.this.bungee
                           .getLogger()
                           .log(
                              Level.WARNING,
                              LOG_PREFIX
                                 + "Operator guidance: Verify the backend server is online and reachable. If the target should be healthy, review ViaVersion or other protocol/manipulating plugins that may intercept the connection."
                           );
                        ServerInfo def = UserConnection.this.updateAndGetNextServer(target);
                        if (!request.isRetry() || def == null || UserConnection.this.getServer() != null && def == UserConnection.this.getServer().getInfo()) {
                           if (!UserConnection.this.dimensionChange && !UserConnection.this.isDuringModernHandshake()) {
                              UserConnection.this.sendMessage(UserConnection.this.bungee.getTranslation("fallback_kick", future.cause().getClass().getName()));
                           } else {
                              UserConnection.this.disconnect(UserConnection.this.bungee.getTranslation("fallback_kick", future.cause().getClass().getName()));
                           }
                        } else {
                           UserConnection.this.sendMessage(UserConnection.this.bungee.getTranslation("fallback_lobby"));
                           UserConnection.this.connect(def, null, true, Reason.LOBBY_FALLBACK);
                        }
                     }
                  } else if (UserConnection.this.isModernForge()) {
                     future.channel()
                        .pipeline()
                        .get(HandlerBoss.class)
                        .setHandler(new ModernForgeServerConnector(UserConnection.this.bungee, UserConnection.this, target));
                  } else {
                     future.channel()
                        .pipeline()
                        .get(HandlerBoss.class)
                        .setHandler(new ServerConnector(UserConnection.this.bungee, UserConnection.this, target));
                  }
               }
            };
            io.netty.bootstrap.Bootstrap b = new io.netty.bootstrap.Bootstrap()
               .channelFactory(PipelineUtils.getChannelFactory(target.getAddress()))
               .group(this.ch.getHandle().eventLoop())
               .handler(this.bungee.unsafe().getBackendChannelInitializer().getChannelInitializer())
               .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, request.getConnectTimeout())
               .remoteAddress(target.getAddress());
            ListenerInfo listenerInfo = this.getPendingConnection().getListener();
            if (listenerInfo.isSetLocalAddress() && !PlatformDependent.isWindows() && listenerInfo.getSocketAddress() instanceof InetSocketAddress) {
               b.localAddress(listenerInfo.getHost().getHostString(), 0);
            }

            b.connect().addListener(listener);
         }
      }
   }

   private String connectionFailMessage(Throwable cause) {
      if (FlameCord.getInstance().getFlameCordConfiguration().isLoggerDetailedConnection()) {
         this.bungee.getLogger().log(Level.WARNING, "Error occurred processing connection for " + this.name + " " + Util.exception(cause, false));
         return this.groups.contains("admin") ? cause.getMessage() : cause.getClass().getName();
      } else {
         return cause.getClass().getName();
      }
   }

   @Override
   public void disconnect(String reason) {
      this.disconnect(TextComponent.fromLegacy(reason));
   }

   @Override
   public void disconnect(BaseComponent... reason) {
      this.disconnect(TextComponent.fromArray(reason));
   }

   @Override
   public void disconnect(BaseComponent reason) {
      this.disconnect0(reason);
   }

   public void disconnect0(BaseComponent reason) {
      if (!this.ch.isClosing()) {
         this.bungee.getLogger().log(Level.INFO, "[{0}] disconnected with: {1}", new Object[]{this.getName(), BaseComponent.toLegacyText(reason)});
         this.ch.close(new Kick(reason));
         if (this.server != null) {
            this.server.disconnect("Quitting");
         }
      }
   }

   @Override
   public void chat(String message) {
      Preconditions.checkState(this.server != null, "Not connected to server");
      if (this.getPendingConnection().getVersion() >= 759) {
         throw new UnsupportedOperationException("Cannot spoof chat on this client version!");
      } else {
         this.server.getCh().write(new Chat(message));
      }
   }

   @Override
   public void sendMessage(String message) {
      if (message != null && !message.equals("")) {
         this.sendMessage(TextComponent.fromLegacy(message));
      }
   }

   @Override
   public void sendMessages(String... messages) {
      for (String message : messages) {
         this.sendMessage(message);
      }
   }

   @Override
   public void sendMessage(BaseComponent... message) {
      this.sendMessage(ChatMessageType.SYSTEM, message);
   }

   @Override
   public void sendMessage(BaseComponent message) {
      this.sendMessage(ChatMessageType.SYSTEM, message);
   }

   @Override
   public void sendMessage(ChatMessageType position, BaseComponent... message) {
      this.sendMessage(position, null, TextComponent.fromArray(message));
   }

   @Override
   public void sendMessage(ChatMessageType position, BaseComponent message) {
      this.sendMessage(position, (UUID)null, message);
   }

   @Override
   public void sendMessage(UUID sender, BaseComponent... message) {
      this.sendMessage(ChatMessageType.CHAT, sender, TextComponent.fromArray(message));
   }

   @Override
   public void sendMessage(UUID sender, BaseComponent message) {
      this.sendMessage(ChatMessageType.CHAT, sender, message);
   }

   private void sendMessage(ChatMessageType position, UUID sender, BaseComponent message) {
      BaseComponent var5 = ChatComponentTransformer.getInstance().transform(this, true, message);
      if (position == ChatMessageType.ACTION_BAR && this.getPendingConnection().getVersion() < 755 && this.getPendingConnection().getVersion() >= 47) {
         if (this.getPendingConnection().getVersion() > 210) {
            Title title = new Title();
            title.setAction(Action.ACTIONBAR);
            title.setText((BaseComponent)var5);
            this.sendPacketQueued(title);
            return;
         }

         var5 = new TextComponent(BaseComponent.toLegacyText((BaseComponent)var5));
      }

      if (this.getPendingConnection().getVersion() >= 759) {
         if (position == ChatMessageType.CHAT) {
            position = ChatMessageType.SYSTEM;
         }

         this.sendPacketQueued(new SystemChat((BaseComponent)var5, position.ordinal()));
      } else {
         this.sendPacketQueued(new Chat(this.chatSerializer.toString((BaseComponent)var5), (byte)position.ordinal(), sender));
      }
   }

   @Override
   public void sendData(String channel, byte[] data) {
      this.sendPacketQueued(new PluginMessage(channel, data, this.forgeClientHandler.isForgeUser()));
   }

   @Override
   public InetSocketAddress getAddress() {
      return (InetSocketAddress)this.getSocketAddress();
   }

   @Override
   public SocketAddress getSocketAddress() {
      return this.ch.getRemoteAddress();
   }

   @Override
   public Collection<String> getGroups() {
      return Collections.unmodifiableCollection(this.groups);
   }

   @Override
   public void addGroups(String... groups) {
      for (String group : groups) {
         this.groups.add(group);

         for (String permission : this.bungee.getConfigurationAdapter().getPermissions(group)) {
            this.setPermission(permission, true);
         }
      }
   }

   @Override
   public void removeGroups(String... groups) {
      for (String group : groups) {
         this.groups.remove(group);

         for (String permission : this.bungee.getConfigurationAdapter().getPermissions(group)) {
            this.setPermission(permission, false);
         }
      }
   }

   @Override
   public boolean hasPermission(String permission) {
      return this.bungee.getPluginManager().callEvent(new PermissionCheckEvent(this, permission, this.permissions.contains(permission))).hasPermission();
   }

   @Override
   public void setPermission(String permission, boolean value) {
      if (value) {
         this.permissions.add(permission);
      } else {
         this.permissions.remove(permission);
      }
   }

   @Override
   public Collection<String> getPermissions() {
      return Collections.unmodifiableCollection(this.permissions);
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public Unsafe unsafe() {
      return this.unsafe;
   }

   @Override
   public String getUUID() {
      return this.getPendingConnection().getUUID();
   }

   @Override
   public UUID getUniqueId() {
      return this.getPendingConnection().getUniqueId();
   }

   public UUID getRewriteId() {
      return this.getPendingConnection().getRewriteId();
   }

   public void setSettings(ClientSettings settings) {
      this.settings = settings;
      this.locale = null;
   }

   @Override
   public Locale getLocale() {
      return this.locale == null && this.settings != null ? (this.locale = Locale.forLanguageTag(this.settings.getLocale().replace('_', '-'))) : this.locale;
   }

   @Override
   public byte getViewDistance() {
      return this.settings != null ? this.settings.getViewDistance() : 10;
   }

   @Override
   public ChatMode getChatMode() {
      if (this.settings == null) {
         return ChatMode.SHOWN;
      } else {
         switch (this.settings.getChatFlags()) {
            case 0:
            default:
               return ChatMode.SHOWN;
            case 1:
               return ChatMode.COMMANDS_ONLY;
            case 2:
               return ChatMode.HIDDEN;
         }
      }
   }

   @Override
   public boolean hasChatColors() {
      return this.settings == null || this.settings.isChatColours();
   }

   @Override
   public SkinConfiguration getSkinParts() {
      return (SkinConfiguration)(this.settings != null ? new PlayerSkinConfiguration(this.settings.getSkinParts()) : PlayerSkinConfiguration.SKIN_SHOW_ALL);
   }

   @Override
   public MainHand getMainHand() {
      return this.settings != null && this.settings.getMainHand() != 1 ? MainHand.LEFT : MainHand.RIGHT;
   }

   @Override
   public boolean isForgeUser() {
      return this.forgeClientHandler.isForgeUser();
   }

   @Override
   public Map<String, String> getModList() {
      return this.forgeClientHandler.getClientModList() == null ? ImmutableMap.of() : ImmutableMap.copyOf(this.forgeClientHandler.getClientModList());
   }

   @Override
   public void setTabHeader(BaseComponent header, BaseComponent footer) {
      if (!ProtocolConstants.isBeforeOrEq(this.pendingConnection.getVersion(), 5)) {
         header = ChatComponentTransformer.getInstance().transform(this, true, header);
         footer = ChatComponentTransformer.getInstance().transform(this, true, footer);
         this.sendPacketQueued(new PlayerListHeaderFooter(header, footer));
      }
   }

   @Override
   public void setTabHeader(BaseComponent[] header, BaseComponent[] footer) {
      this.setTabHeader(TextComponent.fromArray(header), TextComponent.fromArray(footer));
   }

   @Override
   public void resetTabHeader() {
      this.setTabHeader((BaseComponent)null, null);
   }

   @Override
   public void sendTitle(net.md_5.bungee.api.Title title) {
      title.send(this);
   }

   public String getExtraDataInHandshake() {
      return this.getPendingConnection().getExtraDataInHandshake();
   }

   @Override
   public String getClientBrand() {
      return this.getPendingConnection().getClientBrand();
   }

   public void setCompressionThreshold(int compressionThreshold) {
      if (!ProtocolConstants.isBeforeOrEq(this.pendingConnection.getVersion(), 5)) {
         if (!this.ch.isClosing() && this.compressionThreshold == -1 && compressionThreshold >= 0) {
            this.compressionThreshold = compressionThreshold;
            this.unsafe.sendPacket(new SetCompression(compressionThreshold));
            this.ch.setCompressionThreshold(compressionThreshold);
         }
      }
   }

   @Override
   public boolean isConnected() {
      return !this.ch.isClosed();
   }

   @Override
   public Scoreboard getScoreboard() {
      return this.serverSentScoreboard;
   }

   @Override
   public CompletableFuture<byte[]> retrieveCookie(String cookie) {
      return this.pendingConnection.retrieveCookie(cookie);
   }

   @Override
   public void storeCookie(String cookie, byte[] data) {
      Preconditions.checkState(this.getPendingConnection().getVersion() >= 766, "Cookies are only supported in 1.20.5 and above");
      this.unsafe().sendPacket(new StoreCookie(cookie, data));
   }

   @Override
   public void transfer(String host, int port) {
      Preconditions.checkState(this.getPendingConnection().getVersion() >= 766, "Transfers are only supported in 1.20.5 and above");
      this.unsafe().sendPacket(new Transfer(host, port));
   }

   @Override
   public void clearDialog() {
      Preconditions.checkState(this.getPendingConnection().getVersion() >= 771, "Dialogs are only supported in 1.21.6 and above");
      this.unsafe().sendPacket(new ClearDialog());
   }

   @Override
   public void showDialog(Dialog dialog) {
      Preconditions.checkState(this.getPendingConnection().getVersion() >= 771, "Dialogs are only supported in 1.21.6 and above");
      if (this.ch.getEncodeProtocol() == Protocol.CONFIGURATION) {
         this.unsafe.sendPacket(new ShowDialogDirect(dialog));
      } else {
         this.unsafe.sendPacket(new ShowDialog(Either.right(dialog)));
      }
   }

   @Override
   public void sendServerLinks(List<ServerLink> serverLinks) {
      Preconditions.checkState(this.getPendingConnection().getVersion() >= 767, "Server links are only supported in 1.21 and above");
      Link[] links = serverLinks.stream()
         .map(link -> new Link(link.getType() != null ? Either.left(link.getType().ordinal()) : Either.right(link.getLabel()), link.getUrl()))
         .toArray(Link[]::new);
      this.unsafe.sendPacket(new ServerLinks(links));
   }

   @Override
   public void setResourcePack(String url, String hash, boolean force, UUID uuid, BaseComponent prompt) {
      int version = this.getPendingConnection().getVersion();
      Preconditions.checkState(
         version >= 47 && version <= 774,
         "Resource packs are not supported for this client's protocol version (%s)",
         version
      );
      UUID packId = uuid != null ? uuid : UUID.randomUUID();
      this.pendingResourcePackId = packId;
      this.unsafe.sendPacket(new ResourcePackSend(packId, url, hash, force, prompt));
   }

   public UUID getPendingResourcePackId() {
      return this.pendingResourcePackId;
   }

   public boolean isDuringModernHandshake() {
      return this.modernForge && this.getCh().getHandle().pipeline().get(MinecraftEncoder.class).getProtocol() == Protocol.LOGIN;
   }

   @Generated
   public UserConnection(@NonNull ProxyServer bungee, @NonNull ChannelWrapper ch, @NonNull String name, InitialHandler pendingConnection) {
      if (bungee == null) {
         throw new NullPointerException("bungee is marked non-null but is null");
      } else if (ch == null) {
         throw new NullPointerException("ch is marked non-null but is null");
      } else if (name == null) {
         throw new NullPointerException("name is marked non-null but is null");
      } else {
         this.bungee = bungee;
         this.ch = ch;
         this.name = name;
         this.pendingConnection = pendingConnection;
      }
   }

   @NonNull
   @Generated
   public ChannelWrapper getCh() {
      return this.ch;
   }

   @NonNull
   @Generated
   @Override
   public String getName() {
      return this.name;
   }

   @Generated
   public InitialHandler getPendingConnection() {
      return this.pendingConnection;
   }

   @Generated
   public ServerConnection getServer() {
      return this.server;
   }

   @Generated
   public void setServer(ServerConnection server) {
      this.server = server;
   }

   @Generated
   public Object getDimension() {
      return this.dimension;
   }

   @Generated
   public void setDimension(Object dimension) {
      this.dimension = dimension;
   }

   @Generated
   public boolean isDimensionChange() {
      return this.dimensionChange;
   }

   @Generated
   public void setDimensionChange(boolean dimensionChange) {
      this.dimensionChange = dimensionChange;
   }

   @Generated
   public Collection<ServerInfo> getPendingConnects() {
      return this.pendingConnects;
   }

   @Generated
   @Override
   public int getPing() {
      return this.ping;
   }

   @Generated
   public void setPing(int ping) {
      this.ping = ping;
   }

   @Generated
   @Override
   public ServerInfo getReconnectServer() {
      return this.reconnectServer;
   }

   @Generated
   @Override
   public void setReconnectServer(ServerInfo reconnectServer) {
      this.reconnectServer = reconnectServer;
   }

   @Generated
   public TabList getTabListHandler() {
      return this.tabListHandler;
   }

   @Generated
   public int getGamemode() {
      return this.gamemode;
   }

   @Generated
   public void setGamemode(int gamemode) {
      this.gamemode = gamemode;
   }

   @Generated
   public int getCompressionThreshold() {
      return this.compressionThreshold;
   }

   @Generated
   public void setServerJoinQueue(Queue<String> serverJoinQueue) {
      this.serverJoinQueue = serverJoinQueue;
   }

   @Generated
   public boolean isBundling() {
      return this.bundling;
   }

   @Generated
   public void setBundling(boolean bundling) {
      this.bundling = bundling;
   }

   @Generated
   public UUID getSessionId() {
      return this.sessionId;
   }

   @Generated
   public int getClientEntityId() {
      return this.clientEntityId;
   }

   @Generated
   public void setClientEntityId(int clientEntityId) {
      this.clientEntityId = clientEntityId;
   }

   @Generated
   public int getServerEntityId() {
      return this.serverEntityId;
   }

   @Generated
   public void setServerEntityId(int serverEntityId) {
      this.serverEntityId = serverEntityId;
   }

   @Generated
   public ClientSettings getSettings() {
      return this.settings;
   }

   @Generated
   public Scoreboard getServerSentScoreboard() {
      return this.serverSentScoreboard;
   }

   @Generated
   public Collection<UUID> getSentBossBars() {
      return this.sentBossBars;
   }

   @Generated
   public Multimap<Integer, Integer> getPotions() {
      return this.potions;
   }

   @Generated
   public String getLastCommandTabbed() {
      return this.lastCommandTabbed;
   }

   @Generated
   public void setLastCommandTabbed(String lastCommandTabbed) {
      this.lastCommandTabbed = lastCommandTabbed;
   }

   @Generated
   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public VersionedComponentSerializer getChatSerializer() {
      return this.chatSerializer;
   }

   @Generated
   public ForgeClientHandler getForgeClientHandler() {
      return this.forgeClientHandler;
   }

   @Generated
   public void setForgeClientHandler(ForgeClientHandler forgeClientHandler) {
      this.forgeClientHandler = forgeClientHandler;
   }

   @Generated
   public ForgeServerHandler getForgeServerHandler() {
      return this.forgeServerHandler;
   }

   @Generated
   public void setForgeServerHandler(ForgeServerHandler forgeServerHandler) {
      this.forgeServerHandler = forgeServerHandler;
   }

   @Generated
   public boolean isNeedLogin() {
      return this.needLogin;
   }

   @Generated
   public void setNeedLogin(boolean needLogin) {
      this.needLogin = needLogin;
   }

   @Generated
   public boolean isModernForge() {
      return this.modernForge;
   }

   @Generated
   public void setModernForge(boolean modernForge) {
      this.modernForge = modernForge;
   }
}
