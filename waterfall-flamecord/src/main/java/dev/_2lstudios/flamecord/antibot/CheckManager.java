package dev._2lstudios.flamecord.antibot;

import dev._2lstudios.flamecord.antibot.addressdata.AddressDataManager;
import dev._2lstudios.flamecord.antibot.check.AccountsCheck;
import dev._2lstudios.flamecord.antibot.check.CountryCheck;
import dev._2lstudios.flamecord.antibot.check.FastChatCheck;
import dev._2lstudios.flamecord.antibot.check.LatencyCheck;
import dev._2lstudios.flamecord.antibot.check.LimboCheck;
import dev._2lstudios.flamecord.antibot.check.LockdownCheck;
import dev._2lstudios.flamecord.antibot.check.NicknameCheck;
import dev._2lstudios.flamecord.antibot.check.PacketsCheck;
import dev._2lstudios.flamecord.antibot.check.PasswordCheck;
import dev._2lstudios.flamecord.antibot.check.RatelimitCheck;
import dev._2lstudios.flamecord.antibot.check.ReconnectCheck;
import dev._2lstudios.flamecord.antibot.proxy.ProxyCheck;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import lombok.Generated;

public class CheckManager {
   private final AccountsCheck accountsCheck;
   private final CountryCheck countryCheck;
   private final FastChatCheck fastChatCheck;
   private final NicknameCheck nicknameCheck;
   private final PasswordCheck passwordCheck;
   private final RatelimitCheck ratelimitCheck;
   private final ReconnectCheck reconnectCheck;
   private final PacketsCheck packetsCheck;
   private final ProxyCheck proxyCheck;
   private final LockdownCheck lockdownCheck;
   private final LatencyCheck latencyCheck;
   private final LimboCheck limboCheck;

   public CheckManager(AddressDataManager addressDataManager, FlameCordConfiguration config) {
      this.accountsCheck = new AccountsCheck(addressDataManager);
      this.countryCheck = new CountryCheck(addressDataManager);
      this.fastChatCheck = new FastChatCheck(addressDataManager);
      this.nicknameCheck = new NicknameCheck(addressDataManager);
      this.passwordCheck = new PasswordCheck(addressDataManager);
      this.ratelimitCheck = new RatelimitCheck(addressDataManager);
      this.reconnectCheck = new ReconnectCheck(addressDataManager);
      this.packetsCheck = new PacketsCheck();
      this.proxyCheck = new ProxyCheck(addressDataManager);
      this.lockdownCheck = new LockdownCheck(addressDataManager);
      this.latencyCheck = new LatencyCheck(addressDataManager);
      this.limboCheck = new LimboCheck(addressDataManager);
      this.countryCheck.load();
      if (config.isAntibotProxyEnabled()) {
         new Thread(() -> this.proxyCheck.updateProxies()).start();
      }
   }

   public void unload() {
      this.countryCheck.unload();
   }

   @Generated
   public AccountsCheck getAccountsCheck() {
      return this.accountsCheck;
   }

   @Generated
   public CountryCheck getCountryCheck() {
      return this.countryCheck;
   }

   @Generated
   public FastChatCheck getFastChatCheck() {
      return this.fastChatCheck;
   }

   @Generated
   public NicknameCheck getNicknameCheck() {
      return this.nicknameCheck;
   }

   @Generated
   public PasswordCheck getPasswordCheck() {
      return this.passwordCheck;
   }

   @Generated
   public RatelimitCheck getRatelimitCheck() {
      return this.ratelimitCheck;
   }

   @Generated
   public ReconnectCheck getReconnectCheck() {
      return this.reconnectCheck;
   }

   @Generated
   public PacketsCheck getPacketsCheck() {
      return this.packetsCheck;
   }

   @Generated
   public ProxyCheck getProxyCheck() {
      return this.proxyCheck;
   }

   @Generated
   public LockdownCheck getLockdownCheck() {
      return this.lockdownCheck;
   }

   @Generated
   public LatencyCheck getLatencyCheck() {
      return this.latencyCheck;
   }

   @Generated
   public LimboCheck getLimboCheck() {
      return this.limboCheck;
   }
}
