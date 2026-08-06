package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class PlayerPosition extends DefinedPacket {
   private double x;
   private double y;
   private double z;
   private boolean onGround;

   @Override
   public void read(ByteBuf buf, Direction direction, int protocolVersion) {
      this.x = buf.readDouble();
      this.y = buf.readDouble();
      this.z = buf.readDouble();
      if (protocolVersion < 768) {
         this.onGround = buf.readBoolean();
      } else {
         short flags = buf.readUnsignedByte();
         this.onGround = (flags & 1) != 0;
      }
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
      handler.handle(this);
   }

   @Generated
   public double getX() {
      return this.x;
   }

   @Generated
   public double getY() {
      return this.y;
   }

   @Generated
   public double getZ() {
      return this.z;
   }

   @Generated
   public boolean isOnGround() {
      return this.onGround;
   }

   @Generated
   public void setX(double x) {
      this.x = x;
   }

   @Generated
   public void setY(double y) {
      this.y = y;
   }

   @Generated
   public void setZ(double z) {
      this.z = z;
   }

   @Generated
   public void setOnGround(boolean onGround) {
      this.onGround = onGround;
   }

   @Generated
   @Override
   public String toString() {
      return "PlayerPosition(x=" + this.getX() + ", y=" + this.getY() + ", z=" + this.getZ() + ", onGround=" + this.isOnGround() + ")";
   }

   @Generated
   public PlayerPosition() {
   }

   @Generated
   public PlayerPosition(double x, double y, double z, boolean onGround) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.onGround = onGround;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof PlayerPosition other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (Double.compare(this.getX(), other.getX()) != 0) {
         return false;
      } else if (Double.compare(this.getY(), other.getY()) != 0) {
         return false;
      } else {
         return Double.compare(this.getZ(), other.getZ()) != 0 ? false : this.isOnGround() == other.isOnGround();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof PlayerPosition;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $x = Double.doubleToLongBits(this.getX());
      result = result * 59 + (int)($x >>> 32 ^ $x);
      long $y = Double.doubleToLongBits(this.getY());
      result = result * 59 + (int)($y >>> 32 ^ $y);
      long $z = Double.doubleToLongBits(this.getZ());
      result = result * 59 + (int)($z >>> 32 ^ $z);
      return result * 59 + (this.isOnGround() ? 79 : 97);
   }
}
