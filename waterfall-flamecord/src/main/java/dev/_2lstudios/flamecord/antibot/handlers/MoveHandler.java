package dev._2lstudios.flamecord.antibot.handlers;

import dev._2lstudios.flamecord.packets.Player;
import dev._2lstudios.flamecord.packets.PlayerPosition;
import dev._2lstudios.flamecord.packets.PlayerPositionAndLook;
import dev._2lstudios.flamecord.packets.TeleportConfirm;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.netty.PacketHandler;

public class MoveHandler extends PacketHandler {
   private static final int DEFAULT_TELEPORT_ID = 9876;
   private static final double INVALID_Y_POSITION = -1.0;
   public static final int TELEPORT_TRIGGER_Y = 120;
   private static final double TELEPORT_TRIGGER_XZ = 7.0;
   public double x = 0.0;
   public double y = 0.0;
   public double z = 0.0;
   public boolean onGround = false;
   public int teleportId = -1;
   public int waitingTeleportId = 9876;
   public double lastY = 0.0;
   public int ticks = 0;
   private final UserConnection userConnection;

   public MoveHandler(UserConnection userConnection) {
      this.userConnection = userConnection;
   }

   @Override
   public void handle(Player player) throws Exception {
      this.onGround = player.isOnGround();
   }

   @Override
   public void handle(PlayerPosition pos) throws Exception {
      this.x = pos.getX();
      this.lastY = this.y;
      this.y = pos.getY();
      this.z = pos.getZ();
      this.onGround = pos.isOnGround();
      this.onMove();
   }

   @Override
   public void handle(PlayerPositionAndLook posRot) throws Exception {
      if (this.isTeleportTriggered(posRot)) {
         this.resetTeleportData();
      }

      if (this.updatePosition(posRot)) {
         this.onMove();
      }
   }

   @Override
   public void handle(TeleportConfirm confirm) throws Exception {
      if (confirm.getTeleportId() == this.waitingTeleportId) {
         this.resetTeleportData();
      }
   }

   private boolean updatePosition(PlayerPositionAndLook posRot) {
      boolean changed = false;
      if (this.x != posRot.getX()) {
         this.x = posRot.getX();
         changed = true;
      }

      if (this.lastY != this.y || this.y != posRot.getY()) {
         this.lastY = this.y;
         this.y = posRot.getY();
         changed = true;
      }

      if (this.z != posRot.getZ()) {
         this.z = posRot.getZ();
         changed = true;
      }

      if (this.onGround != posRot.isOnGround()) {
         this.onGround = posRot.isOnGround();
         changed = true;
      }

      return changed;
   }

   private boolean isTeleportTriggered(PlayerPositionAndLook posRot) {
      return this.userConnection.getPendingConnection().getVersion() <= 47
         && posRot.getX() == 7.0
         && posRot.getY() == 120.0
         && posRot.getZ() == 7.0
         && this.waitingTeleportId == 9876;
   }

   public void resetTeleportData() {
      this.ticks = 0;
      this.y = -1.0;
      this.lastY = -1.0;
      this.waitingTeleportId = -1;
   }

   public void onMove() {
   }

   public static double getSpeed(int ticks) {
      double powResult = Math.pow(0.98, ticks) - 1.0;
      double speed = -(powResult * 3.92);
      return formatDouble(speed);
   }

   public static double formatDouble(double value) {
      return Math.floor(value * 100.0) / 100.0;
   }

   @Override
   public String toString() {
      return "MoveHandler{x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", onGround="
         + this.onGround
         + ", teleportId="
         + this.teleportId
         + ", waitingTeleportId="
         + this.waitingTeleportId
         + ", lastY="
         + this.lastY
         + ", ticks="
         + this.ticks
         + "}";
   }
}
