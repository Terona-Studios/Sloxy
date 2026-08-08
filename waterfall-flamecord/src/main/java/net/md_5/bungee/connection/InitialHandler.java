package net.md_5.bungee.connection;

import com.google.common.base.Preconditions;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.CheckManager;
import dev._2lstudios.flamecord.antibot.LimboFilter;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.balancer.Balancer;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import io.github.waterfallmc.waterfall.utils.UUIDUtils;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import lombok.Generated;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.BungeeServerInfo;
import net.md_5.bungee.EncryptionUtil;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.Util;
import net.md_5.bungee.api.AbstractReconnectHandler;
import net.md_5.bungee.api.Callback;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.ServerPing.PlayerInfo;
import net.md_5.bungee.api.ServerPing.Players;
import net.md_5.bungee.api.ServerPing.Protocol;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ListenerInfo;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Connection.Unsafe;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.PlayerHandshakeEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.event.ServerConnectEvent.Reason;
import net.md_5.bungee.http.HttpClient;
import net.md_5.bungee.jni.cipher.BungeeCipher;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.netty.HandlerBoss;
import net.md_5.bungee.netty.PacketHandler;
import net.md_5.bungee.netty.cipher.CipherDecoder;
import net.md_5.bungee.netty.cipher.CipherEncoder;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.MinecraftDecoder;
import net.md_5.bungee.protocol.PacketWrapper;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.data.PlayerPublicKey;
import net.md_5.bungee.protocol.data.Property;
import net.md_5.bungee.protocol.packet.CookieRequest;
import net.md_5.bungee.protocol.packet.CookieResponse;
import net.md_5.bungee.protocol.packet.EncryptionRequest;
import net.md_5.bungee.protocol.packet.EncryptionResponse;
import net.md_5.bungee.protocol.packet.Handshake;
import net.md_5.bungee.protocol.packet.Kick;
import net.md_5.bungee.protocol.packet.LegacyHandshake;
import net.md_5.bungee.protocol.packet.LegacyPing;
import net.md_5.bungee.protocol.packet.LoginAcknowledged;
import net.md_5.bungee.protocol.packet.LoginPayloadRequest;
import net.md_5.bungee.protocol.packet.LoginPayloadResponse;
import net.md_5.bungee.protocol.packet.LoginRequest;
import net.md_5.bungee.protocol.packet.LoginSuccess;
import net.md_5.bungee.protocol.packet.PingPacket;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.protocol.packet.StatusRequest;
import net.md_5.bungee.protocol.packet.StatusResponse;
import net.md_5.bungee.util.AllowedCharacters;
import net.md_5.bungee.util.BufUtil;
import net.md_5.bungee.util.QuietException;

public class InitialHandler extends PacketHandler implements PendingConnection {
   private static final String MOJANG_AUTH_URL = System.getProperty(
      "waterfall.auth.url", "https://sessionserver.mojang.com/session/minecraft/hasJoined?username=%s&serverId=%s%s"
   );
   private final BungeeCord bungee;
   private ChannelWrapper ch;
   private final ListenerInfo listener;
   private Handshake handshake;
   private LoginRequest loginRequest;
   private EncryptionRequest request;
   private PluginMessage brandMessage;
   private String clientBrand;
   private final Set<String> registeredChannels = new HashSet<>();
   private InitialHandler.State thisState = InitialHandler.State.HANDSHAKE;
   private int loginPayloadId;
   private final Map<Integer, CompletableFuture<byte[]>> requestedLoginPayloads = new HashMap<>();
   private final Queue<InitialHandler.CookieFuture> requestedCookies = new LinkedList<>();
   private final Unsafe unsafe = new Unsafe() {
      @Override
      public void sendPacket(DefinedPacket packet) {
         InitialHandler.this.ch.write(packet);
      }

      @Override
      public void sendPacketQueued(DefinedPacket packet) {
         throw new UnsupportedOperationException("Not supported");
      }
   };
   private boolean onlineMode = BungeeCord.getInstance().config.isOnlineMode();
   private InetSocketAddress virtualHost;
   private String name;
   private UUID uniqueId;
   private UUID offlineId;
   private UUID rewriteId;
   private LoginResult loginProfile;
   private boolean legacy;
   private String extraDataInHandshake = "";
   private boolean chainedProxyForwardedData;
   private boolean transferred;
   private UserConnection userCon;
   private boolean processing = false;
   private static final boolean ACCEPT_INVALID_PACKETS = Boolean.parseBoolean(System.getProperty("waterfall.acceptInvalidPackets", "false"));
   private static final Pattern FML_PATTERN = Pattern.compile("\u0000FML.*\u0000");

   @Override
   public boolean shouldHandle(PacketWrapper packet) throws Exception {
      return !this.ch.isClosing();
   }

   private boolean canSendKickMessage() {
      return this.thisState == InitialHandler.State.USERNAME
         || this.thisState == InitialHandler.State.ENCRYPT
         || this.thisState == InitialHandler.State.FINISHING;
   }

   @Override
   public void connected(ChannelWrapper channel) throws Exception {
      this.ch = channel;
   }

   @Override
   public void exception(Throwable t) throws Exception {
      if (this.canSendKickMessage()) {
         this.disconnect(ChatColor.RED + Util.exception(t));
      } else {
         this.ch.close();
      }
   }

   @Override
   public void handle(PacketWrapper packet) throws Exception {
      if (packet.packet == null) {
         throw new QuietException("Unexpected packet received during initial handler process!\n" + BufUtil.dump(packet.buf, 16));
      }
   }

   @Override
   public void handle(PluginMessage pluginMessage) throws Exception {
      try {
         this.relayMessage(pluginMessage);
      } catch (IllegalArgumentException | IllegalStateException var3) {
         if (MinecraftDecoder.DEBUG) {
            throw var3;
         } else {
            throw new QuietException(var3.getMessage());
         }
      }
   }

