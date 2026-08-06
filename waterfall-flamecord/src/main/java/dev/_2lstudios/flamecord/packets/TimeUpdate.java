package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class TimeUpdate extends DefinedPacket {
   long age;
   long time;

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      buf.writeLong(this.age);
      buf.writeLong(this.time);
      if (protocolVersion >= 768) {
         buf.writeBoolean(false);
      }
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
   }

   @Generated
   public long getAge() {
      return this.age;
   }

   @Generated
   public long getTime() {
      return this.time;
   }

   @Generated
   public void setAge(long age) {
      this.age = age;
   }

   @Generated
   public void setTime(long time) {
      this.time = time;
   }

   @Generated
   @Override
   public String toString() {
      return "TimeUpdate(age=" + this.getAge() + ", time=" + this.getTime() + ")";
   }

   @Generated
   public TimeUpdate() {
   }

   @Generated
   public TimeUpdate(long age, long time) {
      this.age = age;
      this.time = time;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof TimeUpdate other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         return this.getAge() != other.getAge() ? false : this.getTime() == other.getTime();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof TimeUpdate;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $age = this.getAge();
      result = result * 59 + (int)($age >>> 32 ^ $age);
      long $time = this.getTime();
      return result * 59 + (int)($time >>> 32 ^ $time);
   }
}
