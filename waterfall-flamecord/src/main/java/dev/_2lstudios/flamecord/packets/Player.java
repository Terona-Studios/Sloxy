package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class Player extends DefinedPacket {
   private boolean onGround;

   @Override
   public void read(ByteBuf buf, Direction direction, int protocolVersion) {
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
   public boolean isOnGround() {
      return this.onGround;
   }

   @Generated
   public void setOnGround(boolean onGround) {
      this.onGround = onGround;
   }

   @Generated
   @Override
   public String toString() {
      return "Player(onGround=" + this.isOnGround() + ")";
   }

   @Generated
   public Player() {
   }

   @Generated
   public Player(boolean onGround) {
      this.onGround = onGround;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Player other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : this.isOnGround() == other.isOnGround();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof Player;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      return result * 59 + (this.isOnGround() ? 79 : 97);
   }
}