   @Override
   public void handle(LegacyHandshake legacyHandshake) throws Exception {
      Preconditions.checkState(!this.legacy, "Not expecting LegacyHandshake");
      this.legacy = true;
      this.ch.close(this.bungee.getTranslation("outdated_client", this.bungee.getGameVersion()));
   }

   @Override
   public void handle(LegacyPing ping) throws Exception {
      Preconditions.checkState(!this.legacy, "Not expecting LegacyPing");
      this.legacy = true;
      final boolean v1_5 = ping.isV1_5();
      ServerInfo forced = AbstractReconnectHandler.getForcedHost(this);
      String motd = forced != null ? forced.getMotd() : this.listener.getMotd();
      final int protocol = this.bungee.getProtocolVersion();
      Callback<ServerPing> pingBack = new Callback<ServerPing>() {
         public void done(ServerPing result, Throwable error) {
            if (error != null) {
               result = InitialHandler.this.getPingInfo(InitialHandler.this.bungee.getTranslation("ping_cannot_connect"), protocol);
               InitialHandler.this.bungee.getLogger().log(Level.WARNING, "Error pinging remote server", error);
            }

            Callback<ProxyPingEvent> callback = new Callback<ProxyPingEvent>() {
               public void done(ProxyPingEvent result, Throwable errorx) {
                  ServerPing legacy = result.getResponse();
                  if (legacy == null) {
                     InitialHandler.this.ch.close();
                  } else {
                     String kickMessage;
                     if (v1_5) {
                        kickMessage = ChatColor.DARK_BLUE
                           + "\u0000127\u0000"
                           + legacy.getVersion().getName()
                           + "\u0000"
                           + InitialHandler.getFirstLine(legacy.getDescription())
                           + "\u0000"
                           + (legacy.getPlayers() != null ? legacy.getPlayers().getOnline() : "-1")
                           + "\u0000"
                           + (legacy.getPlayers() != null ? legacy.getPlayers().getMax() : "-1");
                     } else {
                        kickMessage = ChatColor.stripColor(InitialHandler.getFirstLine(legacy.getDescription()))
                           + "§"
                           + (legacy.getPlayers() != null ? legacy.getPlayers().getOnline() : "-1")
                           + "§"
                           + (legacy.getPlayers() != null ? legacy.getPlayers().getMax() : "-1");
                     }

                     InitialHandler.this.ch.close(kickMessage);
                  }
               }
            };
            InitialHandler.this.bungee
               .getPluginManager()
               .callEvent(new ProxyPingEvent(InitialHandler.this, result, InitialHandler.this.eventLoopCallback(callback)));
         }
      };
      if (forced != null && this.listener.isPingPassthrough()) {
         ((BungeeServerInfo)forced).ping(pingBack, this.bungee.getProtocolVersion());
      } else {
         pingBack.done(this.getPingInfo(motd, protocol), null);
      }
   }

   private static String getFirstLine(String str) {
      int pos = str.indexOf(10);
      return pos == -1 ? str : str.substring(0, pos);
   }

   private ServerPing getPingInfo(String motd, int protocol) {
      return new ServerPing(
         new Protocol("Sloxy Proxy", protocol),
         new Players(this.listener.getMaxPlayers(), this.bungee.getOnlineCount(), null),
         motd,
         BungeeCord.getInstance().config.getFaviconObject()
      );
   }

