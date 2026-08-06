package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class SetExp extends DefinedPacket {
   float expBar;
   int level;
   int totalExp;

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      buf.writeFloat(this.expBar);
      DefinedPacket.writeVarInt(this.level, buf);
      DefinedPacket.writeVarInt(this.totalExp, buf);
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
   }

   @Generated
   public float getExpBar() {
      return this.expBar;
   }

   @Generated
   public int getLevel() {
      return this.level;
   }

   @Generated
   public int getTotalExp() {
      return this.totalExp;
   }

   @Generated
   public void setExpBar(float expBar) {
      this.expBar = expBar;
   }

   @Generated
   public void setLevel(int level) {
      this.level = level;
   }

   @Generated
   public void setTotalExp(int totalExp) {
      this.totalExp = totalExp;
   }

   @Generated
   @Override
   public String toString() {
      return "SetExp(expBar=" + this.getExpBar() + ", level=" + this.getLevel() + ", totalExp=" + this.getTotalExp() + ")";
   }

   @Generated
   public SetExp() {
   }

   @Generated
   public SetExp(float expBar, int level, int totalExp) {
      this.expBar = expBar;
      this.level = level;
      this.totalExp = totalExp;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SetExp other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (Float.compare(this.getExpBar(), other.getExpBar()) != 0) {
         return false;
      } else {
         return this.getLevel() != other.getLevel() ? false : this.getTotalExp() == other.getTotalExp();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof SetExp;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + Float.floatToIntBits(this.getExpBar());
      result = result * 59 + this.getLevel();
      return result * 59 + this.getTotalExp();
   }
}
