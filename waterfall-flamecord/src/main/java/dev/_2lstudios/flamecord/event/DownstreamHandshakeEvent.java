package dev._2lstudios.flamecord.event;

import lombok.Generated;
import net.md_5.bungee.api.Callback;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.AsyncEvent;
import net.md_5.bungee.protocol.packet.Handshake;

public class DownstreamHandshakeEvent extends AsyncEvent<DownstreamHandshakeEvent> {
   private Handshake originalHandshake;
   private Handshake modifiedHandshake;
   private ProxiedPlayer player;
   private ServerInfo server;

   public DownstreamHandshakeEvent(
      ProxiedPlayer player, Handshake originalHandshake, Handshake modifiedHandshake, ServerInfo server, Callback<DownstreamHandshakeEvent> done
   ) {
      super(done);
      this.player = player;
      this.originalHandshake = originalHandshake;
      this.modifiedHandshake = modifiedHandshake;
      this.server = server;
   }

   @Generated
   public Handshake getOriginalHandshake() {
      return this.originalHandshake;
   }

   @Generated
   public Handshake getModifiedHandshake() {
      return this.modifiedHandshake;
   }

   @Generated
   public ProxiedPlayer getPlayer() {
      return this.player;
   }

   @Generated
   public ServerInfo getServer() {
      return this.server;
   }

   @Generated
   public void setOriginalHandshake(Handshake originalHandshake) {
      this.originalHandshake = originalHandshake;
   }

   @Generated
   public void setModifiedHandshake(Handshake modifiedHandshake) {
      this.modifiedHandshake = modifiedHandshake;
   }

   @Generated
   public void setPlayer(ProxiedPlayer player) {
      this.player = player;
   }

   @Generated
   public void setServer(ServerInfo server) {
      this.server = server;
   }

   @Generated
   @Override
   public String toString() {
      return "DownstreamHandshakeEvent(originalHandshake="
         + this.getOriginalHandshake()
         + ", modifiedHandshake="
         + this.getModifiedHandshake()
         + ", player="
         + this.getPlayer()
         + ", server="
         + this.getServer()
         + ")";
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof DownstreamHandshakeEvent other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$originalHandshake = this.getOriginalHandshake();
         Object other$originalHandshake = other.getOriginalHandshake();
         if (this$originalHandshake == null ? other$originalHandshake == null : this$originalHandshake.equals(other$originalHandshake)) {
            Object this$modifiedHandshake = this.getModifiedHandshake();
            Object other$modifiedHandshake = other.getModifiedHandshake();
            if (this$modifiedHandshake == null ? other$modifiedHandshake == null : this$modifiedHandshake.equals(other$modifiedHandshake)) {
               Object this$player = this.getPlayer();
               Object other$player = other.getPlayer();
               if (this$player == null ? other$player == null : this$player.equals(other$player)) {
                  Object this$server = this.getServer();
                  Object other$server = other.getServer();
                  return this$server == null ? other$server == null : this$server.equals(other$server);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   protected boolean canEqual(Object other) {
      return other instanceof DownstreamHandshakeEvent;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $originalHandshake = this.getOriginalHandshake();
      result = result * 59 + ($originalHandshake == null ? 43 : $originalHandshake.hashCode());
      Object $modifiedHandshake = this.getModifiedHandshake();
      result = result * 59 + ($modifiedHandshake == null ? 43 : $modifiedHandshake.hashCode());
      Object $player = this.getPlayer();
      result = result * 59 + ($player == null ? 43 : $player.hashCode());
      Object $server = this.getServer();
      return result * 59 + ($server == null ? 43 : $server.hashCode());
   }
}
