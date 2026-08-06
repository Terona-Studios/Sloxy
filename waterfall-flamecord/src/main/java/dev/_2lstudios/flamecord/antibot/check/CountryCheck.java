package dev._2lstudios.flamecord.antibot.check;

import com.maxmind.db.CHMCache;
import com.maxmind.db.MaxMindDbConstructor;
import com.maxmind.db.MaxMindDbParameter;
import com.maxmind.db.Reader;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LoggerWrapper;
import dev._2lstudios.flamecord.antibot.addressdata.AddressData;
import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import dev._2lstudios.flamecord.configuration.SloxyPaths;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URL;
import java.nio.file.Files;
import java.util.Collection;
import java.util.logging.Level;

public class CountryCheck {
   private FlameCordConfiguration config = FlameCord.getInstance().getFlameCordConfiguration();
   private LoggerWrapper logger = FlameCord.getInstance().getLoggerWrapper();
   private AddressDataManager addressDataManager;
   private Reader maxMindReader;

   public CountryCheck(AddressDataManager addressDataManager) {
      this.addressDataManager = addressDataManager;
   }

   public boolean isEnabled() {
      return this.config.isAntibotCountryEnabled();
   }

   public void download(URL url, File file) throws Exception {
      try (InputStream in = url.openStream()) {
         Files.copy(in, file.toPath());
      }
   }

   public void load() {
      if (this.isEnabled()) {
         File file = SloxyPaths.DATA_GEOLITE_COUNTRY;
         SloxyPaths.copyLegacyFileIfNeeded(file, SloxyPaths.LEGACY_GEOLITE_COUNTRY);

         try {
            if (!file.exists()) {
               System.out.println("Starting download of MaxMindDB (This will take some seconds...)");
               this.download(new URL("https://git.io/GeoLite2-Country.mmdb"), file);
            }

            this.maxMindReader = new Reader(file, new CHMCache());
         } catch (Exception var3) {
            System.out.println("MaxMindDB was not able to download!");
         }
      }
   }

   public void unload() {
      try {
         if (this.maxMindReader != null) {
            this.maxMindReader.close();
         }
      } catch (IOException var2) {
      }
   }

   private boolean isBlacklisted(FlameCordConfiguration config, String isoCode) {
      Collection<String> countryBlacklist = config.getAntibotCountryBlacklist();
      if (countryBlacklist != null && !countryBlacklist.isEmpty()) {
         for (String blacklisted : config.getAntibotCountryBlacklist()) {
            if (isoCode.contains(blacklisted)) {
               return true;
            }
         }
      }

      Collection<String> countryWhitelist = config.getAntibotCountryWhitelist();
      return countryWhitelist == null || countryWhitelist.isEmpty() ? false : !countryWhitelist.contains(isoCode);
   }

   public String getIsoCode(InetAddress address) {
      try {
         CountryCheck.LookupResult lookupResult = this.maxMindReader.get(address, CountryCheck.LookupResult.class);
         if (lookupResult == null) {
            return "LOCAL";
         } else {
            CountryCheck.Country country = lookupResult.getCountry();
            return country.getIsoCode();
         }
      } catch (Exception var5) {
         return null;
      }
   }

   public boolean check(SocketAddress remoteAddress) {
      if (this.config.isAntibotCountryEnabled()) {
         AddressData addressData = this.addressDataManager.getAddressData(remoteAddress);
         if (addressData.isWhitelisted()) {
            return false;
         }

         String addressCountry = addressData.getCountry();
         String country;
         if (addressCountry != null) {
            country = addressCountry;
         } else {
            country = this.getIsoCode(((InetSocketAddress)remoteAddress).getAddress());
            addressData.setCountry(country);
         }

         if (country != null && this.isBlacklisted(this.config, country)) {
            if (this.config.isAntibotCountryLog()) {
               this.logger.log(Level.INFO, "[{0}] has his country blocked from the server", remoteAddress);
            }

            if (this.config.isAntibotCountryFirewall()) {
               addressData.firewall("Blacklisted country");
            }

            return true;
         }
      }

      return false;
   }

   public static class Country {
      private final String isoCode;

      @MaxMindDbConstructor
      public Country(@MaxMindDbParameter(name = "iso_code") String isoCode) {
         this.isoCode = isoCode;
      }

      public String getIsoCode() {
         return this.isoCode;
      }
   }

   public static class LookupResult {
      private final CountryCheck.Country country;

      @MaxMindDbConstructor
      public LookupResult(@MaxMindDbParameter(name = "country") CountryCheck.Country country) {
         this.country = country;
      }

      public CountryCheck.Country getCountry() {
         return this.country;
      }
   }
}
