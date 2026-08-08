package net.md_5.bungee;

import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.balancer.Balancer;
import dev._2lstudios.flamecord.event.DownstreamHandshakeEvent;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import lombok.Generated;
import net.md_5.bungee.api.Callback;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.event.ServerConnectedEvent;
import net.md_5.bungee.api.event.ServerKickEvent;
import net.md_5.bungee.api.event.ServerSwitchEvent;
import net.md_5.bungee.api.event.ServerConnectEvent.Reason;
import net.md_5.bungee.api.event.ServerKickEvent.Cause;
import net.md_5.bungee.api.score.Scoreboard;
import net.md_5.bungee.connection.CancelSendSignal;
import net.md_5.bungee.connection.DownstreamBridge;
import net.md_5.bungee.connection.LoginResult;
import net.md_5.bungee.forge.ForgeServerHandler;
import net.md_5.bungee.forge.ForgeUtils;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.netty.HandlerBoss;
import net.md_5.bungee.netty.PacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.MinecraftDecoder;
import net.md_5.bungee.protocol.PacketWrapper;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.data.Property;
import net.md_5.bungee.protocol.packet.BossBar;
import net.md_5.bungee.protocol.packet.BundleDelimiter;
import net.md_5.bungee.protocol.packet.CookieRequest;
import net.md_5.bungee.protocol.packet.CookieResponse;
import net.md_5.bungee.protocol.packet.EncryptionRequest;
import net.md_5.bungee.protocol.packet.EntityStatus;
import net.md_5.bungee.protocol.packet.GameState;
import net.md_5.bungee.protocol.packet.Handshake;
import net.md_5.bungee.protocol.packet.Kick;
import net.md_5.bungee.protocol.packet.Login;
import net.md_5.bungee.protocol.packet.LoginPayloadRequest;
import net.md_5.bungee.protocol.packet.LoginPayloadResponse;
import net.md_5.bungee.protocol.packet.LoginRequest;
import net.md_5.bungee.protocol.packet.LoginSuccess;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.protocol.packet.Respawn;
import net.md_5.bungee.protocol.packet.SetCompression;
import net.md_5.bungee.protocol.packet.StartConfiguration;
import net.md_5.bungee.protocol.packet.ViewDistance;
import net.md_5.bungee.util.AddressUtil;
import net.md_5.bungee.util.BufUtil;
import net.md_5.bungee.util.QuietException;

public class ServerConnector extends PacketHandler {
   protected final ProxyServer bungee;
   protected ChannelWrapper ch;
   protected final UserConnection user;
   protected final BungeeServerInfo target;
   private ServerConnector.State thisState = ServerConnector.State.LOGIN_SUCCESS;
   private ForgeServerHandler handshakeHandler;
   private boolean obsolete;

   @Override
   public void exception(Throwable t) throws Exception {
      if (!this.obsolete) {
         String message = ChatColor.RED + "Exception Connecting: " + Util.exception(t);
         if (this.user.getServer() == null) {
            this.user.disconnect(message);
         } else {
            this.user.sendMessage(message);
         }
      }
   }

   @Override
   public void connected(final ChannelWrapper channel) throws Exception {
      channel.setVersion(this.user.getPendingConnection().getVersion());
      this.ch = channel;
      this.handshakeHandler = new ForgeServerHandler(this.user, this.ch, this.target);
      Handshake originalHandshake = this.user.getPendingConnection().getHandshake();
      Handshake copiedHandshake = new Handshake(originalHandshake.getProtocolVersion(), originalHandshake.getHost(), originalHandshake.getPort(), 2);
      if (BungeeCord.getInstance().config.isIpForward() && this.user.getSocketAddress() instanceof InetSocketAddress) {
         String newHost = copiedHandshake.getHost() + "\u0000" + AddressUtil.sanitizeAddress(this.user.getAddress()) + "\u0000" + this.user.getUUID();
         LoginResult profile = this.user.getPendingConnection().getLoginProfile();
         Property[] properties = new Property[0];
         if (profile != null && profile.getProperties() != null && profile.getProperties().length > 0) {
            properties = profile.getProperties();
         }

         if (this.user.getForgeClientHandler().isFmlTokenInHandshake()) {
            Property[] newp = Arrays.copyOf(properties, properties.length + 2);
            newp[newp.length - 2] = new Property("forgeClient", "true", null);
            newp[newp.length - 1] = new Property("extraData", this.user.getExtraDataInHandshake().replaceAll("\u0000", "\u0001"), "");
            properties = newp;
         }

         if (properties.length > 0) {
            newHost = newHost + "\u0000" + LoginResult.GSON.toJson(properties);
         }

         copiedHandshake.setHost(newHost);
      } else if (!this.user.getExtraDataInHandshake().isEmpty()) {
         copiedHandshake.setHost(copiedHandshake.getHost() + this.user.getExtraDataInHandshake());
      }

      Callback<DownstreamHandshakeEvent> callback = new Callback<DownstreamHandshakeEvent>() {
         public void done(DownstreamHandshakeEvent result, Throwable error) {
            if (!channel.isClosing()) {
               channel.write(result.getModifiedHandshake());
               channel.setProtocol(Protocol.LOGIN);
               channel.write(new LoginRequest(ServerConnector.this.user.getName(), null, ServerConnector.this.user.getRewriteId()));
            }
         }
      };
      this.bungee.getPluginManager().callEvent(new DownstreamHandshakeEvent(this.user, originalHandshake, copiedHandshake, this.target, callback));
   }

