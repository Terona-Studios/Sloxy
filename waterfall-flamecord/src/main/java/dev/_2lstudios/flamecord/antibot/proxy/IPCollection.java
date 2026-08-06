package dev._2lstudios.flamecord.antibot.proxy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class IPCollection {
   private final Map<String, IPCollection> children = new ConcurrentHashMap<>();
   private boolean isEndOfIP = false;
   private int ipCount = 0;

   public void add(String ip) {
      String[] octets = ip.split("\\.");
      if (this.addRecursive(octets, 0)) {
         this.ipCount++;
      }
   }

   private boolean addRecursive(String[] octets, int index) {
      if (index >= octets.length) {
         if (!this.isEndOfIP) {
            this.isEndOfIP = true;
            return true;
         } else {
            return false;
         }
      } else {
         String octet = octets[index];
         IPCollection child = this.children.computeIfAbsent(octet, k -> new IPCollection());
         return child.addRecursive(octets, index + 1);
      }
   }

   public boolean contains(String ip) {
      String[] octets = ip.split("\\.");
      return this.containsRecursive(octets, 0);
   }

   private boolean containsRecursive(String[] octets, int index) {
      if (index >= octets.length) {
         return this.isEndOfIP;
      } else {
         IPCollection child = this.children.get(octets[index]);
         return child == null ? false : child.containsRecursive(octets, index + 1);
      }
   }

   public void addSubnet(String baseIp, int subnetMask) {
      String[] octets = baseIp.split("\\.");
      this.addSubnetRecursive(octets, subnetMask, 0);
   }

   private void addSubnetRecursive(String[] octets, int subnetMask, int index) {
      if (subnetMask > 0 && index < octets.length) {
         String octet = octets[index];
         IPCollection child = this.children.computeIfAbsent(octet, k -> new IPCollection());
         child.addSubnetRecursive(octets, subnetMask - 8, index + 1);
      } else {
         this.isEndOfIP = true;
      }
   }

   public int size() {
      return this.ipCount;
   }
}
