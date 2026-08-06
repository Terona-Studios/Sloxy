package dev._2lstudios.flamecord.managers;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;
import net.md_5.bungee.api.ChatColor;

public class UserWhitelistManager {
   private static final String LOG_PREFIX = ChatColor.DARK_PURPLE + "[" + ChatColor.AQUA + "Sloxy" + ChatColor.DARK_PURPLE + "] " + ChatColor.RESET;
   private final Set<String> whitelisted = new HashSet<>();
   private final File folder;
   private final Logger logger;

   public UserWhitelistManager(File dataFolder, Logger logger) {
      this.folder = new File(dataFolder, "whitelists");
      this.logger = logger;
      if (!this.folder.exists()) {
         this.folder.mkdirs();
      }

      this.load();
   }

   public void load() {
      this.whitelisted.clear();
      File[] files = this.folder.listFiles();
      if (files != null) {
         for (File file : files) {
            if (file.isFile() && file.getName().endsWith(".yml")) {
               String entry = file.getName().substring(0, file.getName().length() - 4);
               this.whitelisted.add(entry.toLowerCase());
            }
         }
      }

      this.logger.info(LOG_PREFIX + "Loaded " + this.whitelisted.size() + " entries into User Whitelist.");
   }

   public void add(String target) {
      String entry = target.toLowerCase();
      if (this.whitelisted.add(entry)) {
         File file = new File(this.folder, entry + ".yml");

         try {
            if (!file.exists()) {
               file.createNewFile();
            }
         } catch (IOException var5) {
            this.logger.warning(LOG_PREFIX + "Could not create whitelist file for: " + entry);
         }
      }
   }

   public void remove(String target) {
      String entry = target.toLowerCase();
      if (this.whitelisted.remove(entry)) {
         File file = new File(this.folder, entry + ".yml");
         if (file.exists()) {
            file.delete();
         }
      }
   }

   public boolean isWhitelisted(String target) {
      if (target == null) {
         return false;
      } else {
         return target.isEmpty() ? false : this.whitelisted.contains(target.toLowerCase());
      }
   }
}