   @Override
   public void disconnected(ChannelWrapper channel) throws Exception {
      this.user.getPendingConnects().remove(this.target);
   }

   @Override
   public void handle(PacketWrapper packet) throws Exception {
      if (packet.packet == null) {
         throw new QuietException("Unexpected packet received during server login process!\n" + BufUtil.dump(packet.buf, 16));
      }
   }

   @Override
   public void handle(LoginSuccess loginSuccess) throws Exception {
      Preconditions.checkState(this.thisState == ServerConnector.State.LOGIN_SUCCESS, "Not expecting LOGIN_SUCCESS");
      if (this.user.getPendingConnection().getVersion() >= 764) {
         ServerConnection server = new ServerConnection(this.ch, this.target);
         this.cutThrough(server);
      } else {
         this.ch.setProtocol(Protocol.GAME);
         this.thisState = ServerConnector.State.LOGIN;
      }

      if (this.user.getServer() != null && this.user.getForgeClientHandler().isHandshakeComplete() && this.user.getServer().isForgeServer()) {
         this.user.getForgeClientHandler().resetHandshake();
      }

      throw CancelSendSignal.INSTANCE;
   }

   @Override
   public void handle(SetCompression setCompression) throws Exception {
      this.ch.setCompressionThreshold(setCompression.getThreshold());
   }

   @Override
   public void handle(CookieRequest cookieRequest) throws Exception {
      this.user.retrieveCookie(cookieRequest.getCookie()).thenAccept(cookie -> this.ch.write(new CookieResponse(cookieRequest.getCookie(), cookie)));
   }

   @Override
   public void handle(Login login) throws Exception {
      Preconditions.checkState(this.thisState == ServerConnector.State.LOGIN, "Not expecting LOGIN");
      ServerConnection server = new ServerConnection(this.ch, this.target);
      handleLogin(this.bungee, this.ch, this.user, this.target, this.handshakeHandler, server, login);
      this.cutThrough(server);
   }

