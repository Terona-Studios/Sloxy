package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class DefaultSpawnPosition extends DefinedPacket {
   private int posX;
   private int posY;
   private int posZ;
   private float angle;

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      long location;
      if (protocolVersion < 477) {
         location = (this.posX & 67108863L) << 38 | (this.posY & 4095L) << 26 | this.posZ & 67108863L;
      } else {
         location = (this.posX & 67108863L) << 38 | (this.posZ & 67108863L) << 12 | this.posY & 4095L;
      }

      buf.writeLong(location);
      if (protocolVersion >= 755) {
         buf.writeFloat(this.angle);
      }
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
      throw new UnsupportedOperationException();
   }

   @Generated
   public DefaultSpawnPosition(int posX, int posY, int posZ, float angle) {
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
      this.angle = angle;
   }

   @Generated
   public DefaultSpawnPosition() {
   }

   @Generated
   public int getPosX() {
      return this.posX;
   }

   @Generated
   public int getPosY() {
      return this.posY;
   }

   @Generated
   public int getPosZ() {
      return this.posZ;
   }

   @Generated
   public float getAngle() {
      return this.angle;
   }

   @Generated
   public void setPosX(int posX) {
      this.posX = posX;
   }

   @Generated
   public void setPosY(int posY) {
      this.posY = posY;
   }

   @Generated
   public void setPosZ(int posZ) {
      this.posZ = posZ;
   }

   @Generated
   public void setAngle(float angle) {
      this.angle = angle;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof DefaultSpawnPosition other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getPosX() != other.getPosX()) {
         return false;
      } else if (this.getPosY() != other.getPosY()) {
         return false;
      } else {
         return this.getPosZ() != other.getPosZ() ? false : Float.compare(this.getAngle(), other.getAngle()) == 0;
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof DefaultSpawnPosition;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getPosX();
      result = result * 59 + this.getPosY();
      result = result * 59 + this.getPosZ();
      return result * 59 + Float.floatToIntBits(this.getAngle());
   }

   @Generated
   @Override
   public String toString() {
      return "DefaultSpawnPosition(posX=" + this.getPosX() + ", posY=" + this.getPosY() + ", posZ=" + this.getPosZ() + ", angle=" + this.getAngle() + ")";
   }
}
