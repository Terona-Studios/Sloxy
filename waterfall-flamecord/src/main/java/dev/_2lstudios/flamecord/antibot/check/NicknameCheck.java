package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import java.net.SocketAddress;
import java.util.logging.Level;

public class NicknameCheck {
   private FlameCordConfiguration config = FlameCord.getInstance().getFlameCordConfiguration();
   private LoggerWrapper logger = FlameCord.getInstance().getLoggerWrapper();
   private AddressDataManager addressDataManager;

   public NicknameCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
   }

   private boolean isBlacklisted(FlameCordConfiguration config, String nickname) {
      String lowerNickname = nickname.toLowerCase();

      for (String blacklisted : config.getAntibotNicknameBlacklist()) {
         if (lowerNickname.contains(blacklisted)) {
            return true;
         }
      }

      return false;
   }

   public boolean check(SocketAddress remoteAddress) {
      if (this.config.isAntibotNicknameEnabled()) {
         AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
         if (addressData.isWhitelisted()) {
            return false;
         }

         String nickname = addressData.getLastNickname();
         if (this.isBlacklisted(this.config, nickname)) {
            if (this.config.isAntibotNicknameLog()) {
               this.logger.log(Level.INFO, "[{0}] has a blacklisted nickname (" + nickname + ")", remoteAddress);
            }

            if (this.config.isAntibotNicknameFirewall()) {
               addressData.firewall("Blacklisted nickname [" + nickname + "]");
            }

            return true;
         }
      }

      return false;
   }
}
