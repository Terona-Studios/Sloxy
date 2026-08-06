package dev._2lstudios.flamecord.configuration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.md_5.bungee.api.config.ConfigurationAdapter;
import net.md_5.bungee.conf.YamlConfig;

public final class SloxyPaths {
   public static final File ROOT = new File("./Sloxy");

   /**
    * The primary proxy configuration - the merged BungeeCord core config
    * (servers, listeners, groups, permissions, timeouts, compression, etc.)
    * plus Sloxy's own general settings (logger/balancer/maintenance/etc,
    * merged in separately by FlameCordConfiguration). This is not a
    * secondary or Sloxy-only file: it's the one and only config.yml the
    * proxy reads and writes, just relocated. See
    * {@link #newPrimaryConfigAdapter()}.
    */
   public static final File CONFIG = new File(ROOT, "config.yml");
   public static final File SECURITY = new File(ROOT, "security.yml");
   public static final File MOTD = new File(ROOT, "motd.yml");
   public static final File MESSAGES = new File(ROOT, "messages.yml");
   public static final File ICONS = new File(ROOT, "icons");
   public static final File INTERNAL = new File(ROOT, "internal");
   public static final File DATA = new File(ROOT, "data");
   public static final File INTERNAL_WATERFALL = new File(INTERNAL, "waterfall.yml");
   public static final File INTERNAL_MODULES = new File(INTERNAL, "modules.yml");
   public static final File DATA_LIMBO_IPS = new File(DATA, "limbo-ips.txt");
   public static final File DATA_LIMBO_NAMES = new File(DATA, "limbo-names.txt");
   public static final File DATA_LOCKDOWN_IPS = new File(DATA, "lockdown-ips.txt");
   public static final File DATA_LOCKDOWN_NAMES = new File(DATA, "lockdown-names.txt");
   public static final File DATA_RECONNECT_IPS = new File(DATA, "reconnect-ips.txt");
   public static final File DATA_RECONNECT_NAMES = new File(DATA, "reconnect-names.txt");
   public static final File USER_WHITELIST_DIR = new File(ROOT, "whitelist");
   public static final File DATA_GEOLITE_COUNTRY = new File(DATA, "GeoLite2-Country.mmdb");

   /**
    * Not consulted by any Java code — Log4j parses log4j2.xml before any of
    * our classes run, so that path can't reference this constant at runtime.
    * It exists so the log directory has one documented source of truth; the
    * matching literal ("Sloxy/logs/...") is hardcoded in
    * src/main/resources/log4j2.xml and must be kept in sync with this by
    * hand if either ever changes.
    */
   public static final File LOGS = new File(ROOT, "logs");

   // Legacy root-level locations. Read-only: migration seeds new files from
   // these but never writes to or deletes them, so they remain an implicit
   // backup for as long as the admin wants to keep them around.
   public static final File LEGACY_CONFIG = new File("./flamecord.yml");
   public static final File LEGACY_ROOT_CONFIG = new File("./config.yml");
   public static final File LEGACY_MODULES = new File("./modules.yml");
   public static final File LEGACY_MESSAGES = new File("./messages.yml");
   public static final File LEGACY_WATERFALL = new File("./waterfall.yml");
   public static final File LEGACY_DATA_DIR = new File("./flamecord");
   public static final File LEGACY_WHITELIST_DIR = new File("./whitelist");
   public static final File LEGACY_GEOLITE_COUNTRY = new File("./GeoLite2-Country.mmdb");

   /**
    * Copies a legacy file forward to its new location the first time the new
    * location is used, if it doesn't already exist there. Never touches or
    * deletes the legacy file, so it remains available as a backup.
    */
   public static void copyLegacyFileIfNeeded(File newFile, File legacyFile) {
      if (!newFile.exists() && legacyFile.exists() && legacyFile.isFile()) {
         try {
            File parent = newFile.getParentFile();
            if (parent != null && !parent.exists()) {
               parent.mkdirs();
            }

            Path source = legacyFile.toPath();
            Path target = newFile.toPath();
            Files.copy(source, target, StandardCopyOption.COPY_ATTRIBUTES);
         } catch (IOException e) {
         }
      }
   }

   /**
    * Same idea as {@link #copyLegacyFileIfNeeded(File, File)}, but for an
    * entire directory tree (used for the persistent user-whitelist folder,
    * which nests its actual data one level deeper).
    */
   public static void copyLegacyDirIfNeeded(File newDir, File legacyDir) {
      if (!newDir.exists() && legacyDir.exists() && legacyDir.isDirectory()) {
         copyDirRecursive(legacyDir, newDir);
      }
   }

   /**
    * Builds the {@link ConfigurationAdapter} BungeeCord core uses to read
    * and write the primary proxy configuration - {@link #CONFIG}
    * (Sloxy/config.yml) instead of the stock ./config.yml. Migrates a
    * legacy root config.yml forward first if one exists and Sloxy/config.yml
    * doesn't yet, so a fresh install never touches or creates a root
    * config.yml at all. Called once, from BungeeCord's own
    * {@code configurationAdapter} field initializer - see BungeeCord.java.
    */
   public static ConfigurationAdapter newPrimaryConfigAdapter() {
      ROOT.mkdirs();
      copyLegacyFileIfNeeded(CONFIG, LEGACY_ROOT_CONFIG);
      return new YamlConfig(CONFIG);
   }

   private static void copyDirRecursive(File source, File target) {
      File[] children = source.listFiles();
      if (children != null) {
         target.mkdirs();

         for (File child : children) {
            File destination = new File(target, child.getName());
            if (child.isDirectory()) {
               copyDirRecursive(child, destination);
            } else {
               try {
                  Files.copy(child.toPath(), destination.toPath(), StandardCopyOption.COPY_ATTRIBUTES);
               } catch (IOException e) {
               }
            }
         }
      }
   }

   private SloxyPaths() {
   }
}