   public static void handleLogin(
      ProxyServer bungee,
      ChannelWrapper ch,
      UserConnection user,
      BungeeServerInfo target,
      ForgeServerHandler handshakeHandler,
      ServerConnection server,
      Login login
   ) throws Exception {
      ServerConnectedEvent event = new ServerConnectedEvent(user, server);
      if (server.isForgeServer() && user.isForgeUser()) {
         ((MinecraftDecoder)server.getCh().getHandle().pipeline().get("packet-decoder")).setSupportsForge(true);
         ((MinecraftDecoder)user.getCh().getHandle().pipeline().get("packet-decoder")).setSupportsForge(true);
      }

      bungee.getPluginManager().callEvent(event);
      if (user.getPendingConnection().getVersion() < 764) {
         ch.write(BungeeCord.getInstance().registerChannels(user.getPendingConnection().getVersion()));
         PluginMessage brandMessage = user.getPendingConnection().getBrandMessage();
         if (brandMessage != null) {
            ch.write(brandMessage);
         }

         if (user.getSettings() != null) {
            ch.write(user.getSettings());
         }
      }

      Queue<DefinedPacket> packetQueue = target.getPacketQueue();
      synchronized (packetQueue) {
         while (!packetQueue.isEmpty()) {
            ch.write(packetQueue.poll());
         }
      }

      Set<String> registeredChannels = user.getPendingConnection().getRegisteredChannels();
      if (!registeredChannels.isEmpty()) {
         ch.write(
            new PluginMessage(
               user.getPendingConnection().getVersion() >= 393 ? "minecraft:register" : "REGISTER",
               Joiner.on("\u0000").join(registeredChannels).getBytes(StandardCharsets.UTF_8),
               false
            )
         );
      }

      if (user.getForgeClientHandler().getClientModList() == null && !user.getForgeClientHandler().isHandshakeComplete()) {
         user.getForgeClientHandler().setHandshakeComplete();
      }

      if (user.getServer() != null
         && user.getPendingConnection().getVersion() < 764
         && !FlameCord.getInstance().getFlameCordConfiguration().isChainedDownstreamProxySupportEnabled()) {
         user.getServer().setObsolete(true);
      }

      if (!user.isNeedLogin() && user.getPendingConnection().getVersion() < 735) {
         if (user.getServer() != null && !FlameCord.getInstance().getFlameCordConfiguration().isChainedDownstreamProxySupportEnabled()) {
            user.getServer().setObsolete(true);
         }

         user.getTabListHandler().onServerChange();
         Scoreboard serverScoreboard = user.getServerSentScoreboard();
         serverScoreboard.clear();

         for (UUID bossbar : user.getSentBossBars()) {
            user.unsafe().sendPacket(new BossBar(bossbar, 1));
         }

         user.getSentBossBars().clear();
         user.unsafe().sendPacket(new EntityStatus(user.getClientEntityId(), (byte)(login.isReducedDebugInfo() ? 22 : 23)));
         if (user.getPendingConnection().getVersion() >= 573) {
            user.unsafe().sendPacket(new GameState((short)11, login.isNormalRespawn() ? 0.0F : 1.0F));
         }

         user.setDimensionChange(true);
         user.setServerEntityId(login.getEntityId());
         user.setClientEntityId(login.getEntityId());
         if (login.getDimension() != user.getDimension()) {
            user.unsafe()
               .sendPacket(
                  new Respawn(
                     (Integer)user.getDimension() >= 0 ? -1 : 0,
                     login.getWorldName(),
                     login.getSeed(),
                     login.getDifficulty(),
                     login.getGameMode(),
                     login.getPreviousGameMode(),
                     login.getLevelType(),
                     login.isDebug(),
                     login.isFlat(),
                     (byte)0,
                     login.getDeathLocation(),
                     login.getPortalCooldown(),
                     login.getSeaLevel()
                  )
               );
         }

         Login modLogin = new Login(
            login.getEntityId(),
            login.isHardcore(),
            login.getGameMode(),
            login.getPreviousGameMode(),
            login.getWorldNames(),
            login.getDimensions(),
            login.getDimension(),
            login.getWorldName(),
            login.getSeed(),
            login.getDifficulty(),
            (byte)user.getPendingConnection().getListener().getTabListSize(),
            login.getLevelType(),
            login.getViewDistance(),
            login.getSimulationDistance(),
            login.isReducedDebugInfo(),
            login.isNormalRespawn(),
            login.isLimitedCrafting(),
            login.isDebug(),
            login.isFlat(),
            login.getDeathLocation(),
            login.getPortalCooldown(),
            login.getSeaLevel(),
            user.getPendingConnection().isOnlineMode(),
            login.isSecureProfile()
         );
         user.unsafe().sendPacket(modLogin);
         if (login.getDimension() == user.getDimension()) {
            user.unsafe()
               .sendPacket(
                  new Respawn(
                     (Integer)login.getDimension() >= 0 ? -1 : 0,
                     login.getWorldName(),
                     login.getSeed(),
                     login.getDifficulty(),
                     login.getGameMode(),
                     login.getPreviousGameMode(),
                     login.getLevelType(),
                     login.isDebug(),
                     login.isFlat(),
                     (byte)0,
                     login.getDeathLocation(),
                     login.getPortalCooldown(),
                     login.getSeaLevel()
                  )
               );
         }

         user.unsafe()
            .sendPacket(
               new Respawn(
                  login.getDimension(),
                  login.getWorldName(),
                  login.getSeed(),
                  login.getDifficulty(),
                  login.getGameMode(),
                  login.getPreviousGameMode(),
                  login.getLevelType(),
                  login.isDebug(),
                  login.isFlat(),
                  (byte)0,
                  login.getDeathLocation(),
                  login.getPortalCooldown(),
                  login.getSeaLevel()
               )
            );
         if (user.getPendingConnection().getVersion() >= 477) {
            user.unsafe().sendPacket(new ViewDistance(login.getViewDistance()));
         }

         user.setDimension(login.getDimension());
      } else {
         user.setClientEntityId(login.getEntityId());
         user.setServerEntityId(login.getEntityId());
         Login modLoginx = new Login(
            login.getEntityId(),
            login.isHardcore(),
            login.getGameMode(),
            login.getPreviousGameMode(),
            login.getWorldNames(),
            login.getDimensions(),
            login.getDimension(),
            login.getWorldName(),
            login.getSeed(),
            login.getDifficulty(),
            (byte)user.getPendingConnection().getListener().getTabListSize(),
            login.getLevelType(),
            login.getViewDistance(),
            login.getSimulationDistance(),
            login.isReducedDebugInfo(),
            login.isNormalRespawn(),
            login.isLimitedCrafting(),
            login.isDebug(),
            login.isFlat(),
            login.getDeathLocation(),
            login.getPortalCooldown(),
            login.getSeaLevel(),
            user.getPendingConnection().isOnlineMode(),
            login.isSecureProfile()
         );
         user.unsafe().sendPacket(modLoginx);
         if (user.getDimension() != null) {
            user.getTabListHandler().onServerChange();
            user.getServerSentScoreboard().clear();

            for (UUID bossbar : user.getSentBossBars()) {
               user.unsafe().sendPacket(new BossBar(bossbar, 1));
            }

            user.getSentBossBars().clear();
            user.unsafe()
               .sendPacket(
                  new Respawn(
                     login.getDimension(),
                     login.getWorldName(),
                     login.getSeed(),
                     login.getDifficulty(),
                     login.getGameMode(),
                     login.getPreviousGameMode(),
                     login.getLevelType(),
                     login.isDebug(),
                     login.isFlat(),
                     (byte)0,
                     login.getDeathLocation(),
                     login.getPortalCooldown(),
                     login.getSeaLevel()
                  )
               );
         } else {
            user.unsafe().sendPacket(BungeeCord.getInstance().registerChannels(user.getPendingConnection().getVersion()));
            if (ProtocolConstants.isBeforeOrEq(user.getPendingConnection().getVersion(), 5)) {
               String brandString = "Sloxy Proxy";
               user.unsafe().sendPacket(new PluginMessage("MC|Brand", brandString.getBytes(StandardCharsets.UTF_8), handshakeHandler.isServerForge()));
            } else {
               ByteBuf brand = ByteBufAllocator.DEFAULT.heapBuffer();
               DefinedPacket.writeString("Sloxy Proxy", brand);
               user.unsafe()
                  .sendPacket(
                     new PluginMessage(
                        user.getPendingConnection().getVersion() >= 393 ? "minecraft:brand" : "MC|Brand",
                        DefinedPacket.toArray(brand),
                        handshakeHandler != null && handshakeHandler.isServerForge()
                     )
                  );
               brand.release();
            }
         }

         user.setNeedLogin(false);
         user.setDimension(login.getDimension());
      }
   }

