package net.md_5.bungee.api.event;

import java.util.UUID;
import lombok.Generated;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Event;

/**
 * Fired when a client responds to a resource pack sent via
 * {@link ProxiedPlayer#setResourcePack(String, String, boolean, UUID, net.md_5.bungee.api.chat.BaseComponent)}.
 * {@code packId} is the pack's UUID on 1.20.3+ clients (protocol 765+); on
 * older clients that identify packs by hash instead, it is a UUID derived
 * from the pack's hash so callers always have a stable identifier.
 */
public class ResourcePackStatusEvent extends Event {
   private final ProxiedPlayer player;
   private final UUID packId;
   private final Status status;

   public static enum Status {
      SUCCESSFULLY_LOADED,
      DECLINED,
      FAILED_DOWNLOAD,
      ACCEPTED,
      DOWNLOADED,
      INVALID_URL,
      FAILED_RELOAD,
      DISCARDED;

      public static Status fromProtocolResult(int result) {
         Status[] values = values();
         return result >= 0 && result < values.length ? values[result] : null;
      }
   }

   @Generated
   public ResourcePackStatusEvent(ProxiedPlayer player, UUID packId, Status status) {
      this.player = player;
      this.packId = packId;
      this.status = status;
   }

   @Generated
   public ProxiedPlayer getPlayer() {
      return this.player;
   }

   @Generated
   public UUID getPackId() {
      return this.packId;
   }

   @Generated
   public Status getStatus() {
      return this.status;
   }

   @Generated
   @Override
   public String toString() {
      return "ResourcePackStatusEvent(player=" + this.getPlayer() + ", packId=" + this.getPackId() + ", status=" + this.getStatus() + ")";
   }
}
