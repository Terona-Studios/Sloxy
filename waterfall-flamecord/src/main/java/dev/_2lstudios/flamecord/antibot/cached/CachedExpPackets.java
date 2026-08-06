package dev._2lstudios.flamecord.antibot.cached;

import dev._2lstudios.flamecord.antibot.LimboFilter;
import dev._2lstudios.flamecord.packets.SetExp;
import dev._2lstudios.flamecord.utils.PacketUtils;
import io.netty.buffer.ByteBuf;
import net.md_5.bungee.protocol.Protocol;

public class CachedExpPackets {
   private ByteBuf[][] byteBuf = new ByteBuf[LimboFilter.TOTAL_TICKS][PacketUtils.PROTOCOLS_COUNT];

   public CachedExpPackets() {
      this.create();
   }

   private void create() {
      int ticks = LimboFilter.TOTAL_TICKS;
      int interval = 2;
      float expInterval = 1.0F / ((float)ticks / interval);
      SetExp setExp = new SetExp(0.0F, 0, 0);

      for (int i = 0; i < ticks; i += interval) {
         setExp.setExpBar(setExp.getExpBar() + expInterval);
         setExp.setLevel(setExp.getLevel() + 1);
         PacketUtils.fillArray(this.byteBuf[i], setExp, Protocol.BOTFILTER);
      }
   }

   public ByteBuf get(int tick, int version) {
      if (tick >= this.byteBuf.length) {
         return null;
      } else {
         ByteBuf buf = this.byteBuf[tick][PacketUtils.rewriteVersion(version)];
         return buf != null ? buf.retainedDuplicate() : null;
      }
   }

   public void release() {
      for (ByteBuf[] buffers : this.byteBuf) {
         if (buffers != null) {
            for (ByteBuf buf : buffers) {
               if (buf != null) {
                  PacketUtils.releaseByteBuf(buf);
               }
            }
         }
      }

      this.byteBuf = null;
   }
}
