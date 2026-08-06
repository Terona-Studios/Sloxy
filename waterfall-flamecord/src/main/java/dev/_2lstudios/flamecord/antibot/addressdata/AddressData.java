package dev._2lstudios.flamecord.antibot.addressdata;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.StatsData;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import dev._2lstudios.flamecord.managers.UserWhitelistManager;
import java.util.Collection;
import java.util.HashSet;
import java.util.logging.Level;

public class AddressData {
   private FlameCordConfiguration config;
   private StatsData statsData;
   private Collection<String> nicknames = null;
   private final String hostString;
   private String lastNickname = "";
   private String country = null;
   private String firewallReason = null;
   private long lastPing = 0L;
   private long penultimateConnection = 0L;
   private long lastConnection = 0L;
   private long lastFirewall = 0L;
   private int pingsSecond = 0;
   private int totalPings = 0;
   private int connectionsSecond = 0;
   private int totalConnections = 0;
   private int latency = -1;
   private long firstHandshakeTime = -1L;

   public AddressData(String hostString) {
      this.config = FlameCord.getInstance().getFlameCordConfiguration();
      this.statsData = FlameCord.getInstance().getStatsData();
      this.hostString = hostString;
   }

   public Collection<String> getNicknames() {
      if (this.nicknames == null) {
         this.nicknames = new HashSet<>();
      }

      return this.nicknames;
   }

   public String getLastNickname() {
      return this.lastNickname;
   }

   public void addNickname(String nickname) {
      if (this.nicknames == null) {
         this.nicknames = new HashSet<>();
      }

      if (!this.lastNickname.equals(nickname)) {
         this.lastNickname = nickname;
         this.totalConnections = 1;
      }

      this.nicknames.add(nickname);
   }

   public void removeNickname(String nickname) {
      if (this.nicknames != null) {
         this.nicknames.remove(nickname);
      }
   }

   public void clearNicknames() {
      if (this.nicknames != null) {
         this.nicknames.clear();
      }
   }

   public long getPenultimateConnection() {
      return this.penultimateConnection;
   }

   public long getTimeSincePenultimateConnection() {
      return System.currentTimeMillis() - this.penultimateConnection;
   }

   public long getLastConnection() {
      return this.lastConnection;
   }

   public long getTimeSinceLastConnection() {
      return System.currentTimeMillis() - this.lastConnection;
   }

   private void updatePingsSecond() {
      if (System.currentTimeMillis() - this.lastPing >= 1000L) {
         this.pingsSecond = 0;
      }
   }

   public int getPingsSecond() {
      this.updatePingsSecond();
      return this.pingsSecond;
   }

   public void addPing() {
      this.statsData.addPing();
      this.updatePingsSecond();
      this.lastPing = System.currentTimeMillis();
      this.pingsSecond++;
      this.totalPings++;
   }

   public int getTotalPings() {
      return this.totalPings;
   }

   private void updateConnectionsSecond() {
      if (System.currentTimeMillis() - this.lastConnection >= 1000L) {
         this.connectionsSecond = 0;
      }
   }

   public int getConnectionsSecond() {
      this.updateConnectionsSecond();
      return this.connectionsSecond;
   }

   public void addConnection() {
      long currentTime = System.currentTimeMillis();
      this.statsData.addConnection();
      this.updateConnectionsSecond();
      this.penultimateConnection = this.lastConnection == 0L ? currentTime : this.lastConnection;
      this.lastConnection = currentTime;
      this.connectionsSecond++;
      this.totalConnections++;
   }

   public int getTotalConnections() {
      return this.totalConnections;
   }

   public String getHostString() {
      return this.hostString;
   }

   public boolean isFirewalled() {
      return System.currentTimeMillis() - this.lastFirewall < this.config.getAntibotFirewallExpire() * 1000;
   }

   public void firewall(String reason) {
      if (!FlameCord.getInstance().getFlameCordConfiguration().getAntibotFirewallWhitelist().contains(this.hostString) || !this.isWhitelisted()) {
         this.lastFirewall = System.currentTimeMillis();
         this.firewallReason = reason;
         this.statsData.addFirewalled();
         if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotFirewallLog()) {
            FlameCord.getInstance().getLoggerWrapper().log(Level.INFO, "[{0}] was firewalled because of " + reason, this.hostString);
         }

         FlameCord.getInstance().enqueueLinuxCommand("ipset add flamecord " + this.hostString);
      }
   }

   public void unfirewall() {
      this.lastFirewall = 0L;
      this.firewallReason = null;
   }

   public String getFirewallReason() {
      return this.isFirewalled() ? this.firewallReason : null;
   }

   public void setTotalConnections(int totalConnections) {
      this.totalConnections = totalConnections;
   }

   public String setCountry(String country) {
      return this.country = country;
   }

   public String getCountry() {
      return this.country;
   }

   public boolean hasNickname(String nickname) {
      return this.nicknames.contains(nickname);
   }

   public void startLatency() {
      this.firstHandshakeTime = System.currentTimeMillis();
   }

   public void stopLatency() {
      if (this.firstHandshakeTime != -1L) {
         long currentTime = System.currentTimeMillis();
         this.latency = (int)(currentTime - this.firstHandshakeTime);
         this.firstHandshakeTime = -1L;
      }
   }

   public int getLatency() {
      return this.latency;
   }

   public boolean isWhitelisted() {
      UserWhitelistManager userWhitelist = FlameCord.getInstance().getUserWhitelistManager();
      return userWhitelist.isWhitelisted(this.hostString) || userWhitelist.isWhitelisted(this.lastNickname);
   }
}
