package dev._2lstudios.flamecord.antibot.cached;

import dev._2lstudios.flamecord.packets.MapDataPacket;
import dev._2lstudios.flamecord.utils.PacketUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;

public class CachedCaptcha {
   private static final Random random = new Random();
   private static final List<CachedCaptcha.CaptchaHolder> captchas = new ArrayList<>();
   private static final AtomicInteger counter = new AtomicInteger();
   public static boolean generated = false;
   private static final Map<Integer, Integer> packetIds = new HashMap<>();

   public void createCaptchaPacket(MapDataPacket map, String answer) {
      Map<Integer, ByteBuf> versionedPackets = new HashMap<>();

      for (Entry<Integer, Integer> entry : packetIds.entrySet()) {
         int version = entry.getKey();
         int packetId = entry.getValue();
         versionedPackets.put(version, PacketUtils.createPacket(map, packetId, version));
      }

      captchas.add(new CachedCaptcha.CaptchaHolder(answer, versionedPackets));
   }

   public CachedCaptcha.CaptchaHolder randomCaptcha() {
      return captchas.isEmpty() ? null : captchas.get(random.nextInt(captchas.size()));
   }

   public synchronized void releaseAndClear() {
      for (CachedCaptcha.CaptchaHolder holder : captchas) {
         for (ByteBuf buf : holder.versionedPackets.values()) {
            PacketUtils.releaseByteBuf(buf);
         }
      }

      captchas.clear();
      counter.set(0);
      generated = false;
   }

   @Generated
   public static boolean isGenerated() {
      return generated;
   }

   @Generated
   public static void setGenerated(boolean generated) {
      CachedCaptcha.generated = generated;
   }

   static {
      packetIds.put(47, 52);
      packetIds.put(107, 36);
      packetIds.put(393, 38);
      packetIds.put(477, 38);
      packetIds.put(573, 39);
      packetIds.put(751, 37);
      packetIds.put(755, 39);
      packetIds.put(759, 36);
      packetIds.put(760, 38);
      packetIds.put(761, 37);
      packetIds.put(762, 41);
      packetIds.put(764, 42);
      packetIds.put(766, 44);
      packetIds.put(768, 45);
      packetIds.put(770, 44);
      packetIds.put(771, 45);
      packetIds.put(773, 50);
   }

   public static class CaptchaHolder {
      private final String answer;
      private final Map<Integer, ByteBuf> versionedPackets;

      public void write(Channel channel, int version, boolean flush) {
         ByteBuf buf = this.findPacket(version);
         if (buf != null) {
            channel.write(buf.retainedDuplicate(), channel.voidPromise());
            if (flush) {
               channel.flush();
            }
         } else {
            throw new IllegalArgumentException("Version found but returned null for CachedCaptcha: " + version);
         }
      }

      private ByteBuf findPacket(int version) {
         if (version <= 47) {
            return this.versionedPackets.get(47);
         } else if (version <= 340) {
            return this.versionedPackets.get(107);
         } else if (version <= 404) {
            return this.versionedPackets.get(393);
         } else if (version <= 498) {
            return this.versionedPackets.get(477);
         } else if (version <= 578) {
            return this.versionedPackets.get(573);
         } else if (version <= 754) {
            return this.versionedPackets.get(751);
         } else if (version <= 758) {
            return this.versionedPackets.get(755);
         } else if (version <= 759) {
            return this.versionedPackets.get(759);
         } else if (version <= 760) {
            return this.versionedPackets.get(760);
         } else if (version <= 761) {
            return this.versionedPackets.get(761);
         } else if (version <= 763) {
            return this.versionedPackets.get(762);
         } else if (version <= 765) {
            return this.versionedPackets.get(764);
         } else if (version <= 769) {
            return this.versionedPackets.get(768);
         } else if (version <= 770) {
            return this.versionedPackets.get(770);
         } else if (version <= 772) {
            return this.versionedPackets.get(771);
         } else if (version <= 774) {
            return this.versionedPackets.get(773);
         } else {
            throw new IllegalArgumentException("Version not found for CachedCaptcha: " + version);
         }
      }

      @Generated
      public CaptchaHolder(String answer, Map<Integer, ByteBuf> versionedPackets) {
         this.answer = answer;
         this.versionedPackets = versionedPackets;
      }

      @Generated
      public String getAnswer() {
         return this.answer;
      }

      @Generated
      public Map<Integer, ByteBuf> getVersionedPackets() {
         return this.versionedPackets;
      }
   }
}
