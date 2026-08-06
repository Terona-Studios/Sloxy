package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PasswordCheck {
   private FlameCordConfiguration config;
   private AddressDataManager addressDataManager;
   private LoggerWrapper logger;
   private Map<String, Collection<String>> passwords = new ConcurrentHashMap<>();

   public int getPasswordCount(String password) {
      return this.passwords.containsKey(password) ? this.passwords.get(password).size() : 0;
   }

   public boolean hasUsedPassword(String password, String nickname) {
      return this.passwords.containsKey(password) ? this.passwords.get(password).contains(nickname) : false;
   }

   public void addPassword(String password, String nickname) {
      if (this.passwords.containsKey(password)) {
         this.passwords.get(password).add(nickname);
      } else {
         Collection<String> nicknames = new HashSet<>();
         nicknames.add(nickname);
         this.passwords.put(password, nicknames);
      }
   }

   public PasswordCheck(AddressDataManager addressDataManager) {
      this.config = FlameCord.getInstance().getFlameCordConfiguration();
      this.logger = FlameCord.getInstance().getLoggerWrapper();
      this.addressDataManager = addressDataManager;
   }

   public boolean check(SocketAddress remoteAddress, String passwordMessage) {
      if (this.config.isAntibotPasswordEnabled()) {
         if (!passwordMessage.contains(" ")) {
            return false;
         }

         for (String cmd : this.config.getAntibotPasswordLoginCommands()) {
            if (passwordMessage.startsWith(cmd)) {
               AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
               if (addressData.isWhitelisted()) {
                  return false;
               }

               String nickname = addressData.getLastNickname();
               String password = passwordMessage.split(" ")[1];
               boolean usedPassword = this.hasUsedPassword(nickname, password);
               if (!usedPassword && this.getPasswordCount(password) >= this.config.getAntibotPasswordLimit()) {
                  if (this.config.isAntibotPasswordLog()) {
                     this.logger.log(Level.INFO, "[{0}] has entered a repeated password", remoteAddress);
                  }

                  if (this.config.isAntibotPasswordFirewall()) {
                     addressData.firewall("Repeated password");
                  }

                  return true;
               }

               this.addPassword(nickname, password);
               return false;
            }
         }
      }

      return false;
   }
}
