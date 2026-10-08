package net.md_5.bungee.protocol.packet;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import lombok.Generated;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

/**
 * Clientbound "push" resource pack packet. Covers three wire eras that real
 * Minecraft has used for this packet, selected by protocolVersion:
 * <ul>
 * <li>&lt; 755 (pre-1.17): url, hash only.</li>
 * <li>755-764 (1.17 - 1.20.2): url, hash, forced, optional prompt (as a
 * legacy JSON-string chat component).</li>
 * <li>&gt;= 765 (1.20.3+): uuid, url, hash, forced, optional prompt (as an
 * NBT-encoded chat component) - matches Mojang's "Add Resource Pack" split.</li>
 * </ul>
 * {@link DefinedPacket#writeBaseComponent} / {@link DefinedPacket#readBaseComponent}
 * already branch on protocolVersion 765 for the JSON-string vs NBT component
 * encoding, so this class only needs to gate the surrounding fields.
 */
public class ResourcePackSend extends DefinedPacket {
   private UUID uuid;
   private String url;
   private String hash;
   private boolean forced;
   private BaseComponent promptMessage;

   @Override
   public void read(ByteBuf buf, Direction direction, int protocolVersion) {
      if (protocolVersion >= 765) {
         this.uuid = readUUID(buf);
      }

      this.url = readString(buf);
      this.hash = readString(buf, 40);
      if (protocolVersion >= 755) {
         this.forced = buf.readBoolean();
         this.promptMessage = readNullable(b -> readBaseComponent(b, protocolVersion), buf);
      }
   }

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      try {
         if (protocolVersion >= 765) {
            writeUUID(this.uuid != null ? this.uuid : UUID.randomUUID(), buf);
         }

         writeString(this.url, buf);
         writeString(this.hash != null ? this.hash : "", buf);
         if (protocolVersion >= 755) {
            buf.writeBoolean(this.forced);
            writeNullable(this.promptMessage, (msg, b) -> writeBaseComponent(msg, b, protocolVersion), buf);
         }
      } catch (RuntimeException e) {
         System.err.println(
            "[ResourcePackSend] write() failed: protocolVersion="
               + protocolVersion
               + " uuid="
               + this.uuid
               + " url="
               + this.url
               + " hash="
               + this.hash
               + " forced="
               + this.forced
               + " promptMessage="
               + this.promptMessage
               + " direction="
               + direction
         );
         throw e;
      }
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
   public String getUrl() {
      return this.url;
   }

   @Generated
   public String getHash() {
      return this.hash;
   }

   @Generated
   public boolean isForced() {
      return this.forced;
   }

   @Generated
   public BaseComponent getPromptMessage() {
      return this.promptMessage;
   }

   @Generated
   public void setUuid(UUID uuid) {
      this.uuid = uuid;
   }

   @Generated
   public void setUrl(String url) {
      this.url = url;
   }

   @Generated
   public void setHash(String hash) {
      this.hash = hash;
   }

   @Generated
   public void setForced(boolean forced) {
      this.forced = forced;
   }

   @Generated
   public void setPromptMessage(BaseComponent promptMessage) {
      this.promptMessage = promptMessage;
   }

   @Generated
   @Override
   public String toString() {
      return "ResourcePackSend(uuid="
         + this.getUuid()
         + ", url="
         + this.getUrl()
         + ", hash="
         + this.getHash()
         + ", forced="
         + this.isForced()
         + ", promptMessage="
         + this.getPromptMessage()
         + ")";
   }

   @Generated
   public ResourcePackSend() {
   }

   @Generated
   public ResourcePackSend(UUID uuid, String url, String hash, boolean forced, BaseComponent promptMessage) {
      this.uuid = uuid;
      this.url = url;
      this.hash = hash;
      this.forced = forced;
      this.promptMessage = promptMessage;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ResourcePackSend other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.isForced() != other.isForced()) {
         return false;
      } else {
         Object this$uuid = this.getUuid();
         Object other$uuid = other.getUuid();
         if (this$uuid == null ? other$uuid != null : !this$uuid.equals(other$uuid)) {
            return false;
         }

         Object this$url = this.getUrl();
         Object other$url = other.getUrl();
         if (this$url == null ? other$url != null : !this$url.equals(other$url)) {
            return false;
         }

         Object this$hash = this.getHash();
         Object other$hash = other.getHash();
         if (this$hash == null ? other$hash != null : !this$hash.equals(other$hash)) {
            return false;
         }

         Object this$promptMessage = this.getPromptMessage();
         Object other$promptMessage = other.getPromptMessage();
         return this$promptMessage == null ? other$promptMessage == null : this$promptMessage.equals(other$promptMessage);
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof ResourcePackSend;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + (this.isForced() ? 79 : 97);
      Object $uuid = this.getUuid();
      result = result * 59 + ($uuid == null ? 43 : $uuid.hashCode());
      Object $url = this.getUrl();
      result = result * 59 + ($url == null ? 43 : $url.hashCode());
      Object $hash = this.getHash();
      result = result * 59 + ($hash == null ? 43 : $hash.hashCode());
      Object $promptMessage = this.getPromptMessage();
      return result * 59 + ($promptMessage == null ? 43 : $promptMessage.hashCode());
   }
}
