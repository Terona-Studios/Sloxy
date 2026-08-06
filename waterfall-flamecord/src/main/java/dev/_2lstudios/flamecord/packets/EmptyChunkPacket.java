package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import java.util.BitSet;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;
import se.llbit.nbt.CompoundTag;
import se.llbit.nbt.LongArrayTag;
import se.llbit.nbt.NamedTag;
import se.llbit.nbt.Tag;

public class EmptyChunkPacket extends DefinedPacket {
   int x;
   int z;

   @Override
   public void write(ByteBuf buf, Direction direction, int version) {
      buf.writeInt(this.x);
      buf.writeInt(this.z);
      if (version < 755) {
         buf.writeBoolean(true);
      }

      if (version >= 735 && version < 751) {
         buf.writeBoolean(true);
      }

      if (version < 755) {
         if (version == 47) {
            buf.writeShort(1);
         } else {
            writeVarInt(0, buf);
         }
      } else if (version < 757) {
         BitSet bitSet = new BitSet();

         for (int i = 0; i < 16; i++) {
            bitSet.set(i, false);
         }

         long[] mask = bitSet.toLongArray();
         DefinedPacket.writeVarInt(mask.length, buf);

         for (long l : mask) {
            buf.writeLong(l);
         }
      }

      if (version >= 477) {
         this.write1_14Heightmaps(buf, version);
         if (version >= 573 && version < 757) {
            if (version >= 751) {
               writeVarInt(1024, buf);

               for (int i = 0; i < 1024; i++) {
                  writeVarInt(1, buf);
               }
            } else {
               for (int i = 0; i < 1024; i++) {
                  buf.writeInt(0);
               }
            }
         }
      }

      if (version < 393) {
         writeArray(new byte[256], buf);
      } else if (version < 573) {
         writeArray(new byte[1024], buf);
      } else if (version < 757) {
         writeVarInt(0, buf);
      } else {
         byte[] sectionData = new byte[]{0, 0, 0, 0, 0, 0, 1, 0};
         writeVarInt(sectionData.length * 16, buf);

         for (int i = 0; i < 16; i++) {
            buf.writeBytes(sectionData);
         }
      }

      if (version >= 110) {
         DefinedPacket.writeVarInt(0, buf);
      }

      if (version >= 757) {
         byte[] lightData = new byte[]{1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 3, -1, -1, 0, 0};
         buf.ensureWritable(lightData.length);
         if (version >= 763) {
            buf.writeBytes(lightData, 1, lightData.length - 1);
         } else {
            buf.writeBytes(lightData);
         }
      }
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
   }

   private void write1_14Heightmaps(ByteBuf buf, int version) {
      long[] longArrayTag = new long[version < 757 ? 36 : 37];
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.add("MOTION_BLOCKING", new LongArrayTag(longArrayTag));
      Tag write = (Tag)(version >= 764 ? compoundTag : new NamedTag("", compoundTag));
      writeTag(write, buf, version);
   }

   @Generated
   public int getX() {
      return this.x;
   }

   @Generated
   public int getZ() {
      return this.z;
   }

   @Generated
   public void setX(int x) {
      this.x = x;
   }

   @Generated
   public void setZ(int z) {
      this.z = z;
   }

   @Generated
   @Override
   public String toString() {
      return "EmptyChunkPacket(x=" + this.getX() + ", z=" + this.getZ() + ")";
   }

   @Generated
   public EmptyChunkPacket() {
   }

   @Generated
   public EmptyChunkPacket(int x, int z) {
      this.x = x;
      this.z = z;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EmptyChunkPacket other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         return this.getX() != other.getX() ? false : this.getZ() == other.getZ();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof EmptyChunkPacket;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getX();
      return result * 59 + this.getZ();
   }
}
