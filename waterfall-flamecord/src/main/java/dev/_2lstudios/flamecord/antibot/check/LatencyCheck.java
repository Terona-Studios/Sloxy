package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import java.net.SocketAddress;
import java.util.logging.Level;

public class LatencyCheck {
   private FlameCordConfiguration config = FlameCord.getInstance().getFlameCordConfiguration();
   private LoggerWrapper logger = FlameCord.getInstance().getLoggerWrapper();
   private AddressDataManager addressDataManager;

   public LatencyCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
   }

   public boolean check(SocketAddress remoteAddress) {
      AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
      if (addressData.isWhitelisted()) {
         return false;
      } else {
         if (this.config.isAntibotLatencyEnabled()) {
            int limit = FlameCord.getInstance().getFlameCordConfiguration().getAntibotLatencyLimit();
            addressData.stopLatency();
            if (addressData.getLatency() > limit) {
               if (this.config.isAntibotLatencyLog()) {
                  this.logger.log(Level.INFO, "[{0}] has a very high latency ({1}ms)", remoteAddress, addressData.getLatency());
               }

               if (this.config.isAntibotLatencyFirewall()) {
                  addressData.firewall("Too high latency");
               }

               return true;
            }
         }

         return false;
      }
   }
}
