package dev._2lstudios.flamecord.captcha.generator.map;

import dev._2lstudios.flamecord.packets.MapDataPacket;
import java.awt.image.BufferedImage;
import java.util.Arrays;

public class CraftMapCanvas {
   private static final ThreadLocal<byte[]> mcPixelsBuffer = ThreadLocal.withInitial(() -> new byte[16384]);
   private final byte[] buffer = mcPixelsBuffer.get();

   public CraftMapCanvas() {
      Arrays.fill(this.buffer, (byte)-1);
   }

   public void setPixel(int x, int y, byte color) {
      if (x >= 0 && y >= 0 && x < 128 && y < 128 && this.buffer[y * 128 + x] != color) {
         this.buffer[y * 128 + x] = color;
      }
   }

   public void drawImage(int x, int y, BufferedImage image) {
      int[] bytes = MapPalette.imageToBytes(image);
      int width = image.getWidth(null);
      int height = image.getHeight(null);

      for (int x2 = 0; x2 < width; x2++) {
         for (int y2 = 0; y2 < height; y2++) {
            this.setPixel(x + x2, y + y2, (byte)bytes[y2 * width + x2]);
         }
      }
   }

   public MapDataPacket.MapData getMapData() {
      return new MapDataPacket.MapData(128, 128, 0, 0, this.buffer);
   }
}