   @Override
   public void handle(StatusRequest statusRequest) throws Exception {
      Preconditions.checkState(this.thisState == InitialHandler.State.STATUS, "Not expecting STATUS");
      this.thisState = null;
      Preconditions.checkState(!this.processing, "Cannot request STATUS while processing another packet");
      this.processing = true;
      ServerInfo forced = AbstractReconnectHandler.getForcedHost(this);
      final int protocol = ProtocolConstants.SUPPORTED_VERSION_IDS.contains(this.handshake.getProtocolVersion())
         ? this.handshake.getProtocolVersion()
         : this.bungee.getProtocolVersion();
      Callback<ServerPing> pingBack = new Callback<ServerPing>() {
         public void done(ServerPing result, Throwable error) {
            if (error != null) {
               result = InitialHandler.this.getPingInfo(InitialHandler.this.bungee.getTranslation("ping_cannot_connect"), protocol);
               InitialHandler.this.bungee.getLogger().log(Level.WARNING, "Error pinging remote server", error);
            }

            Callback<ProxyPingEvent> callback = new Callback<ProxyPingEvent>() {
               public void done(ProxyPingEvent pingResult, Throwable errorx) {
                  if (pingResult.getResponse() == null) {
                     InitialHandler.this.ch.close();
                  } else if (!InitialHandler.this.ch.isClosed()) {
                     if (ProtocolConstants.isBeforeOrEq(InitialHandler.this.handshake.getProtocolVersion(), 47)) {
                        Gson gson = InitialHandler.this.handshake.getProtocolVersion() == 4 ? BungeeCord.getInstance().gsonLegacy : PingHandler.gson;
                        JsonElement element = gson.toJsonTree(pingResult.getResponse());
                        Preconditions.checkArgument(element.isJsonObject(), "Response is not a JSON object");
                        JsonObject object = element.getAsJsonObject();
                        object.addProperty("description", pingResult.getResponse().getDescription());
                        InitialHandler.this.unsafe.sendPacket(new StatusResponse(gson.toJson(element)));
                     } else {
                        Gson gson = PingHandler.gson;
                        InitialHandler.this.unsafe.sendPacket(new StatusResponse(gson.toJson(pingResult.getResponse())));
                        InitialHandler.this.thisState = InitialHandler.State.PING;
                     }

                     if (InitialHandler.this.bungee.getConnectionThrottle() != null) {
                        InitialHandler.this.bungee.getConnectionThrottle().unthrottle(InitialHandler.this.getSocketAddress());
                     }
                  }
               }
            };
            InitialHandler.this.bungee
               .getPluginManager()
               .callEvent(new ProxyPingEvent(InitialHandler.this, result, InitialHandler.this.eventLoopCallback(callback)));
         }
      };
      if (forced != null && this.listener.isPingPassthrough()) {
         ((BungeeServerInfo)forced).ping(pingBack, this.handshake.getProtocolVersion());
      } else {
         FlameCordConfiguration config = FlameCord.getInstance().getFlameCordConfiguration();
         PlayerInfo[] sample = null;
         int maxPlayers = this.listener.getMaxPlayers();
         int onlinePlayers = this.bungee.getOnlineCount();
         if (config.isFakePlayersEnabled()) {
            onlinePlayers += config.getFakePlayersAmount(onlinePlayers);
         }

         if (config.isMaxPlayersEnabled()) {
            maxPlayers = config.isMaxPlayersOneMore() ? onlinePlayers + 1 : config.getMaxPlayersAmount();
         }

         String motd;
         if (config.isMaintenanceEnabled()) {
            motd = config.getMaintenanceMotd();
         } else if (config.isMotdEnabled()) {
            motd = config.getMOTD(maxPlayers, onlinePlayers, protocol);
         } else {
            motd = forced != null ? forced.getMotd() : this.listener.getMotd();
         }

         if (config.isMotdServerPlaceholders()) {
            for (ServerInfo serverInfo : this.bungee.getServers().values()) {
               motd.replace("%server_" + serverInfo.getName() + "%", String.valueOf(serverInfo.getPlayers().size()));
            }
         }

         String protocolName;
         if (config.isMaintenanceEnabled()) {
            protocolName = config.getMaintenanceProtocol();
         } else if (config.isProtocolEnabled()) {
            protocolName = config.getProtocolName(maxPlayers, onlinePlayers);
         } else {
            protocolName = "Sloxy Proxy";
         }

         int customProtocol = config.isProtocolEnabled() && config.isProtocolAlwaysShow() ? -1 : protocol;
         if (config.isMaintenanceEnabled()) {
            UUID fakeUuid = new UUID(0L, 0L);
            String[] sampleString = config.getMaintenanceSample().toArray(new String[0]);
            sample = new PlayerInfo[sampleString.length];

            for (int i = 0; i < sampleString.length; i++) {
               sample[i] = new PlayerInfo(sampleString[i], fakeUuid);
            }
         } else if (config.isSampleEnabled()) {
            UUID fakeUuid = new UUID(0L, 0L);
            String[] sampleString = config.getSample(maxPlayers, onlinePlayers, protocol);
            sample = new PlayerInfo[sampleString.length];

            for (int i = 0; i < sampleString.length; i++) {
               sample[i] = new PlayerInfo(sampleString[i], fakeUuid);
            }
         }

         pingBack.done(
            new ServerPing(
               new Protocol(protocolName, customProtocol),
               new Players(maxPlayers, onlinePlayers, sample),
               motd,
               BungeeCord.getInstance().config.getFaviconObject()
            ),
            null
         );
      }

      this.thisState = InitialHandler.State.PING;
      this.processing = false;
   }

   @Override
   public void handle(PingPacket ping) throws Exception {
      Preconditions.checkState(this.thisState == InitialHandler.State.PING, "Not expecting PING");
      Preconditions.checkState(!this.processing, "Cannot request PING while processing another packet");
      this.processing = true;
      this.unsafe.sendPacket(ping);
      this.disconnect("");
      if (this.bungee.getConnectionThrottle() != null) {
         this.bungee.getConnectionThrottle().unthrottle(this.getSocketAddress());
      }

      this.ch.close();
   }

   @Override
   public void handle(Handshake handshake) throws Exception {
      Preconditions.checkState(this.thisState == InitialHandler.State.HANDSHAKE && !this.legacy, "Not expecting HANDSHAKE");
      Preconditions.checkState(!this.processing, "Cannot request " + this.thisState.name() + " while processing another packet");
      this.processing = true;
      this.handshake = handshake;
      this.ch.setVersion(handshake.getProtocolVersion());
      this.ch.getHandle().pipeline().remove("legacy-kick");
      this.extractExtraDataFromHandshake(handshake);
      if (FlameCord.getInstance().getFlameCordConfiguration().isChainedProxySupportEnabled() && this.containsBungeeForwardedData()) {
         this.setForwardedData(handshake);
      }

      this.normalizeSrvHost(handshake);
      SocketAddress remoteAddress = this.ch.getRemoteAddress();
      AddressData addressData = FlameCord.getInstance().getAddressDataManager().getAddressData(remoteAddress);
      CheckManager checkManager = FlameCord.getInstance().getCheckManager();
      int protocol = handshake.getRequestedProtocol();
      if (protocol == 1) {
         addressData.addPing();
         if (checkManager.getRatelimitCheck().check(remoteAddress, protocol)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(remoteAddress.toString());
            this.ch.close();
            return;
         }

         if (checkManager.getProxyCheck().check(remoteAddress)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(remoteAddress.toString());
            this.ch.close();
            return;
         }
      }

      if (protocol == 2) {
         this.thisState = InitialHandler.State.USERNAME;
         this.ch.setProtocol(net.md_5.bungee.protocol.Protocol.LOGIN);
         addressData.addConnection();
         if (checkManager.getRatelimitCheck().check(remoteAddress, protocol)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(remoteAddress.toString());
            this.disconnect(this.bungee.getTranslation("antibot_ratelimit", addressData.getConnectionsSecond()));
            return;
         }

         if (checkManager.getProxyCheck().check(remoteAddress)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(remoteAddress.toString());
            this.disconnect(this.bungee.getTranslation("antibot_proxy"));
            return;
         }

         this.thisState = InitialHandler.State.HANDSHAKE;
         this.ch.setProtocol(net.md_5.bungee.protocol.Protocol.HANDSHAKE);
      }

      if (this.firePlayerHandshakeEvent(handshake)) {
         this.ch.close();
      } else if (!this.ch.isClosing()) {
         switch (handshake.getRequestedProtocol()) {
            case 1:
               this.handleStatusHandshake();
               break;
            case 2:
            case 3:
               if (!this.handleLoginHandshake(handshake)) {
                  return;
               }
               break;
            default:
               throw new QuietException("Cannot request protocol " + handshake.getRequestedProtocol());
         }

         this.processing = false;
      }
   }

