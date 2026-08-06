package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.antibot.utils.Whitelist;
import dev._2lstudios.flamecord.configuration.SloxyPaths;
import java.io.File;
import java.net.SocketAddress;
import java.util.logging.Level;
import net.md_5.bungee.api.ChatColor;

public class LockdownCheck {
   private static final File LEGACY_IP_WHITELIST_FILE = new File(SloxyPaths.LEGACY_DATA_DIR, "lockdown-ips.txt");
   private static final File LEGACY_NAME_WHITELIST_FILE = new File(SloxyPaths.LEGACY_DATA_DIR, "lockdown-names.txt");
   private AddressDataManager addressDataManager;
   private Whitelist ipWhitelist = new Whitelist(SloxyPaths.DATA_LOCKDOWN_IPS.getPath());
   private Whitelist nameWhitelist = new Whitelist(SloxyPaths.DATA_LOCKDOWN_NAMES.getPath());
   private int counter = 0;
   private boolean isBlocking = false;
   private long lastPeriodLimitExceeded = System.currentTimeMillis();
   private long lastPeriod = System.currentTimeMillis();

   public LockdownCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
      FlameCord.getInstance().getLoggerWrapper().info("Loading lockdown whitelist from file.");
      SloxyPaths.copyLegacyFileIfNeeded(SloxyPaths.DATA_LOCKDOWN_IPS, LEGACY_IP_WHITELIST_FILE);
      SloxyPaths.copyLegacyFileIfNeeded(SloxyPaths.DATA_LOCKDOWN_NAMES, LEGACY_NAME_WHITELIST_FILE);
      this.ipWhitelist.load();
      this.nameWhitelist.load();
   }

   public boolean isEnabled() {
      return FlameCord.getInstance().getFlameCordConfiguration().isAntibotLockdownEnabled();
   }

   public boolean isLog() {
      return FlameCord.getInstance().getFlameCordConfiguration().isAntibotLockdownLog();
   }

   public int getPeriod() {
      return FlameCord.getInstance().getFlameCordConfiguration().getAntibotLockdownPeriod();
   }

   public int getPeriodLimit() {
      return FlameCord.getInstance().getFlameCordConfiguration().getAntibotLockdownPeriodLimit();
   }

   public int getDuration() {
      return FlameCord.getInstance().getFlameCordConfiguration().getAntibotLockdownDuration();
   }

   public int getCounter() {
      return this.counter;
   }

   public boolean check(String ip, String nickname) {
      if (!this.isEnabled()) {
         return false;
      } else if (this.isWhitelisted(ip, nickname)) {
         return false;
      } else {
         this.incrementCounter();
         boolean flagged = this.isBlocking();
         if (flagged) {
            if (this.isLog()) {
               FlameCord.getInstance().getLoggerWrapper().log(Level.INFO, "[{0}, {1}] was blocked because the server is under lockdown.", ip, nickname);
            }
         } else {
            this.ipWhitelist.add(ip);
            this.nameWhitelist.add(nickname);
         }

         return flagged;
      }
   }

   public boolean check(SocketAddress address, String nickname) {
      if (!this.isEnabled()) {
         return false;
      } else {
         AddressData addressData = this.addressDataManager.getAddressData(address);
         if (addressData.isWhitelisted()) {
            return false;
         } else {
            String ip = addressData.getHostString();
            return this.check(ip, nickname);
         }
      }
   }

   public void incrementCounter() {
      if (this.isEnabled()) {
         this.checkPeriod();
         this.counter++;
         this.checkPeriodLimit();
      }
   }

   private boolean hasPeriodPassed() {
      return System.currentTimeMillis() - this.lastPeriod > this.getPeriod();
   }

   private void resetCounter() {
      this.counter = 0;
      this.lastPeriod = System.currentTimeMillis();
   }

   private void checkPeriod() {
      if (this.hasPeriodPassed()) {
         this.resetCounter();
      }
   }

   private void checkPeriodLimit() {
      if (this.isLimitExceeded()) {
         this.isBlocking = true;
         this.lastPeriodLimitExceeded = System.currentTimeMillis();
      }
   }

   private boolean isLimitExceeded() {
      return this.counter >= this.getPeriodLimit();
   }

   private boolean checkBlocking() {
      if (System.currentTimeMillis() - this.lastPeriodLimitExceeded < this.getDuration()) {
         return true;
      } else {
         this.isBlocking = false;
         return false;
      }
   }

   private boolean isBlocking() {
      return this.isBlocking && this.checkBlocking();
   }

   private boolean isWhitelisted(String ip, String nickname) {
      return this.ipWhitelist.contains(ip) && this.nameWhitelist.contains(nickname);
   }

   public void clearWhitelist() {
      if (this.isEnabled()) {
         this.ipWhitelist.clear();
         this.nameWhitelist.clear();
         this.ipWhitelist.save();
         this.nameWhitelist.save();
      }
   }

   public void unlock() {
      if (this.isEnabled() && this.isBlocking()) {
         this.isBlocking = false;
         this.lastPeriodLimitExceeded = 0L;
      }
   }

   public void lock() {
      if (this.isEnabled() && !this.isBlocking()) {
         this.isBlocking = true;
         this.lastPeriodLimitExceeded = System.currentTimeMillis();
      }
   }

   public String getTimeAsString() {
      if (this.isEnabled() && this.isBlocking()) {
         long remainingTime = this.getDuration() - (System.currentTimeMillis() - this.lastPeriodLimitExceeded);
         return this.formatDuration(remainingTime);
      } else {
         return "Inactive";
      }
   }

   public String getStatus() {
      if (!this.isEnabled()) {
         return "Inactive";
      } else {
         return this.isBlocking() ? ChatColor.RED + "Locked" : ChatColor.GREEN + "Unlocked";
      }
   }

   private String formatDuration(long duration) {
      long seconds = duration / 1000L;
      long minutes = seconds / 60L;
      long hours = minutes / 60L;
      return String.format("%02d:%02d:%02d", hours, minutes % 60L, seconds % 60L);
   }

   public void saveWhitelist() {
      this.ipWhitelist.save();
      this.nameWhitelist.save();
   }
}
