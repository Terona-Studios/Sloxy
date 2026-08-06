package dev._2lstudios.flamecord.antibot;

import java.util.logging.Level;
import java.util.logging.Logger;
import net.md_5.bungee.api.ChatColor;

public class LoggerWrapper {
   private Logger logger;
   private long lastLog = System.currentTimeMillis();
   private int logCount = 0;
   private static final int MAX_LOGS_BEFORE_THROTTLE = 2;
   private static final long THROTTLE_PERIOD_MS = 100L;

   public LoggerWrapper(Logger logger) {
      this.logger = logger;
   }

   public Logger getLogger() {
      return this.logger;
   }

   public void log(Level level, String msg, Object... params) {
      long currentTime = System.currentTimeMillis();
      long timeSinceLastLog = currentTime - this.lastLog;
      if (timeSinceLastLog > 100L) {
         this.logCount = 0;
      }

      if (this.logCount < 2 || timeSinceLastLog > 100L) {
         this.lastLog = currentTime;
         this.logCount++;
         msg = ChatColor.DARK_PURPLE + "[" + ChatColor.AQUA + "Sloxy" + ChatColor.DARK_PURPLE + "] " + ChatColor.WHITE + msg;
         this.logger.log(level, msg, params);
      }
   }

   public void info(String msg) {
      this.log(Level.INFO, msg);
   }

   public void warning(String msg) {
      this.log(Level.WARNING, msg);
   }
}
