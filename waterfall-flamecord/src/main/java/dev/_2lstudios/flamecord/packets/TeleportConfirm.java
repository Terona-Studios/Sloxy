package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class TeleportConfirm extends DefinedPacket {
   int teleportId;

   @Override
   public void read(ByteBuf buf, Direction direction, int protocolVersion) {
      this.teleportId = DefinedPacket.readVarInt(buf);
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
      handler.handle(this);
   }

   @Generated
   public int getTeleportId() {
      return this.teleportId;
   }

   @Generated
   public void setTeleportId(int teleportId) {
      this.teleportId = teleportId;
   }

   @Generated
   @Override
   public String toString() {
      return "TeleportConfirm(teleportId=" + this.getTeleportId() + ")";
   }

   @Generated
   public TeleportConfirm() {
   }

   @Generated
   public TeleportConfirm(int teleportId) {
      this.teleportId = teleportId;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof TeleportConfirm other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : this.getTeleportId() == other.getTeleportId();
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof TeleportConfirm;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      return result * 59 + this.getTeleportId();
   }
}
