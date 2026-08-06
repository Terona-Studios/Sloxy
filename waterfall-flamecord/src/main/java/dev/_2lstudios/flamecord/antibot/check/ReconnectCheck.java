package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.antibot.utils.Whitelist;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import dev._2lstudios.flamecord.configuration.SloxyPaths;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import java.io.File;
import java.net.SocketAddress;
import java.util.logging.Level;

public class ReconnectCheck {
   private static final AttributeKey<?> FLOODGATE_PLAYER_ATTRIBUTE = AttributeKey.valueOf("floodgate-player");
   private static final File LEGACY_IP_WHITELIST_FILE = new File(SloxyPaths.LEGACY_DATA_DIR, "reconnect-ips.txt");
   private static final File LEGACY_NAME_WHITELIST_FILE = new File(SloxyPaths.LEGACY_DATA_DIR, "reconnect-names.txt");
   private FlameCordConfiguration config;
   private LoggerWrapper logger;
   private AddressDataManager addressDataManager;
   private int currentConnections = 0;
   private int periodRemainingSeconds = 0;
   private Whitelist ipWhitelist = new Whitelist(SloxyPaths.DATA_RECONNECT_IPS.getPath());
   private Whitelist nameWhitelist = new Whitelist(SloxyPaths.DATA_RECONNECT_NAMES.getPath());

   public ReconnectCheck(AddressDataManager addressDataManager) {
      this.config = FlameCord.getInstance().getFlameCordConfiguration();
      this.logger = FlameCord.getInstance().getLoggerWrapper();
      this.addressDataManager = addressDataManager;
      this.logger.info("Loading whitelisted items from file.");
      SloxyPaths.copyLegacyFileIfNeeded(SloxyPaths.DATA_RECONNECT_IPS, LEGACY_IP_WHITELIST_FILE);
      SloxyPaths.copyLegacyFileIfNeeded(SloxyPaths.DATA_RECONNECT_NAMES, LEGACY_NAME_WHITELIST_FILE);
      this.ipWhitelist.save();
      this.nameWhitelist.save();
   }

   public void tick() {
      this.currentConnections = 0;
      this.periodRemainingSeconds--;
   }

   public boolean check(SocketAddress remoteAddress, Channel ch, String name) {
      if (!this.config.isAntibotReconnectEnabled()) {
         return false;
      } else if (this.config.isAntibotReconnectGeyserBypass() && ch.attr(FLOODGATE_PLAYER_ATTRIBUTE).get() != null) {
         return false;
      } else {
         int lastRemainingSeconds = this.periodRemainingSeconds;
         this.currentConnections++;
         if (this.currentConnections >= this.config.getAntibotReconnectConnectionsTrigger()) {
            this.periodRemainingSeconds = this.config.getAntibotReconnectSecondsActive();
         }

         if (lastRemainingSeconds <= 0) {
            return false;
         } else {
            AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
            if (addressData.isWhitelisted()) {
               return false;
            } else if (this.config.isAntibotReconnectWhitelist() && this.ipWhitelist.contains(addressData.getHostString()) && this.nameWhitelist.contains(name)
               )
             {
               return false;
            } else {
               long lastConnection = addressData.getTimeSincePenultimateConnection();
               boolean tooSlow = lastConnection > this.config.getAntibotReconnectMaxTime();
               boolean tooFast = lastConnection < this.config.getAntibotReconnectMinTime();
               if (!tooSlow && !tooFast) {
                  int remainingReconnect = this.config.getAntibotReconnectAttempts() - addressData.getTotalConnections();
                  int remainingPing = this.config.getAntibotReconnectPings() - addressData.getTotalPings();
                  if (remainingReconnect <= 0 && remainingPing <= 0) {
                     if (this.config.isAntibotReconnectWhitelist()) {
                        this.ipWhitelist.add(addressData.getHostString());
                        this.nameWhitelist.add(name);
                     }

                     return false;
                  } else {
                     if (this.config.isAntibotReconnectLog()) {
                        String msg = "[{0}] has to";
                        if (remainingReconnect > 0) {
                           msg = msg + " reconnect " + remainingReconnect + " times";
                        }

                        if (remainingPing > 0) {
                           msg = msg + " ping " + remainingPing + " times";
                        }

                        this.logger.log(Level.INFO, msg, remoteAddress);
                     }

                     return true;
                  }
               } else {
                  if (this.config.isAntibotReconnectLog()) {
                     String msgx = "[{0}] has to reconnect again";
                     if (tooSlow) {
                        msgx = msgx + " (Too slow)";
                     }

                     if (tooFast) {
                        msgx = msgx + " (Too fast)";
                     }

                     this.logger.log(Level.INFO, msgx, remoteAddress);
                  }

                  addressData.setTotalConnections(0);
                  return true;
               }
            }
         }
      }
   }

   public void saveWhitelist() {
      this.ipWhitelist.save();
      this.nameWhitelist.save();
   }
}
