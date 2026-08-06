package dev._2lstudios.flamecord.packets;

import io.netty.buffer.ByteBuf;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;

public class MapDataPacket extends DefinedPacket {
   private int mapId;
   private byte scale;
   private MapDataPacket.MapData data;

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      writeVarInt(this.mapId, buf);
      buf.writeByte(this.scale);
      if (protocolVersion >= 107 && protocolVersion < 755) {
         buf.writeBoolean(false);
      }

      if (protocolVersion >= 477) {
         buf.writeBoolean(false);
      }

      if (protocolVersion >= 755) {
         buf.writeBoolean(false);
      } else {
         writeVarInt(0, buf);
      }

      buf.writeByte(this.data.getColumns());
      buf.writeByte(this.data.getRows());
      buf.writeByte(this.data.getX());
      buf.writeByte(this.data.getY());
      buf.ensureWritable(3 + this.data.getData().length);
      writeArray(this.data.getData(), buf);
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
   }

   @Generated
   public int getMapId() {
      return this.mapId;
   }

   @Generated
   public byte getScale() {
      return this.scale;
   }

   @Generated
   public MapDataPacket.MapData getData() {
      return this.data;
   }

   @Generated
   public void setMapId(int mapId) {
      this.mapId = mapId;
   }

   @Generated
   public void setScale(byte scale) {
      this.scale = scale;
   }

   @Generated
   public void setData(MapDataPacket.MapData data) {
      this.data = data;
   }

   @Generated
   @Override
   public String toString() {
      return "MapDataPacket(mapId=" + this.getMapId() + ", scale=" + this.getScale() + ", data=" + this.getData() + ")";
   }

   @Generated
   public MapDataPacket() {
   }

   @Generated
   public MapDataPacket(int mapId, byte scale, MapDataPacket.MapData data) {
      this.mapId = mapId;
      this.scale = scale;
      this.data = data;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof MapDataPacket other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getMapId() != other.getMapId()) {
         return false;
      } else if (this.getScale() != other.getScale()) {
         return false;
      } else {
         Object this$data = this.getData();
         Object other$data = other.getData();
         return this$data == null ? other$data == null : this$data.equals(other$data);
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof MapDataPacket;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getMapId();
      result = result * 59 + this.getScale();
      Object $data = this.getData();
      return result * 59 + ($data == null ? 43 : $data.hashCode());
   }

   public static class MapData {
      private int columns;
      private int rows;
      private int x;
      private int y;
      private byte[] data;

      @Generated
      public MapData(int columns, int rows, int x, int y, byte[] data) {
         this.columns = columns;
         this.rows = rows;
         this.x = x;
         this.y = y;
         this.data = data;
      }

      @Generated
      public int getColumns() {
         return this.columns;
      }

      @Generated
      public int getRows() {
         return this.rows;
      }

      @Generated
      public int getX() {
         return this.x;
      }

      @Generated
      public int getY() {
         return this.y;
      }

      @Generated
      public byte[] getData() {
         return this.data;
      }
   }
}
