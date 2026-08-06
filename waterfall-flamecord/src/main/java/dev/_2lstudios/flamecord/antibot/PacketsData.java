package dev._2lstudios.flamecord.antibot;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.enums.PacketsViolationReason;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class PacketsData {
   private SocketAddress address;
   private double packetsVls = 0.0;
   private double packetsVlsSize = 0.0;
   private double packetsVlsRate = 0.0;
   private long lastVlsCalculated = System.currentTimeMillis();
   private Map<Integer, Double> vlsByPacketId = new HashMap<>();
   private boolean cancelPrinted = false;

   public PacketsData(SocketAddress address) {
      this.address = address;
   }

   public double simplify(double number) {
      return (int)(number * 1000.0) / 1000.0;
   }

   public void printKick() {
      if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotPacketsLog()) {
         FlameCord.getInstance()
            .getLoggerWrapper()
            .info(
               "["
                  + this.address
                  + "] was kicked because of too many packets (Total: "
                  + this.simplify(this.packetsVls)
                  + "vls Size: "
                  + this.simplify(this.packetsVlsSize)
                  + "vls Rate: "
                  + this.simplify(this.packetsVlsRate)
                  + "vls)"
            );
      }
   }

   public void printCancel() {
      if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotPacketsLog() && !this.cancelPrinted) {
         FlameCord.getInstance()
            .getLoggerWrapper()
            .info(
               "["
                  + this.address
                  + "] was cancelled because of too many packets (Total: "
                  + this.simplify(this.packetsVls)
                  + "vls Size: "
                  + this.simplify(this.packetsVlsSize)
                  + "vls Rate: "
                  + this.simplify(this.packetsVlsRate)
                  + "vls)"
            );
         this.cancelPrinted = true;
      }
   }

   public void printPackets() {
      if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotPacketsDebug() && this.simplify(this.packetsVls) > 0.0) {
         FlameCord.getInstance()
            .getLoggerWrapper()
            .info(
               "["
                  + this.address
                  + "] debug is enabled, showing stats (Total: "
                  + this.simplify(this.packetsVls)
                  + "vls Size: "
                  + this.simplify(this.packetsVlsSize)
                  + "vls Rate: "
                  + this.simplify(this.packetsVlsRate)
                  + "vls)"
            );

         for (Entry<Integer, Double> entry : this.vlsByPacketId.entrySet()) {
            System.out.print(entry.getKey() + "-" + this.simplify(entry.getValue()) + "vls, ");
         }
      }
   }

   public double getPacketsVls() {
      if (System.currentTimeMillis() - this.lastVlsCalculated >= 1000L) {
         this.printPackets();
         this.cancelPrinted = false;
         this.packetsVls = 0.0;
         this.packetsVlsSize = 0.0;
         this.packetsVlsRate = 0.0;
         this.vlsByPacketId.clear();
         this.lastVlsCalculated = System.currentTimeMillis();
      }

      return this.packetsVls;
   }

   public void addVls(double packetsVls, PacketsViolationReason reason, int packetId) {
      this.packetsVls += packetsVls;
      this.vlsByPacketId.put(packetId, this.vlsByPacketId.getOrDefault(packetId, 0.0) + packetsVls);
      switch (reason) {
         case SIZE:
            this.packetsVlsSize += packetsVls;
            break;
         case RATE:
            this.packetsVlsRate += packetsVls;
      }
   }

   public double getPacketsVlsSize() {
      return this.packetsVlsSize;
   }

   public double getPacketsVlsRate() {
      return this.packetsVlsRate;
   }
}
