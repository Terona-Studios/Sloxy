package dev._2lstudios.flamecord.antibot;

public class StatsData {
   private long lastSecond = System.currentTimeMillis();
   private int totalPings = 0;
   private int totalConnections = 0;
   private int currentPings = 0;
   private int currentConnections = 0;
   private int lastPings = 0;
   private int lastConnections = 0;
   private int totalFirewalled = 0;
   private int currentFirewalled = 0;
   private int lastFirewalled = 0;

   public void resetData() {
      long currentTime = System.currentTimeMillis();
      if (currentTime - this.lastSecond > 1000L) {
         this.lastSecond = currentTime;
         this.lastPings = this.currentPings;
         this.lastConnections = this.currentConnections;
         this.lastFirewalled = this.currentFirewalled;
         this.currentPings = 0;
         this.currentConnections = 0;
         this.currentFirewalled = 0;
      }
   }

   public void addPing() {
      this.resetData();
      this.currentPings++;
      this.totalPings++;
   }

   public void addConnection() {
      this.resetData();
      this.currentConnections++;
      this.totalConnections++;
   }

   public void addFirewalled() {
      this.resetData();
      this.currentFirewalled++;
      this.totalFirewalled++;
   }

   public int getCurrentPings() {
      this.resetData();
      return this.currentPings;
   }

   public int getCurrentConnections() {
      this.resetData();
      return this.currentConnections;
   }

   public int getLastPings() {
      this.resetData();
      return this.lastPings;
   }

   public int getLastConnections() {
      this.resetData();
      return this.lastConnections;
   }

   public int getTotalPings() {
      return this.totalPings;
   }

   public int getTotalConnections() {
      return this.totalConnections;
   }

   public int getTotalFirewalled() {
      return this.totalFirewalled;
   }

   public int getCurrentFirewalled() {
      return this.currentFirewalled;
   }

   public int getLastFirewalled() {
      return this.lastFirewalled;
   }
}
