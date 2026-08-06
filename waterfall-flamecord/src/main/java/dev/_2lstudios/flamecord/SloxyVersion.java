package dev._2lstudios.flamecord;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class SloxyVersion {
   private static final String UNKNOWN = "unknown";
   private static final String version = load();

   private static String load() {
      try (InputStream in = SloxyVersion.class.getResourceAsStream("/sloxy-version.properties")) {
         if (in == null) {
            return UNKNOWN;
         }

         Properties properties = new Properties();
         properties.load(in);
         return properties.getProperty("version", UNKNOWN);
      } catch (IOException e) {
         return UNKNOWN;
      }
   }

   public static String getVersion() {
      return version;
   }

   private SloxyVersion() {
   }
}
