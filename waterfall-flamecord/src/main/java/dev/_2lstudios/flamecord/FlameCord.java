package dev._2lstudios.flamecord;

import dev._2lstudios.flamecord.antibot.BlockedPlayersNotifier;
import dev._2lstudios.flamecord.antibot.CheckManager;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.StatsData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import dev._2lstudios.flamecord.configuration.MessagesConfiguration;
import dev._2lstudios.flamecord.configuration.ModulesConfiguration;
import dev._2lstudios.flamecord.configuration.SloxyPaths;
import dev._2lstudios.flamecord.managers.UserWhitelistManager;
import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.logging.Logger;
import lombok.Generated;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

public class FlameCord {
   private static FlameCord instance;
   private FlameCordConfiguration flameCordConfiguration;
   private ModulesConfiguration modulesConfiguration;
   private MessagesConfiguration messagesConfiguration;
   private AddressDataManager addressDataManager;
   private CheckManager checkManager;
   private StatsData statsData;
   private LoggerWrapper loggerWrapper;
   private UserWhitelistManager userWhitelistManager;
   private BlockedPlayersNotifier blockedPlayersNotifier;
   private boolean shutdown = false;
   private boolean linuxCommandAlert = false;
   private final BlockingQueue<String> commandQueue = new ArrayBlockingQueue<>(100);
   private boolean processing = false;

   public static void initialize(Logger logger, Collection<String> whitelistedAddresses) {
      if (instance == null) {
         instance = new FlameCord();
      }

      instance.reload(logger, whitelistedAddresses);
      instance.init();
   }

   public void reload(Logger logger, Collection<String> whitelistedAddresses) {
      ConfigurationProvider configurationProvider = ConfigurationProvider.getProvider(YamlConfiguration.class);
      this.flameCordConfiguration = new FlameCordConfiguration(configurationProvider, whitelistedAddresses);
      this.modulesConfiguration = new ModulesConfiguration(configurationProvider);
      this.messagesConfiguration = new MessagesConfiguration(logger, configurationProvider);
      if (this.checkManager != null) {
         this.checkManager.unload();
      }

      this.loggerWrapper = new LoggerWrapper(Logger.getLogger("BungeeCord"));
      this.addressDataManager = new AddressDataManager();
      this.checkManager = new CheckManager(this.addressDataManager, this.flameCordConfiguration);
      this.statsData = new StatsData();
      this.blockedPlayersNotifier = new BlockedPlayersNotifier();
      SloxyPaths.copyLegacyDirIfNeeded(SloxyPaths.USER_WHITELIST_DIR, SloxyPaths.LEGACY_WHITELIST_DIR);
      this.userWhitelistManager = new UserWhitelistManager(SloxyPaths.USER_WHITELIST_DIR, logger);
   }

   public void init() {
      if (this.flameCordConfiguration.isAntibotFirewallIpset()) {
         new Thread(() -> {
            this.enqueueLinuxCommand("apt install iptables -y");
            this.enqueueLinuxCommand("apt install ipset -y");
            this.enqueueLinuxCommand("ipset destroy flamecord");
            this.enqueueLinuxCommand("ipset create flamecord hash:ip timeout " + this.flameCordConfiguration.getAntibotFirewallExpire());
            this.enqueueLinuxCommand("iptables -t raw -I PREROUTING -m set --match-set flamecord src -j DROP");
            FlameCord flameCord = getInstance();

            while (!flameCord.isShuttingDown()) {
               flameCord.runQueuedLinuxCommands();
               this.checkManager.getReconnectCheck().tick();

               try {
                  Thread.sleep(1000L);
               } catch (InterruptedException var3) {
               }
            }

            this.enqueueLinuxCommand("iptables -t raw -D PREROUTING -m set --match-set flamecord src -j DROP");
            this.enqueueLinuxCommand("ipset destroy flamecord");
         }).start();
      }
   }

   public boolean isShuttingDown() {
      return this.shutdown;
   }

   public void shutdown() {
      this.shutdown = true;
   }

   public void enqueueLinuxCommand(String command) {
      this.commandQueue.offer(command);
   }

   public void runQueuedLinuxCommands() {
      if (!this.processing) {
         synchronized (this) {
            if (!this.processing && !this.commandQueue.isEmpty()) {
               this.processing = true;
               Collection<String> commands = new HashSet<>();
               this.commandQueue.drainTo(commands);
               this.processCommands(commands);
               this.processing = false;
            }
         }
      }
   }

   private void processCommands(Collection<String> commands) {
      for (String command : commands) {
         try {
            ProcessBuilder commandProcessBuilder = new ProcessBuilder("/bin/sh", "-c", command);
            Process process = commandProcessBuilder.start();
            process.waitFor();
            if (!this.linuxCommandAlert) {
               this.linuxCommandAlert = true;
               this.loggerWrapper.info("IPSet command execution is enabled.");
            }
         } catch (InterruptedException | IOException var6) {
            if (!this.linuxCommandAlert) {
               this.linuxCommandAlert = true;
               this.loggerWrapper.warning("IPSet feature requires Linux and root access to work.");
            }
         }
      }
   }

   @Generated
   public static FlameCord getInstance() {
      return instance;
   }

   @Generated
   public FlameCordConfiguration getFlameCordConfiguration() {
      return this.flameCordConfiguration;
   }

   @Generated
   public ModulesConfiguration getModulesConfiguration() {
      return this.modulesConfiguration;
   }

   @Generated
   public MessagesConfiguration getMessagesConfiguration() {
      return this.messagesConfiguration;
   }

   @Generated
   public AddressDataManager getAddressDataManager() {
      return this.addressDataManager;
   }

   @Generated
   public CheckManager getCheckManager() {
      return this.checkManager;
   }

   @Generated
   public StatsData getStatsData() {
      return this.statsData;
   }

   @Generated
   public LoggerWrapper getLoggerWrapper() {
      return this.loggerWrapper;
   }

   @Generated
   public UserWhitelistManager getUserWhitelistManager() {
      return this.userWhitelistManager;
   }

   @Generated
   public BlockedPlayersNotifier getBlockedPlayersNotifier() {
      return this.blockedPlayersNotifier;
   }
}
