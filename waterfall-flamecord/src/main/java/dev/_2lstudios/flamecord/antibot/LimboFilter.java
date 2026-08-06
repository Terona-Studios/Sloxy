package dev._2lstudios.flamecord.antibot;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.LimboThread;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.cached.CachedCaptcha;
import dev._2lstudios.flamecord.antibot.handlers.LimboHandler;
import dev._2lstudios.flamecord.captcha.CaptchaGeneration;
import dev._2lstudios.flamecord.utils.PacketUtils;
import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.Generated;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.compress.PacketDecompressor;
import net.md_5.bungee.connection.InitialHandler;
import net.md_5.bungee.netty.HandlerBoss;
import net.md_5.bungee.protocol.Protocol;

public class LimboFilter {
   public static final int MAX_PLUGIN_MESSAGES_BYTES = 160000;
   public static int TOTAL_TICKS = 100;
   public static long TOTAL_TIME = TOTAL_TICKS * 50 - 100;
   private static final Map<String, LimboHandler> connectedUsersSet = new ConcurrentHashMap<>();
   private static ExecutorService executor;

   public static void connectToBotFilter(UserConnection userConnection) {
      LimboHandler connector = new LimboHandler(userConnection);
      if (!addConnection(connector)) {
         userConnection.disconnect(BungeeCord.getInstance().getTranslation("already_connected_proxy"));
      } else {
         PacketDecompressor packetDecompressor = userConnection.getCh().getHandle().pipeline().get(PacketDecompressor.class);
         if (packetDecompressor != null) {
         }

         userConnection.getCh().getHandle().pipeline().get(HandlerBoss.class).setHandler(connector);
         userConnection.getPendingConnection().sendLoginSuccess(userConnection.getSessionId());
         userConnection.getCh().setEncodeProtocol(Protocol.GAME);
         userConnection.getCh().setDecodeProtocol(userConnection.getPendingConnection().getVersion() >= 764 ? Protocol.LOGIN : Protocol.BOTFILTER);
         if (userConnection.getPendingConnection().getVersion() < 764) {
            connector.spawn();
         }
      }
   }

   public static boolean isOnChecking(String name) {
      return connectedUsersSet.containsKey(name.toLowerCase());
   }

   public static boolean addConnection(LimboHandler limboHandler) {
      return connectedUsersSet.putIfAbsent(limboHandler.getName(), limboHandler) == null;
   }

   public static void removeConnection(String name, LimboHandler limboHandler) {
      name = name == null ? (limboHandler == null ? null : limboHandler.getName()) : name;
      if (name != null) {
         connectedUsersSet.remove(name);
      } else {
         throw new RuntimeException("Name and connector is null");
      }
   }

   public static void enable() {
      PacketUtils.init();
      CheckManager checkManager = FlameCord.getInstance().getCheckManager();
      executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2, new ThreadFactoryBuilder().setNameFormat("Sloxy-%d").build());
      if (!CachedCaptcha.isGenerated() && FlameCord.getInstance().getFlameCordConfiguration().isAntibotLimboEnabled()) {
         executor.execute(() -> CaptchaGeneration.generateImages());
      }

      LimboThread.start();
   }

   public static void disable() {
      LimboThread.stop();

      for (LimboHandler connector : connectedUsersSet.values()) {
         if (connector.getUserConnection() != null) {
            connector.getUserConnection().disconnect("§c[Sloxy] §aFilter reloading");
         }

         connector.setState(LimboFilter.CheckState.FAILED);
      }

      connectedUsersSet.clear();
      if (executor != null) {
         executor.shutdownNow();
      }
   }

   public static void checkAsyncIfNeeded(InitialHandler handler) {
      CheckManager checkManager = FlameCord.getInstance().getCheckManager();
      if (checkManager.getCountryCheck().isEnabled()) {
         executor.execute(() -> {
            SocketAddress remoteAddress = handler.getCh().getRemoteAddress();
            AddressData addressData = FlameCord.getInstance().getAddressDataManager().getAddressData(remoteAddress);
            if (!checkManager.getCountryCheck().check(remoteAddress)) {
               handler.getCh().getHandle().eventLoop().execute(() -> handler.delayedHandleOfLoginRequset());
            } else {
               String subject = handler.getName();
               if (subject == null || subject.isEmpty()) {
                  subject = remoteAddress.toString();
               }

               FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(subject);
               handler.disconnect(ProxyServer.getInstance().getTranslation("antibot_country", addressData.getCountry()));
            }
         });
      } else {
         handler.delayedHandleOfLoginRequset();
      }
   }

   @Generated
   public static Map<String, LimboHandler> getConnectedUsersSet() {
      return connectedUsersSet;
   }

   public static enum CheckState {
      ONLY_POSITION,
      ONLY_CAPTCHA,
      CAPTCHA_POSITION,
      CAPTCHA_ON_POSITION_FAILED,
      SUCCESSFULLY,
      FAILED;
   }
}
