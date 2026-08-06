package dev._2lstudios.flamecord;

import dev._2lstudios.flamecord.antibot.LimboFilter;
import dev._2lstudios.flamecord.antibot.cached.CachedPacketType;
import dev._2lstudios.flamecord.antibot.handlers.LimboHandler;
import dev._2lstudios.flamecord.utils.PacketUtils;
import java.util.HashSet;
import java.util.Set;
import java.util.Map.Entry;
import java.util.logging.Level;
import net.md_5.bungee.BungeeCord;

public class LimboThread {
   private static Thread thread;
   private static final Set<Entry<String, LimboHandler>> TO_REMOVE_SET = new HashSet<>();
   private static final BungeeCord bungee = BungeeCord.getInstance();
   private static final long SLEEP_TIME = 1000L;
   private static final long MESSAGE_INTERVAL = 3000L;

   public static void start() {
      thread = new Thread(() -> {
         while (sleep(1000L)) {
            processConnections();
         }
      }, "LimboHandler thread");
      thread.start();
   }

   public static void stop() {
      if (thread != null) {
         thread.interrupt();
      }
   }

   private static void processConnections() {
      try {
         long currTime = System.currentTimeMillis();

         for (Entry<String, LimboHandler> entry : LimboFilter.getConnectedUsersSet().entrySet()) {
            LimboHandler limboHandler = entry.getValue();
            String userKey = entry.getKey();
            if (limboHandler.isConnected() && !shouldRemoveHandler(limboHandler, currTime)) {
               if (!limboHandler.isCheckStarted()) {
                  return;
               }

               sendMessage(currTime, limboHandler);
               limboHandler.sendPing();
            } else {
               TO_REMOVE_SET.add(entry);
            }
         }
      } catch (Exception var9) {
         bungee.getLogger().log(Level.WARNING, "[LimboHandler] Unexpected error. Please report to the developer!", (Throwable)var9);
      } finally {
         cleanUpConnections();
      }
   }

   private static void sendMessage(long currTime, LimboHandler limboHandler) {
      if (currTime - limboHandler.getLastMessageSent() >= 3000L) {
         LimboFilter.CheckState state = limboHandler.getState();
         limboHandler.sendMessage(
            state != LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED && state != LimboFilter.CheckState.ONLY_POSITION
               ? CachedPacketType.CHECKING_CAPTCHA_MSG
               : CachedPacketType.CHECKING_MSG
         );
         limboHandler.setLastMessageSent(currTime);
      }
   }

   private static boolean shouldRemoveHandler(LimboHandler limboHandler, long currTime) {
      LimboFilter.CheckState state = limboHandler.getState();
      if (state != LimboFilter.CheckState.SUCCESSFULLY && state != LimboFilter.CheckState.FAILED) {
         if (currTime - limboHandler.getJoinTime() >= FlameCord.getInstance().getFlameCordConfiguration().getAntibotLimboTimeout() * 1000) {
            limboHandler.failed(
               PacketUtils.KickType.TIMED_OUT, state == LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED ? "Too long fall check" : "Captcha not entered"
            );
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private static void cleanUpConnections() {
      if (!TO_REMOVE_SET.isEmpty()) {
         TO_REMOVE_SET.forEach(entry -> LimboFilter.removeConnection(entry.getKey(), entry.getValue()));
         TO_REMOVE_SET.clear();
      }
   }

   private static boolean sleep(long time) {
      try {
         Thread.sleep(time);
         return true;
      } catch (InterruptedException var3) {
         return false;
      }
   }
}