   private void cutThrough(ServerConnection server) {
      if (!this.user.isActive()) {
         server.disconnect("Quitting");
         this.bungee.getLogger().log(Level.WARNING, "[{0}] No client connected for pending server!", this.user);
      } else {
         if (this.user.getPendingConnection().getVersion() >= 764) {
            if (this.user.getServer() == null && this.user.isNeedLogin()) {
               this.user.getPendingConnection().sendLoginSuccess(this.user.getSessionId());
               this.user.getCh().setEncodeProtocol(Protocol.CONFIGURATION);
            } else if (this.user.getCh().getEncodeProtocol() != Protocol.CONFIGURATION) {
               if (this.user.isBundling()) {
                  this.user.toggleBundling();
                  this.user.unsafe().sendPacket(new BundleDelimiter());
               }

               this.user.unsafe().sendPacket(new StartConfiguration());
            }
         }

         if (this.user.getServer() != null) {
            this.user.getServer().disconnect("Quitting");
         }

         this.target.addPlayer(this.user);
         this.user.getPendingConnects().remove(this.target);
         this.user.setServerJoinQueue(null);
         this.user.setDimensionChange(false);
         ServerInfo from = this.user.getServer() == null ? null : this.user.getServer().getInfo();
         this.user.setServer(server);
         this.ch.getHandle().pipeline().get(HandlerBoss.class).setHandler(new DownstreamBridge(this.bungee, this.user, server));
         this.bungee.getPluginManager().callEvent(new ServerSwitchEvent(this.user, from));
         this.thisState = ServerConnector.State.FINISHED;
         throw CancelSendSignal.INSTANCE;
      }
   }

