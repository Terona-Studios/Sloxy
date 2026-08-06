package dev._2lstudios.flamecord.configuration;

import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;

public class ModulesConfiguration extends FlameConfig {
   public boolean reconnectEnabled = false;
   public boolean alertEnabled = true;
   public boolean findEnabled = true;
   public boolean ipEnabled = true;
   public boolean listEnabled = true;
   public boolean permsEnabled = true;
   public boolean reloadEnabled = true;
   public boolean sendEnabled = true;
   public boolean serverEnabled = true;

   public ModulesConfiguration(ConfigurationProvider configurationProvider) {
      Configuration legacyConfiguration = this.load(SloxyPaths.LEGACY_MODULES);
      Configuration configuration = this.load(SloxyPaths.INTERNAL_MODULES);
      this.alertEnabled = this.migrateIfUnexistant("alert.enabled", this.alertEnabled, configuration, legacyConfiguration, "alert.enabled");
      this.findEnabled = this.migrateIfUnexistant("find.enabled", this.findEnabled, configuration, legacyConfiguration, "find.enabled");
      this.ipEnabled = this.migrateIfUnexistant("ip.enabled", this.ipEnabled, configuration, legacyConfiguration, "ip.enabled");
      this.listEnabled = this.migrateIfUnexistant("list.enabled", this.listEnabled, configuration, legacyConfiguration, "list.enabled");
      this.permsEnabled = this.migrateIfUnexistant("perms.enabled", this.permsEnabled, configuration, legacyConfiguration, "perms.enabled");
      this.reloadEnabled = this.migrateIfUnexistant("reload.enabled", this.reloadEnabled, configuration, legacyConfiguration, "reload.enabled");
      this.sendEnabled = this.migrateIfUnexistant("send.enabled", this.sendEnabled, configuration, legacyConfiguration, "send.enabled");
      this.serverEnabled = this.migrateIfUnexistant("server.enabled", this.serverEnabled, configuration, legacyConfiguration, "server.enabled");
      this.reconnectEnabled = this.migrateIfUnexistant("reconnect.enabled", this.reconnectEnabled, configuration, legacyConfiguration, "reconnect.enabled");
      SloxyPaths.INTERNAL.mkdirs();
      this.save(configuration, SloxyPaths.INTERNAL_MODULES);
   }
}
