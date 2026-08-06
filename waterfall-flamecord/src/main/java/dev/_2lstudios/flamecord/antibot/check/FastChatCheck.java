package dev._2lstudios.flamecord.antibot.check;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class FastChatCheck {
   private FlameCordConfiguration config;
   private LoggerWrapper logger;
   private final AddressDataManager addressDataManager;
   private final Map<String, Integer> chatUsageMap = new HashMap<>();
   private long lastClearTime = System.currentTimeMillis();
   private long lastLogTime = System.currentTimeMillis();

   public FastChatCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
      this.config = FlameCord.getInstance().getFlameCordConfiguration();
      this.logger = FlameCord.getInstance().getLoggerWrapper();
   }

   public boolean isChattingTooFast(SocketAddress remoteAddress) {
      if (!this.config.isAntibotFastChatEnabled()) {
         return false;
      } else {
         AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
         if (addressData.getTimeSinceLastConnection() <= this.config.getAntibotFastChatTime()) {
            if (this.config.isAntibotFastChatLog()) {
               this.logger.log(Level.INFO, "[{0}] is chatting too fast", remoteAddress);
            }

            if (this.config.isAntibotFastChatFirewall()) {
               addressData.firewall("Too fast chatting");
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public boolean isCommandRepetitive(SocketAddress remoteAddress, String chat, boolean isCommand) {
      if (!this.config.isAntibotFastChatEnabled() || !this.config.isAntibotFastChatRepetitionEnabled()) {
         return false;
      } else if (isCommand && !chat.contains(" ")) {
         return false;
      } else if (!isCommand && chat.length() <= this.config.getAntibotFastChatRepetitionLength()) {
         return false;
      } else {
         if (!isCommand && this.config.isAntibotFastChatRepetitionChat() || this.config.getAntibotFastChatRepetitionCommands().contains(chat.split(" ")[0])) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastClearTime > this.config.getAntibotFastChatRepetitionPeriod()) {
               this.lastClearTime = currentTime;
               this.chatUsageMap.clear();
            }

            int usageCount = this.chatUsageMap.getOrDefault(chat, 0) + 1;
            this.chatUsageMap.put(chat, usageCount);
            if (usageCount > this.config.getAntibotFastChatRepetitionThreshold()) {
               AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
               if (this.config.isAntibotFastChatLog() && currentTime - this.lastLogTime > this.config.getAntibotFastChatLogCooldown()) {
                  this.logger.log(Level.INFO, "[{0}] is repeating similar chats {1} (x{2})", remoteAddress, chat.split(" ")[0], String.valueOf(usageCount));
                  this.lastLogTime = currentTime;
               }

               if (this.config.isAntibotFastChatRepetitionFirewall()) {
                  addressData.firewall("Too fast chatting");
               }

               return true;
            }
         }

         return false;
      }
   }
}
