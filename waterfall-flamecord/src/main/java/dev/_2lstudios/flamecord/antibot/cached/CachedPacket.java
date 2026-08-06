package dev._2lstudios.flamecord.antibot.cached;

import dev._2lstudios.flamecord.utils.PacketUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.Protocol;

public class CachedPacket {
   private final Map<Integer, ByteBuf> bufs = new HashMap<>();

   public CachedPacket(DefinedPacket packet, Protocol... protocols) {
      if (packet != null) {
         PacketUtils.fillPackets(this.bufs, packet, protocols);
      }
   }

   public ByteBuf get(int version) {
      ByteBuf buf = this.bufs.getOrDefault(version, null);
      return buf == null ? null : buf.retainedDuplicate();
   }

   public void release() {
      if (this.bufs != null) {
         for (ByteBuf buf : this.bufs.values()) {
            PacketUtils.releaseByteBuf(buf);
         }
      }
   }
}
