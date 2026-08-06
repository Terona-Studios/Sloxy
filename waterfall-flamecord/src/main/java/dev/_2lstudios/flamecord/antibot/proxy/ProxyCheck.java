package dev._2lstudios.flamecord.antibot.proxy;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.logging.Level;

public class ProxyCheck {
   private FlameCordConfiguration config;
   private LoggerWrapper logger;
   private AddressDataManager addressDataManager;
   private IPCollection ipCollection = new IPCollection();

   public ProxyCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
      this.config = FlameCord.getInstance().getFlameCordConfiguration();
      this.logger = FlameCord.getInstance().getLoggerWrapper();
   }

   public void updateProxies() {
      List<String> lists = this.config.getAntibotProxyLists();
      if (!lists.isEmpty()) {
         Collection<ProxyLoadTask> proxyLoadTasks = new HashSet<>();
         FlameCord.getInstance().getLoggerWrapper().info("Updating proxy database from " + lists.size() + " websites... (It can take a while!)");

         for (String website : lists) {
            ProxyLoadTask loadingTask = new ProxyLoadTask(this, website);
            proxyLoadTasks.add(loadingTask);
            loadingTask.start(proxyLoadTasks);
         }

         ProxyRecurringCheck.start(proxyLoadTasks, this.ipCollection);
      }
   }

   public boolean check(String ip) {
      return this.ipCollection.contains(ip);
   }

   public boolean check(SocketAddress address) {
      if (!this.config.isAntibotProxyEnabled()) {
         return false;
      } else {
         AddressData addressData = this.addressDataManager.getAddressData(address);
         if (addressData.isWhitelisted()) {
            return false;
         } else {
            String ip = addressData.getHostString();
            Collection<String> whitelist = this.config.getAntibotProxyWhitelist();
            if (whitelist.contains(ip)) {
               return false;
            } else if (this.check(ip)) {
               if (this.config.isAntibotProxyLog()) {
                  this.logger.log(Level.INFO, "[{0}] was blocked for using a VPN/Proxy service", address);
               }

               if (this.config.isAntibotProxyFirewall()) {
                  addressData.firewall("Using VPN/Proxy services");
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   public void addProxy(String address) {
      if (address.contains("/")) {
         String[] parts = address.split("/");
         String baseIp = parts[0];
         int subnetMask = 32;
         if (parts.length > 1) {
            try {
               subnetMask = Integer.parseInt(parts[1]);
            } catch (NumberFormatException var6) {
            }
         }

         this.ipCollection.addSubnet(baseIp, subnetMask);
      } else {
         this.ipCollection.add(address.split(":")[0]);
      }
   }
}
