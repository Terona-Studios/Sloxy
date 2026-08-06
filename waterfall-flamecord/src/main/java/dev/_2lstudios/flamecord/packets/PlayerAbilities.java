package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class PlayerAbilities extends DefinedPacket {
   byte flags;
   float speed;
   float field;

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      buf.writeByte(this.flags);
      buf.writeFloat(this.speed);
      buf.writeFloat(this.field);
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
      throw new UnsupportedOperationException("Not supported yet.");
   }

   @Generated
   public byte getFlags() {
      return this.flags;
   }

   @Generated
   public float getSpeed() {
      return this.speed;
   }

   @Generated
   public float getField() {
      return this.field;
   }

   @Generated
   public void setFlags(byte flags) {
      this.flags = flags;
   }

   @Generated
   public void setSpeed(float speed) {
      this.speed = speed;
   }

   @Generated
   public void setField(float field) {
      this.field = field;
   }

   @Generated
   @Override
   public String toString() {
      return "PlayerAbilities(flags=" + this.getFlags() + ", speed=" + this.getSpeed() + ", field=" + this.getField() + ")";
   }

   @Generated
   public PlayerAbilities() {
   }

   @Generated
   public PlayerAbilities(byte flags, float speed, float field) {
      this.flags = flags;
      this.speed = speed;
      this.field = field;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof PlayerAbilities other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getFlags() != other.getFlags()) {
         return false;
      } else {
         return Float.compare(this.getSpeed(), other.getSpeed()) != 0 ? false : Float.compare(this.getField(), other.getField()) == 0;
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof PlayerAbilities;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getFlags();
      result = result * 59 + Float.floatToIntBits(this.getSpeed());
      return result * 59 + Float.floatToIntBits(this.getField());
   }
}
