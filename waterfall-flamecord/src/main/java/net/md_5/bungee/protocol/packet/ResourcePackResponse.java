package net.md_5.bungee.protocol.packet;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

/**
 * Serverbound resource pack status response. Field layout by protocolVersion:
 * <ul>
 * <li>&lt; 210 (1.8-1.9): hash, result.</li>
 * <li>210-764 (1.10 - 1.20.2): result only.</li>
 * <li>&gt;= 765 (1.20.3+): uuid, result - matches the "Add Resource Pack" split.</li>
 * </ul>
 * {@code result} is Mojang's protocol enum ordinal (0=SUCCESSFULLY_LOADED,
 * 1=DECLINED, 2=FAILED_DOWNLOAD, 3=ACCEPTED, 4=DOWNLOADED, 5=INVALID_URL,
 * 6=FAILED_RELOAD, 7=DISCARDED) - see ResourcePackStatusEvent.Status.
 */
public class ResourcePackResponse extends DefinedPacket {
   private UUID uuid;
   private String hash;
   private int result;

   @Override
   public void read(ByteBuf buf, Direction direction, int protocolVersion) {
      if (protocolVersion >= 765) {
         this.uuid = readUUID(buf);
      } else if (protocolVersion < 210) {
         this.hash = readString(buf, 40);
      }

      this.result = readVarInt(buf);
   }

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      if (protocolVersion >= 765) {
         writeUUID(this.uuid != null ? this.uuid : new UUID(0L, 0L), buf);
      } else if (protocolVersion < 210) {
         writeString(this.hash != null ? this.hash : "", buf);
      }

      writeVarInt(this.result, buf);
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
      handler.handle(this);
   }

   @Generated
   public UUID getUuid() {
      return this.uuid;
   }

   @Generated
   public String getHash() {
      return this.hash;
   }

   @Generated
   public int getResult() {
      return this.result;
   }

   @Generated
   public void setUuid(UUID uuid) {
      this.uuid = uuid;
   }

   @Generated
   public void setHash(String hash) {
      this.hash = hash;
   }

   @Generated
   public void setResult(int result) {
      this.result = result;
   }

   @Generated
   @Override
   public String toString() {
      return "ResourcePackResponse(uuid=" + this.getUuid() + ", hash=" + this.getHash() + ", result=" + this.getResult() + ")";
   }

   @Generated
   public ResourcePackResponse() {
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ResourcePackResponse other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getResult() != other.getResult()) {
         return false;
      } else {
         Object this$uuid = this.getUuid();
         Object other$uuid = other.getUuid();
         if (this$uuid == null ? other$uuid != null : !this$uuid.equals(other$uuid)) {
            return false;
         }

         Object this$hash = this.getHash();
         Object other$hash = other.getHash();
         return this$hash == null ? other$hash == null : this$hash.equals(other$hash);
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof ResourcePackResponse;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getResult();
      Object $uuid = this.getUuid();
      result = result * 59 + ($uuid == null ? 43 : $uuid.hashCode());
      Object $hash = this.getHash();
      return result * 59 + ($hash == null ? 43 : $hash.hashCode());
   }
}