   @Override
   public void handle(EncryptionRequest encryptionRequest) throws Exception {
      throw new QuietException("Server is online mode!");
   }

   @Override
   public void handle(Kick kick) throws Exception {
      ServerInfo def = this.user.updateAndGetNextServer(this.target);
      ServerKickEvent event = new ServerKickEvent(
         this.user, this.target, new BaseComponent[]{kick.getMessage()}, def, ServerKickEvent.State.CONNECTING, Cause.SERVER
      );
      if (event.getKickReason().toLowerCase(Locale.ROOT).contains("outdated") && def != null) {
         event.setCancelled(true);
      }

      if (Balancer.isEnabled()
         && Balancer.isFallback()
         && !Balancer.isServer(this.user.getServer())
         && this.user.getServer() != null
         && !Balancer.isServerCommandBlacklisted(this.user.getServer().getInfo())) {
         event.setCancelled(true);
         event.setCancelServer(Balancer.getBestServer());
      }

      this.bungee.getPluginManager().callEvent(event);
      if (event.isCancelled() && event.getCancelServer() != null) {
         this.obsolete = true;
         this.user.connect(event.getCancelServer(), Reason.KICK_REDIRECT);
         throw CancelSendSignal.INSTANCE;
      } else {
         String message = this.bungee.getTranslation("connect_kick", this.target.getName(), event.getKickReason());
         if (this.user.isDimensionChange()) {
            this.user.disconnect(message);
         } else {
            this.user.sendMessage(message);
         }

         throw CancelSendSignal.INSTANCE;
      }
   }

   @Override
   public void handle(PluginMessage pluginMessage) throws Exception {
      if (BungeeCord.getInstance().config.isForgeSupport()) {
         if (pluginMessage.getTag().equals("REGISTER")) {
            Set<String> channels = ForgeUtils.readRegisteredChannels(pluginMessage);
            boolean isForgeServer = false;
            Iterator var4 = channels.iterator();

            while (true) {
               if (var4.hasNext()) {
                  String channel = (String)var4.next();
                  if (!channel.equals("FML|HS")) {
                     continue;
                  }

                  if (this.user.getServer() != null && this.user.getForgeClientHandler().isHandshakeComplete()) {
                     this.user.getForgeClientHandler().resetHandshake();
                  }

                  isForgeServer = true;
               }

               if (isForgeServer && !this.handshakeHandler.isServerForge()) {
                  this.handshakeHandler.setServerAsForgeServer();
                  this.user.setForgeServerHandler(this.handshakeHandler);
               }
               break;
            }
         }

         if (pluginMessage.getTag().equals("FML|HS") || pluginMessage.getTag().equals("FORGE")) {
            this.handshakeHandler.handle(pluginMessage);
            if (this.user.getForgeClientHandler().checkUserOutdated()) {
               this.ch.close();
               this.user.getPendingConnects().remove(this.target);
            }

            throw CancelSendSignal.INSTANCE;
         }
      }

      this.user.unsafe().sendPacket(pluginMessage);
   }

   @Override
   public void handle(LoginPayloadRequest loginPayloadRequest) {
      this.ch.write(new LoginPayloadResponse(loginPayloadRequest.getId(), null));
   }

   @Override
   public String toString() {
      return "[" + this.user.getName() + "|" + this.user.getAddress() + "] <-> ServerConnector [" + this.target.getName() + "]";
   }

   @Generated
   public ServerConnector(ProxyServer bungee, UserConnection user, BungeeServerInfo target) {
      this.bungee = bungee;
      this.user = user;
      this.target = target;
   }

   @Generated
   public ForgeServerHandler getHandshakeHandler() {
      return this.handshakeHandler;
   }

   private static enum State {
      LOGIN_SUCCESS,
      LOGIN,
      FINISHED;
   }
}
