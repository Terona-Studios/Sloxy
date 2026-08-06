package dev._2lstudios.flamecord.antibot.cached;

import dev._2lstudios.flamecord.packets.RegistryData;
import dev._2lstudios.flamecord.utils.Dimension;
import dev._2lstudios.flamecord.utils.PacketUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import java.util.ArrayList;
import java.util.List;
import net.md_5.bungee.protocol.Protocol;

public class CachedRegistryData {
   private List<ByteBuf> bufs = new ArrayList<>();

   public CachedRegistryData(Dimension dimension, int version) {
      this.create(dimension, version);
   }

   private void create(Dimension dimension, int version) {
      for (RegistryData registryData : RegistryData.transform(dimension, version)) {
         this.bufs
            .add(
               PacketUtils.createPacket(
                  registryData, Protocol.BOTFILTER_CONFIGURATION, PacketUtils.getPacketId(registryData, version, Protocol.BOTFILTER_CONFIGURATION), version
               )
            );
      }
   }

   public void write(Channel channel) {
      for (ByteBuf buf : this.bufs) {
         channel.write(buf.retainedDuplicate(), channel.voidPromise());
      }
   }

   public void release() {
      for (ByteBuf buf : this.bufs) {
         buf.release();
      }
   }
}
