package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;
import se.llbit.nbt.CompoundTag;
import se.llbit.nbt.IntTag;
import se.llbit.nbt.NamedTag;
import se.llbit.nbt.Tag;

public class SetSlot extends DefinedPacket {
   private int windowId;
   private int slot;
   private int item;
   private int count;
   private int data;

   public void write18(ByteBuf buf, Direction direction, int version) {
      buf.writeByte(this.windowId);
      buf.writeShort(this.slot);
      boolean isMap = this.item == 358;
      int id = isMap ? this.getCaptchaId(version) : this.item;
      boolean present = id > 0;
      if (version >= 404) {
         buf.writeBoolean(present);
      }

      if (!present && version < 404) {
         buf.writeShort(-1);
      }

      if (present) {
         if (version < 404) {
            buf.writeShort(id);
            buf.writeByte(this.count);
            buf.writeShort(this.data);
            buf.writeByte(0);
         } else {
            DefinedPacket.writeVarInt(id, buf);
            buf.writeByte(this.count);
            buf.writeShort(this.data);
            buf.writeByte(0);
         }
      }
   }

   public void write117(ByteBuf buf, Direction direction, int version) {
      if (version >= 768) {
         DefinedPacket.writeVarInt(this.windowId, buf);
      } else {
         buf.writeByte(this.windowId);
      }

      if (version >= 756) {
         DefinedPacket.writeVarInt(0, buf);
      }

      buf.writeShort(this.slot);
      boolean isMap = this.item == 358;
      int id = isMap ? this.getCaptchaId(version) : this.item;
      boolean present = id > 0;
      if (version >= 404) {
         if (version < 766) {
            buf.writeBoolean(present);
         }

         if (!present && version >= 766) {
            writeVarInt(0, buf);
            return;
         }
      }

      if (!present && version < 404) {
         buf.writeShort(-1);
      }

      if (present) {
         if (version < 404) {
            buf.writeShort(id);
         } else if (version >= 766) {
            DefinedPacket.writeVarInt(this.count, buf);
            DefinedPacket.writeVarInt(id, buf);
         } else {
            DefinedPacket.writeVarInt(id, buf);
            buf.writeByte(this.count);
         }

         if (version < 393) {
            buf.writeShort(this.data);
         }

         if (version < 755) {
            buf.writeByte(0);
         } else if (version < 766) {
            CompoundTag nbt = new CompoundTag();
            nbt.add("map", new IntTag(0));
            Tag write = (Tag)(version >= 764 ? nbt : new NamedTag("", nbt));
            DefinedPacket.writeTag(write, buf, version);
         } else if (isMap) {
            DefinedPacket.writeVarInt(1, buf);
            DefinedPacket.writeVarInt(0, buf);
            if (version < 768) {
               DefinedPacket.writeVarInt(26, buf);
            } else {
               DefinedPacket.writeVarInt(36, buf);
            }

            DefinedPacket.writeVarInt(0, buf);
         } else {
            DefinedPacket.writeVarInt(0, buf);
            DefinedPacket.writeVarInt(0, buf);
         }
      }
   }

   @Override
   public void write(ByteBuf buf, Direction direction, int version) {
      if (version >= 393) {
         this.write117(buf, direction, version);
      } else {
         this.write18(buf, direction, version);
      }
   }

   private int getCaptchaId(int version) {
      if (version <= 340) {
         return 358;
      } else if (version == 393) {
         return 608;
      } else if (version <= 404) {
         return 613;
      } else if (version <= 578) {
         return 671;
      } else if (version <= 754) {
         return 733;
      } else if (version <= 758) {
         return 847;
      } else if (version <= 760) {
         return 886;
      } else if (version <= 761) {
         return 914;
      } else if (version <= 762) {
         return 937;
      } else if (version <= 764) {
         return 941;
      } else if (version <= 765) {
         return 979;
      } else {
         return version <= 768 ? 982 : 1031;
      }
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
   }

   @Generated
   public int getWindowId() {
      return this.windowId;
   }

   @Generated
   public int getSlot() {
      return this.slot;
   }

   @Generated
   public int getItem() {
      return this.item;
   }

   @Generated
   public int getCount() {
      return this.count;
   }

   @Generated
   public int getData() {
      return this.data;
   }

   @Generated
   public void setWindowId(int windowId) {
      this.windowId = windowId;
   }

   @Generated
   public void setSlot(int slot) {
      this.slot = slot;
   }

   @Generated
   public void setItem(int item) {
      this.item = item;
   }

   @Generated
   public void setCount(int count) {
      this.count = count;
   }

   @Generated
   public void setData(int data) {
      this.data = data;
   }

   @Generated
   @Override
   public String toString() {
      return "SetSlot(windowId="
         + this.getWindowId()
         + ", slot="
         + this.getSlot()
         + ", item="
         + this.getItem()
         + ", count="
         + this.getCount()
         + ", data="
         + this.getData()
         + ")";
   }

   @Generated
   public SetSlot() {
   }

   @Generated
   public SetSlot(int windowId, int slot, int item, int count, int data) {
      this.windowId = windowId;
      this.slot = slot;
      this.item = item;
      this.count = count;
      this.data = data;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SetSlot other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getWindowId() != other.getWindowId()) {
         return false;
      } else if (this.getSlot() != other.getSlot()) {
         return false;
      } else if (this.getItem() != other.getItem()) {
         return false;
      } else {
         return this.getCount() != other.getCount() ? false : this.getData() == other.getData();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof SetSlot;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getWindowId();
      result = result * 59 + this.getSlot();
      result = result * 59 + this.getItem();
      result = result * 59 + this.getCount();
      return result * 59 + this.getData();
   }
}