   private boolean containsBungeeForwardedData() {
      return this.extraDataInHandshake.contains("\u0000") && !this.extraDataInHandshake.equals(this.findFMLData());
   }

   private String findFMLData() {
      Matcher matcher = FML_PATTERN.matcher(this.extraDataInHandshake);
      return matcher.find() ? matcher.group() : null;
   }

   private void setForwardedData(Handshake handshake) {
      String[] split = this.extraDataInHandshake.split("\u0000");
      if (split.length >= 4) {
         int lastIndex = split.length - 1;
         int ipIndex = lastIndex - 2;
         int uuidIndex = lastIndex - 1;
         String originalIP = split[ipIndex];
         String playerUniqueId = split[uuidIndex];
         String playerSkin = split[lastIndex];
         if (playerUniqueId.length() == 32) {
            this.uniqueId = UUID.fromString(
               playerUniqueId.substring(0, 8)
                  + "-"
                  + playerUniqueId.substring(8, 12)
                  + "-"
                  + playerUniqueId.substring(12, 16)
                  + "-"
                  + playerUniqueId.substring(16, 20)
                  + "-"
                  + playerUniqueId.substring(20, 32)
            );
            TypeToken<Property[]> propertiesType = new TypeToken<Property[]>() {};
            Property[] properties = LoginResult.GSON.fromJson(playerSkin, propertiesType.getType());
            this.loginProfile = new LoginResult(playerUniqueId, this.name, properties);
            this.ch.setRemoteAddress(new InetSocketAddress(originalIP, handshake.getPort()));
            StringBuilder newExtraDataInHandshake = new StringBuilder();

            for (int i = 0; i < ipIndex; i++) {
               newExtraDataInHandshake.append("\u0000").append(split[i]);
            }

            this.extraDataInHandshake = newExtraDataInHandshake.toString();
            this.chainedProxyForwardedData = true;
         }
      }
   }

   private void extractExtraDataFromHandshake(Handshake handshake) {
      if (handshake.getHost().contains("\u0000")) {
         String[] split = handshake.getHost().split("\u0000", 2);
         handshake.setHost(split[0]);
         this.extraDataInHandshake = "\u0000" + split[1];
      }
   }

   private void normalizeSrvHost(Handshake handshake) {
      if (handshake.getHost().endsWith(".")) {
         handshake.setHost(handshake.getHost().substring(0, handshake.getHost().length() - 1));
      }

      this.virtualHost = InetSocketAddress.createUnresolved(handshake.getHost(), handshake.getPort());
   }

   private boolean firePlayerHandshakeEvent(Handshake handshake) {
      return this.bungee.getPluginManager().callEvent(new PlayerHandshakeEvent(this, handshake)).isCancelled();
   }

   private void handleStatusHandshake() {
      if (FlameCord.getInstance().getFlameCordConfiguration().isLoggerInitialhandler()) {
         this.bungee.getLogger().log(Level.INFO, "{0} has pinged", this);
      }

      this.thisState = InitialHandler.State.STATUS;
      this.ch.setProtocol(net.md_5.bungee.protocol.Protocol.STATUS);
   }

