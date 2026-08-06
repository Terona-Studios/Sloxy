package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.logging.Level;

public class AccountsCheck {
   private FlameCordConfiguration config = FlameCord.getInstance().getFlameCordConfiguration();
   private LoggerWrapper logger = FlameCord.getInstance().getLoggerWrapper();
   private AddressDataManager addressDataManager;

   public AccountsCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
   }

   public boolean check(SocketAddress remoteAddress, String nickname) {
      if (this.config.getAntibotAccountsWhitelist().contains(nickname)) {
         return false;
      } else {
         if (this.config.isAntibotAccountsEnabled()) {
            AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
            if (addressData.isWhitelisted()) {
               return false;
            }

            Collection<String> nicknames = addressData.getNicknames();
            if (nicknames.size() > this.config.getAntibotAccountsLimit()) {
               nicknames.remove(nickname);
               if (this.config.isAntibotAccountsLog()) {
                  this.logger.log(Level.INFO, "[{0}] has too many accounts", remoteAddress);
               }

               if (this.config.isAntibotAccountsFirewall()) {
                  addressData.firewall("Too many accounts");
               }

               return true;
            }
         }

         return false;
      }
   }
}
