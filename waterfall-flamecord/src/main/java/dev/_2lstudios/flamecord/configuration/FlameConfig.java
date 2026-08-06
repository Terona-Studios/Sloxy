package dev._2lstudios.flamecord.configuration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

public class FlameConfig {
   Configuration load(File file) {
      ConfigurationProvider configurationProvider = ConfigurationProvider.getProvider(YamlConfiguration.class);
      if (file.exists() && file.isFile()) {
         try {
            return configurationProvider.load(file);
         } catch (IOException var4) {
         }
      }

      return new Configuration();
   }

   void save(Configuration config, File file) {
      ConfigurationProvider configurationProvider = ConfigurationProvider.getProvider(YamlConfiguration.class);

      try {
         configurationProvider.save(config, file);
      } catch (IOException var5) {
      }
   }

   double setIfUnexistant(String arg1, double arg2, Configuration configuration) {
      return (Double)this.setIfUnexistant(arg1, Double.valueOf(arg2), configuration);
   }

   int setIfUnexistant(String arg1, int arg2, Configuration configuration) {
      return (Integer)this.setIfUnexistant(arg1, Integer.valueOf(arg2), configuration);
   }

   String setIfUnexistant(String arg1, String arg2, Configuration configuration) {
      return (String)this.setIfUnexistant(arg1, (Object)arg2, configuration);
   }

   boolean setIfUnexistant(String arg1, boolean arg2, Configuration configuration) {
      return (Boolean)this.setIfUnexistant(arg1, Boolean.valueOf(arg2), configuration);
   }

   Object setIfUnexistant(String arg1, Object arg2, Configuration configuration) {
      if (!configuration.contains(arg1)) {
         configuration.set(arg1, arg2);
         return arg2;
      } else {
         return configuration.get(arg1);
      }
   }

   Collection<String> setIfUnexistant(String arg1, Collection<String> arg2, Configuration configuration) {
      if (!configuration.contains(arg1)) {
         configuration.set(arg1, new ArrayList<>(arg2));
         return arg2;
      } else {
         return new HashSet<>(configuration.getStringList(arg1));
      }
   }

   List<String> setIfUnexistant(String arg1, List<String> arg2, Configuration configuration) {
      if (!configuration.contains(arg1)) {
         configuration.set(arg1, new ArrayList<>(arg2));
         return arg2;
      } else {
         return configuration.getStringList(arg1);
      }
   }

   double migrateIfUnexistant(String newKey, double javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey) {
      return (Double)this.migrateIfUnexistant(newKey, (Object)Double.valueOf(javaDefault), newConfig, oldConfig, oldKey);
   }

   int migrateIfUnexistant(String newKey, int javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey) {
      return (Integer)this.migrateIfUnexistant(newKey, (Object)Integer.valueOf(javaDefault), newConfig, oldConfig, oldKey);
   }

   String migrateIfUnexistant(String newKey, String javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey) {
      return (String)this.migrateIfUnexistant(newKey, (Object)javaDefault, newConfig, oldConfig, oldKey);
   }

   boolean migrateIfUnexistant(String newKey, boolean javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey) {
      return (Boolean)this.migrateIfUnexistant(newKey, (Object)Boolean.valueOf(javaDefault), newConfig, oldConfig, oldKey);
   }

   Object migrateIfUnexistant(String newKey, Object javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey) {
      if (newConfig.contains(newKey)) {
         return newConfig.get(newKey);
      } else {
         Object seed = oldConfig != null && oldConfig.contains(oldKey) ? oldConfig.get(oldKey) : javaDefault;
         newConfig.set(newKey, seed);
         return seed;
      }
   }

   Collection<String> migrateIfUnexistant(
      String newKey, Collection<String> javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey
   ) {
      if (!newConfig.contains(newKey)) {
         Collection<String> seed = oldConfig != null && oldConfig.contains(oldKey) ? new HashSet<>(oldConfig.getStringList(oldKey)) : javaDefault;
         newConfig.set(newKey, new ArrayList<>(seed));
         return seed;
      } else {
         return new HashSet<>(newConfig.getStringList(newKey));
      }
   }

   List<String> migrateIfUnexistant(String newKey, List<String> javaDefault, Configuration newConfig, Configuration oldConfig, String oldKey) {
      if (!newConfig.contains(newKey)) {
         List<String> seed = oldConfig != null && oldConfig.contains(oldKey) ? oldConfig.getStringList(oldKey) : javaDefault;
         newConfig.set(newKey, new ArrayList<>(seed));
         return seed;
      } else {
         return newConfig.getStringList(newKey);
      }
   }
}