   private boolean handleLoginHandshake(Handshake handshake) {
      this.transferred = handshake.getRequestedProtocol() == 3;
      if (FlameCord.getInstance().getFlameCordConfiguration().isLoggerInitialhandler()) {
         this.bungee.getLogger().log(Level.INFO, "{0} has connected", this);
      }

      this.thisState = InitialHandler.State.USERNAME;
      this.ch.setProtocol(net.md_5.bungee.protocol.Protocol.LOGIN);
      if (!ProtocolConstants.SUPPORTED_VERSION_IDS.contains(handshake.getProtocolVersion())) {
         if (handshake.getProtocolVersion() > this.bungee.getProtocolVersion()) {
            this.disconnect(this.bungee.getTranslation("outdated_server", this.bungee.getGameVersion()));
         } else {
            this.disconnect(this.bungee.getTranslation("outdated_client", this.bungee.getGameVersion()));
         }

         return false;
      } else if (this.transferred && this.bungee.config.isRejectTransfers()) {
         this.disconnect(this.bungee.getTranslation("reject_transfer"));
         return false;
      } else {
         if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotLatencyEnabled()) {
            AddressData addressData = FlameCord.getInstance().getAddressDataManager().getAddressData(this.ch.getRemoteAddress());
            addressData.startLatency();
         }

         return true;
      }
   }

   @Override
   public void handle(LoginRequest loginRequest) throws Exception {
      Preconditions.checkState(this.thisState == InitialHandler.State.USERNAME && this.loginRequest == null, "Not expecting USERNAME");
      Preconditions.checkState(!this.processing, "Cannot request " + this.thisState.name() + " while processing another packet");
      this.processing = true;
      if (!FlameCord.getInstance().getFlameCordConfiguration().isAllowInvalidNames() && !this.isLoginNameValid(loginRequest)) {
         this.disconnect(this.bungee.getTranslation("name_invalid"));
      } else if (this.validateEarlySecureProfile(loginRequest)) {
         this.loginRequest = loginRequest;
         SocketAddress remoteAddress = this.ch.getRemoteAddress();
         AddressData addressData = FlameCord.getInstance().getAddressDataManager().getAddressData(remoteAddress);
         CheckManager checkManager = FlameCord.getInstance().getCheckManager();
         String name = this.getName();
         addressData.addNickname(name);
         if (checkManager.getReconnectCheck().check(remoteAddress, this.ch.getChannel(), name)) {
            int remainingConnections = Math.max(
               0, FlameCord.getInstance().getFlameCordConfiguration().getAntibotReconnectAttempts() - addressData.getTotalConnections()
            );
            int remainingPings = Math.max(0, FlameCord.getInstance().getFlameCordConfiguration().getAntibotReconnectPings() - addressData.getTotalPings());
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(name);
            this.disconnect(
               this.bungee
                  .getTranslation(
                     "antibot_reconnect_message",
                     remainingConnections == 0 ? "" : this.bungee.getTranslation("antibot_reconnect_reconnect", remainingConnections),
                     remainingPings == 0 ? "" : this.bungee.getTranslation("antibot_reconnect_ping", remainingPings)
                  )
            );
         } else if (checkManager.getLockdownCheck().check(remoteAddress, name)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(name);
            this.disconnect(this.bungee.getTranslation("antibot_lockdown"));
         } else if (checkManager.getLatencyCheck().check(remoteAddress)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(name);
            this.disconnect(this.bungee.getTranslation("antibot_latency", addressData.getLatency()));
         } else if (checkManager.getAccountsCheck().check(remoteAddress, name)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(name);
            this.disconnect(this.bungee.getTranslation("antibot_accounts", addressData.getNicknames().size()));
         } else if (checkManager.getNicknameCheck().check(remoteAddress)) {
            FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(name);
            this.disconnect(this.bungee.getTranslation("antibot_nickname", name));
         } else {
            LimboFilter.checkAsyncIfNeeded(this);
         }
      }
   }

   public void delayedHandleOfLoginRequset() {
      if (FlameCord.getInstance().getFlameCordConfiguration().isMaintenanceEnabled()
         && !FlameCord.getInstance().getFlameCordConfiguration().getMaintenanceWhitelist().contains(this.getName())) {
         this.disconnect(FlameCord.getInstance().getFlameCordConfiguration().getMaintenanceKick());
      } else if (this.isProxyFull()) {
         this.disconnect(this.bungee.getTranslation("proxy_full"));
      } else if (this.hasOfflineDuplicate()) {
         this.disconnect(this.bungee.getTranslation("already_connected_proxy"));
      } else {
         this.firePreLoginEvent();
      }
   }

   private boolean isLoginNameValid(LoginRequest loginRequest) {
      return AllowedCharacters.isValidName(loginRequest.getData(), this.onlineMode);
   }

   private boolean validateEarlySecureProfile(LoginRequest loginRequest) throws GeneralSecurityException {
      if (!BungeeCord.getInstance().config.isEnforceSecureProfile() || this.getVersion() >= 761) {
         return true;
      } else if (this.handshake.getProtocolVersion() < 759) {
         this.disconnect(this.bungee.getTranslation("secure_profile_unsupported"));
         return false;
      } else {
         PlayerPublicKey publicKey = loginRequest.getPublicKey();
         if (publicKey == null) {
            this.disconnect(this.bungee.getTranslation("secure_profile_required"));
            return false;
         } else if (Instant.ofEpochMilli(publicKey.getExpiry()).isBefore(Instant.now())) {
            this.disconnect(this.bungee.getTranslation("secure_profile_expired"));
            return false;
         } else if (this.getVersion() < 760 && !EncryptionUtil.check(publicKey, null)) {
            this.disconnect(this.bungee.getTranslation("secure_profile_invalid"));
            return false;
         } else {
            return true;
         }
      }
   }

   private boolean isProxyFull() {
      int limit = BungeeCord.getInstance().config.getPlayerLimit();
      return limit > 0 && this.bungee.getOnlineCount() >= limit;
   }

   private boolean hasOfflineDuplicate() {
      return !this.isOnlineMode() && this.bungee.getPlayer(this.getUniqueId()) != null;
   }

   private void firePreLoginEvent() {
      Callback<PreLoginEvent> callback = new Callback<PreLoginEvent>() {
         public void done(PreLoginEvent result, Throwable error) {
            if (result.isCancelled()) {
               BaseComponent reason = result.getReason();
               InitialHandler.this.disconnect(reason != null ? reason : TextComponent.fromLegacy(InitialHandler.this.bungee.getTranslation("kick_message")));
            } else {
               if (InitialHandler.this.onlineMode && !InitialHandler.this.chainedProxyForwardedData) {
                  InitialHandler.this.thisState = InitialHandler.State.ENCRYPT;
                  InitialHandler.this.unsafe().sendPacket(InitialHandler.this.request = EncryptionUtil.encryptRequest());
               } else {
                  InitialHandler.this.thisState = InitialHandler.State.FINISHING;
                  InitialHandler.this.ch.scheduleIfNecessary(() -> {
                     if (!InitialHandler.this.ch.isClosing()) {
                        InitialHandler.this.finish();
                     }
                  });
               }

               InitialHandler.this.processing = false;
            }
         }
      };
      this.bungee.getPluginManager().callEvent(new PreLoginEvent(this, this.eventLoopCallback(callback)));
   }

   @Override
   public void handle(EncryptionResponse encryptResponse) throws Exception {
      Preconditions.checkState(this.thisState == InitialHandler.State.ENCRYPT, "Not expecting ENCRYPT");
      Preconditions.checkState(EncryptionUtil.check(this.loginRequest.getPublicKey(), encryptResponse, this.request), "Invalid verification");
      this.thisState = InitialHandler.State.FINISHING;
      Preconditions.checkState(!this.processing, "Cannot request ENCRYPT while processing another packet");
      this.processing = true;
      SecretKey sharedKey = EncryptionUtil.getSecret(encryptResponse, this.request);
      if (sharedKey instanceof SecretKeySpec && sharedKey.getEncoded().length != 16) {
         this.ch.close();
      } else {
         BungeeCipher decrypt = EncryptionUtil.getCipher(false, sharedKey);
         this.ch.addBefore("frame-decoder", "decrypt", new CipherDecoder(decrypt));
         BungeeCipher encrypt = EncryptionUtil.getCipher(true, sharedKey);
         this.ch.addBefore("frame-prepender-compress", "encrypt", new CipherEncoder(encrypt));
         this.ch.updateComposite();
         String encName = URLEncoder.encode(this.getName(), "UTF-8");
         MessageDigest sha = MessageDigest.getInstance("SHA-1");

         for (byte[] bit : new byte[][]{
            this.request.getServerId().getBytes("ISO_8859_1"), sharedKey.getEncoded(), EncryptionUtil.keys.getPublic().getEncoded()
         }) {
            sha.update(bit);
         }

         String encodedHash = URLEncoder.encode(new BigInteger(sha.digest()).toString(16), "UTF-8");
         String preventProxy = BungeeCord.getInstance().config.isPreventProxyConnections() && this.getSocketAddress() instanceof InetSocketAddress
            ? "&ip=" + URLEncoder.encode(this.getAddress().getAddress().getHostAddress(), "UTF-8")
            : "";
         String authURL = String.format(MOJANG_AUTH_URL, encName, encodedHash, preventProxy);
         Callback<String> handler = new Callback<String>() {
            public void done(String result, Throwable error) {
               if (error == null) {
                  LoginResult obj = LoginResult.GSON.fromJson(result, LoginResult.class);
                  if (obj != null && obj.getId() != null) {
                     InitialHandler.this.loginProfile = obj;
                     InitialHandler.this.name = obj.getName();
                     if (InitialHandler.this.uniqueId == null) {
                        InitialHandler.this.uniqueId = Util.getUUID(obj.getId());
                     }

                     InitialHandler.this.finish();
                     return;
                  }

                  InitialHandler.this.disconnect(InitialHandler.this.bungee.getTranslation("offline_mode_player"));
               } else {
                  InitialHandler.this.disconnect(InitialHandler.this.bungee.getTranslation("mojang_fail"));
                  InitialHandler.this.bungee
                     .getLogger()
                     .log(Level.SEVERE, "Error authenticating " + InitialHandler.this.getName() + " with minecraft.net", error);
               }
            }
         };
         HttpClient.get(authURL, this.ch.getHandle().eventLoop(), handler);
      }
   }

   private void finish() {
      this.offlineId = UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.getName()).getBytes(StandardCharsets.UTF_8));
      if (this.uniqueId == null) {
         this.uniqueId = this.offlineId;
      }

      this.rewriteId = this.bungee.config.isIpForward() ? this.uniqueId : this.offlineId;
      if (BungeeCord.getInstance().config.isEnforceSecureProfile() && this.getVersion() >= 760 && this.getVersion() < 761) {
         boolean secure = false;

         try {
            secure = EncryptionUtil.check(this.loginRequest.getPublicKey(), this.uniqueId);
         } catch (GeneralSecurityException var4) {
         }

         if (!secure) {
            this.disconnect(this.bungee.getTranslation("secure_profile_invalid"));
            return;
         }
      }

      ProxiedPlayer oldName = this.bungee.getPlayer(this.getName());
      if (oldName != null) {
         this.disconnect(this.bungee.getTranslation("already_connected_proxy"));
      } else {
         if (this.isOnlineMode()) {
            ProxiedPlayer oldID = this.bungee.getPlayer(this.getUniqueId());
            if (oldID != null) {
               this.disconnect(this.bungee.getTranslation("already_connected_proxy"));
               return;
            }
         }

         if (LimboFilter.isOnChecking(this.getName())) {
            this.disconnect(this.bungee.getTranslation("already_connected_proxy"));
         } else {
            boolean needCheck = FlameCord.getInstance()
               .getCheckManager()
               .getLimboCheck()
               .check(this.ch.getRemoteAddress(), this.ch.getChannel(), this.getName());
            if (needCheck) {
               this.userCon = new UserConnection(this.bungee, this.ch, this.getName(), this);
               this.userCon.setCompressionThreshold(BungeeCord.getInstance().config.getCompressionThreshold());
               LimboFilter.connectToBotFilter(this.userCon);
            } else {
               Callback<LoginEvent> complete = new Callback<LoginEvent>() {
                  public void done(LoginEvent result, Throwable error) {
                     if (result.isCancelled()) {
                        BaseComponent reason = result.getReason();
                        InitialHandler.this.disconnect(
                           reason != null ? reason : TextComponent.fromLegacy(InitialHandler.this.bungee.getTranslation("kick_message"))
                        );
                     } else {
                        InitialHandler.this.userCon = new UserConnection(
                           InitialHandler.this.bungee, InitialHandler.this.ch, InitialHandler.this.getName(), InitialHandler.this
                        );
                        InitialHandler.this.userCon.setCompressionThreshold(BungeeCord.getInstance().config.getCompressionThreshold());
                        InitialHandler.this.sendLoginSuccessIfRequired();
                        InitialHandler.this.finish2();
                     }
                  }
               };
               this.bungee.getPluginManager().callEvent(new LoginEvent(this, this.eventLoopCallback(complete), this.getLoginProfile()));
            }
         }
      }
   }

   private void sendLoginSuccessIfRequired() {
      if (this.getVersion() < 764) {
         this.unsafe
            .sendPacket(new LoginSuccess(this.getRewriteId(), this.getName(), this.loginProfile == null ? null : this.loginProfile.getProperties(), null));
         this.ch.setProtocol(net.md_5.bungee.protocol.Protocol.GAME);
      }
   }

   private void finish2() {
      if (!this.userCon.init()) {
         this.disconnect(this.bungee.getTranslation("already_connected_proxy"));
      } else {
         this.ch.getHandle().pipeline().get(HandlerBoss.class).setHandler(new UpstreamBridge(this.bungee, this.userCon));
         ServerInfo initialServer;
         if (this.bungee.getReconnectHandler() != null) {
            initialServer = this.bungee.getReconnectHandler().getServer(this.userCon);
         } else {
            initialServer = AbstractReconnectHandler.getForcedHost(this);
         }

         if (Balancer.isEnabled() && Balancer.isOnJoin()) {
            initialServer = Balancer.getBestServer();
         }

         if (initialServer == null) {
            initialServer = this.bungee.getServerInfo(this.listener.getDefaultServer());
         }

         Callback<PostLoginEvent> complete = new Callback<PostLoginEvent>() {
            public void done(PostLoginEvent result, Throwable error) {
               InitialHandler.this.userCon.connect(result.getTarget(), null, true, Reason.JOIN_PROXY);
            }
         };
         this.bungee.getPluginManager().callEvent(new PostLoginEvent(this.userCon, initialServer, this.eventLoopCallback(complete)));
      }
   }

   @Override
   public void handle(LoginPayloadResponse response) throws Exception {
      CompletableFuture<byte[]> future;
      synchronized (this.requestedLoginPayloads) {
         future = this.requestedLoginPayloads.remove(response.getId());
      }

      Preconditions.checkState(future != null, "Unexpected custom LoginPayloadResponse");
      future.complete(response.getData());
      throw CancelSendSignal.INSTANCE;
   }

   @Override
   public void handle(LoginAcknowledged loginAcknowledged) throws Exception {
      this.disconnect("Unexpected LoginAcknowledged");
   }

   @Override
   public void handle(CookieResponse cookieResponse) {
      InitialHandler.CookieFuture future;
      synchronized (this.requestedCookies) {
         future = this.requestedCookies.peek();
         if (future != null) {
            if (future.cookie.equals(cookieResponse.getCookie())) {
               Preconditions.checkState(future == this.requestedCookies.poll(), "requestedCookies queue mismatch");
            } else {
               future = null;
            }
         }
      }

      if (future != null) {
         future.getFuture().complete(cookieResponse.getData());
         throw CancelSendSignal.INSTANCE;
      } else {
         Preconditions.checkState(this.userCon != null, "not requested cookie received");
      }
   }

   @Override
   public void disconnect(String reason) {
      if (this.canSendKickMessage()) {
         this.disconnect(TextComponent.fromLegacyTextFast(reason));
      } else {
         this.ch.close();
      }
   }

   @Override
   public void disconnect(BaseComponent... reason) {
      this.disconnect(TextComponent.fromArray(reason));
   }

   @Override
   public void disconnect(BaseComponent reason) {
      if (this.canSendKickMessage()) {
         this.ch.delayedClose(new Kick(reason));
      } else {
         this.ch.close();
      }
   }

   @Override
   public String getName() {
      return this.name != null ? this.name : (this.loginRequest == null ? null : this.loginRequest.getData());
   }

   @Override
   public int getVersion() {
      return this.handshake == null ? -1 : this.handshake.getProtocolVersion();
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
   public Unsafe unsafe() {
      return this.unsafe;
   }

   @Override
   public void setOnlineMode(boolean onlineMode) {
      Preconditions.checkState(this.thisState == InitialHandler.State.USERNAME, "Can only set online mode status whilst state is username");
      this.onlineMode = onlineMode;
   }

   @Override
   public void setUniqueId(UUID uuid) {
      Preconditions.checkNotNull(uuid, "uuid");
      Preconditions.checkState(
         this.thisState == InitialHandler.State.USERNAME || this.thisState == InitialHandler.State.FINISHING && this.userCon == null,
         "Can only set uuid before login completion"
      );
      this.uniqueId = uuid;
      if (this.offlineId != null) {
         this.rewriteId = this.bungee.config.isIpForward() ? uuid : this.offlineId;
      }
   }

   @Override
   public String getUUID() {
      return UUIDUtils.undash(this.uniqueId.toString());
   }

   @Override
   public String toString() {
      return "[" + this.getSocketAddress() + (this.getName() != null ? "|" + this.getName() : "") + "] <-> InitialHandler";
   }

   @Override
   public boolean isConnected() {
      return !this.ch.isClosed();
   }

   public void relayMessage(PluginMessage input) throws Exception {
      this.relayMessage0(input);
   }

   public boolean relayMessage0(PluginMessage input) throws Exception {
      if (!input.getTag().equals("REGISTER") && !input.getTag().equals("minecraft:register")) {
         if (input.getTag().equals("UNREGISTER") || input.getTag().equals("minecraft:unregister")) {
            String content = new String(input.getData(), StandardCharsets.UTF_8);

            for (String id : content.split("\u0000")) {
               this.registeredChannels.remove(id);
            }

            return true;
         } else if (!input.getTag().equals("MC|Brand") && !input.getTag().equals("minecraft:brand")) {
            return false;
         } else {
            this.brandMessage = input;
            return true;
         }
      } else {
         String content = new String(input.getData(), StandardCharsets.UTF_8);

         for (String id : content.split("\u0000")) {
            Preconditions.checkState(
               this.registeredChannels.size() <= this.bungee.getConfig().getPluginChannelLimit(),
               "Too many registered channels. This limit can be configured in the waterfall.yml"
            );
            Preconditions.checkArgument(
               id.length() <= this.bungee.getConfig().getPluginChannelNameLimit(), "Channel name too long. This limit can be configured in the waterfall.yml"
            );
            this.registeredChannels.add(id);
         }

         return true;
      }
   }

   @Override
   public CompletableFuture<byte[]> retrieveCookie(String cookie) {
      Preconditions.checkState(this.getVersion() >= 766, "Cookies are only supported in 1.20.5 and above");
      Preconditions.checkState(this.loginRequest != null, "Cannot retrieve cookies for status or legacy connections");
      if (cookie.indexOf(58) == -1) {
         cookie = "minecraft:" + cookie;
      }

      CompletableFuture<byte[]> future = new CompletableFuture<>();
      synchronized (this.requestedCookies) {
         this.requestedCookies.add(new InitialHandler.CookieFuture(cookie, future));
      }

      this.unsafe.sendPacket(new CookieRequest(cookie));
      return future;
   }

   @Override
   public CompletableFuture<byte[]> sendData(String channel, byte[] data) {
      Preconditions.checkState(this.getVersion() >= 393, "LoginPayloads are only supported in 1.13 and above");
      Preconditions.checkState(this.ch.getEncodeProtocol() == net.md_5.bungee.protocol.Protocol.LOGIN, "LoginPayloads are only supported in the login phase");
      CompletableFuture<byte[]> future = new CompletableFuture<>();
      int id;
      synchronized (this.requestedLoginPayloads) {
         id = this.loginPayloadId++;
         this.requestedLoginPayloads.put(id, future);
      }

      this.unsafe.sendPacket(new LoginPayloadRequest(id, channel, data));
      return future;
   }

   private <T> Callback<T> eventLoopCallback(Callback<T> callback) {
      return (result, error) -> this.ch.scheduleIfNecessary(() -> {
         if (!this.ch.isClosing()) {
            callback.done(result, error);
         }
      });
   }

   public void sendLoginSuccess(UUID sessionId) {
      this.unsafe
         .sendPacket(new LoginSuccess(this.getRewriteId(), this.getName(), this.loginProfile == null ? null : this.loginProfile.getProperties(), sessionId));
   }

   public void finishLoginWithLoginEvent(boolean isLoginSuccessSent) {
      Callback<LoginEvent> complete = (result, error) -> {
         if (result.isCancelled()) {
            BaseComponent reason = result.getReason();
            this.disconnect(reason != null ? reason : TextComponent.fromLegacy(this.bungee.getTranslation("kick_message")));
         } else if (!this.ch.isClosing()) {
            if (!isLoginSuccessSent) {
               this.sendLoginSuccessIfRequired();
            }

            this.ch.setProtocol(net.md_5.bungee.protocol.Protocol.GAME);
            this.finish2();
         }
      };
      this.bungee.getPluginManager().callEvent(new LoginEvent(this, this.eventLoopCallback(complete), this.getLoginProfile()));
   }

   @Generated
   public InitialHandler(BungeeCord bungee, ListenerInfo listener) {
      this.bungee = bungee;
      this.listener = listener;
   }

   @Generated
   public ChannelWrapper getCh() {
      return this.ch;
   }

   @Generated
   @Override
   public ListenerInfo getListener() {
      return this.listener;
   }

   @Generated
   public Handshake getHandshake() {
      return this.handshake;
   }

   @Generated
   public LoginRequest getLoginRequest() {
      return this.loginRequest;
   }

   @Generated
   public PluginMessage getBrandMessage() {
      return this.brandMessage;
   }

   @Generated
   public String getClientBrand() {
      return this.clientBrand;
   }

   @Generated
   public Set<String> getRegisteredChannels() {
      return this.registeredChannels;
   }

   @Generated
   @Override
   public boolean isOnlineMode() {
      return this.onlineMode;
   }

   @Generated
   @Override
   public InetSocketAddress getVirtualHost() {
      return this.virtualHost;
   }

   @Generated
   @Override
   public UUID getUniqueId() {
      return this.uniqueId;
   }

   @Generated
   public UUID getOfflineId() {
      return this.offlineId;
   }

   @Generated
   public UUID getRewriteId() {
      return this.rewriteId;
   }

   @Generated
   public LoginResult getLoginProfile() {
      return this.loginProfile;
   }

   @Generated
   @Override
   public boolean isLegacy() {
      return this.legacy;
   }

   @Generated
   public String getExtraDataInHandshake() {
      return this.extraDataInHandshake;
   }

   @Generated
   @Override
   public boolean isTransferred() {
      return this.transferred;
   }

   public static class CookieFuture {
      private String cookie;
      private CompletableFuture<byte[]> future;

      @Generated
      public String getCookie() {
         return this.cookie;
      }

      @Generated
      public CompletableFuture<byte[]> getFuture() {
         return this.future;
      }

      @Generated
      public void setCookie(String cookie) {
         this.cookie = cookie;
      }

      @Generated
      public void setFuture(CompletableFuture<byte[]> future) {
         this.future = future;
      }

      @Generated
      @Override
      public String toString() {
         return "InitialHandler.CookieFuture(cookie=" + this.getCookie() + ", future=" + this.getFuture() + ")";
      }

      @Generated
      @Override
      public boolean equals(Object o) {
         if (o == this) {
            return true;
         } else if (!(o instanceof InitialHandler.CookieFuture other)) {
            return false;
         } else if (!other.canEqual(this)) {
            return false;
         } else {
            Object this$cookie = this.getCookie();
            Object other$cookie = other.getCookie();
            if (this$cookie == null ? other$cookie == null : this$cookie.equals(other$cookie)) {
               Object this$future = this.getFuture();
               Object other$future = other.getFuture();
               return this$future == null ? other$future == null : this$future.equals(other$future);
            } else {
               return false;
            }
         }
      }

      @Generated
      protected boolean canEqual(Object other) {
         return other instanceof InitialHandler.CookieFuture;
      }

      @Generated
      @Override
      public int hashCode() {
         int PRIME = 59;
         int result = 1;
         Object $cookie = this.getCookie();
         result = result * 59 + ($cookie == null ? 43 : $cookie.hashCode());
         Object $future = this.getFuture();
         return result * 59 + ($future == null ? 43 : $future.hashCode());
      }

      @Generated
      public CookieFuture(String cookie, CompletableFuture<byte[]> future) {
         this.cookie = cookie;
         this.future = future;
      }
   }

   private static enum State {
      HANDSHAKE,
      STATUS,
      PING,
      USERNAME,
      ENCRYPT,
      FINISHING;
   }
}
