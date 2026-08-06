package dev._2lstudios.flamecord.captcha;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.cached.CachedCaptcha;
import dev._2lstudios.flamecord.captcha.generator.CaptchaPainter;
import dev._2lstudios.flamecord.captcha.generator.map.CraftMapCanvas;
import dev._2lstudios.flamecord.captcha.generator.map.MapPalette;
import dev._2lstudios.flamecord.configuration.FlameCordConfiguration;
import dev._2lstudios.flamecord.packets.MapDataPacket;
import dev._2lstudios.flamecord.utils.PacketUtils;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lombok.Generated;

public final class CaptchaGeneration {
   private static final Random rnd = new Random();

   private static Font resolveFont(String familyName) {
      int style = 0;
      if (familyName.equalsIgnoreCase("MONOSPACED")) {
         style = 1;
      }

      try {
         return new Font(familyName, style, 12);
      } catch (Exception var3) {
         return new Font("SansSerif", style, 12);
      }
   }

   private static Font pickRandomFont(FlameCordConfiguration config) {
      List<String> families = config.getAntibotLimboCaptchaFonts();
      String family = families.get(rnd.nextInt(families.size()));
      Font font = resolveFont(family);
      int minSize = Math.max(10, config.getAntibotLimboCaptchaFontSizeMin());
      int maxSize = Math.max(minSize, config.getAntibotLimboCaptchaFontSizeMax());
      int size = minSize + rnd.nextInt(Math.max(1, maxSize - minSize + 1));
      return font.deriveFont((float)size);
   }

   public static void generateImages() {
      ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
      CaptchaPainter painter = new CaptchaPainter();
      FlameCordConfiguration config = FlameCord.getInstance().getFlameCordConfiguration();
      int numCaptchas = config.getAntibotLimboCaptchaCount();
      MapPalette.prepareColors();
      Color bgColor = parseColor(config.getAntibotLimboCaptchaBackground());
      painter.setBackground(bgColor);

      for (int i = 0; i < numCaptchas; i++) {
         executor.execute(() -> {
            String answer = randomAnswer(config);
            Font font = pickRandomFont(config);
            Color fgColor = randomForeground(config);
            BufferedImage image = painter.draw(font, fgColor, answer);
            drawRandomLines(image, config);
            CraftMapCanvas map = new CraftMapCanvas();
            map.drawImage(0, 0, image);
            MapDataPacket packet = new MapDataPacket(0, (byte)0, map.getMapData());
            PacketUtils.captchas.createCaptchaPacket(packet, answer);
         });
      }

      monitorAndShutdownExecutor(executor, numCaptchas);
   }

   private static Color parseColor(String name) {
      try {
         return (Color)Color.class.getField(name.toUpperCase()).get(null);
      } catch (Exception var2) {
         return Color.WHITE;
      }
   }

   private static void monitorAndShutdownExecutor(ExecutorService executor, int numCaptchas) {
      ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();
      ThreadPoolExecutor threadPool = (ThreadPoolExecutor)executor;
      long startTime = System.currentTimeMillis();
      monitor.scheduleAtFixedRate(() -> {
         int remaining = numCaptchas - threadPool.getQueue().size() - threadPool.getActiveCount();
         FlameCord.getInstance().getLoggerWrapper().info("Generating captcha [" + remaining + "/" + numCaptchas + "]");
         if (threadPool.getActiveCount() == 0 && threadPool.getQueue().isEmpty()) {
            monitor.shutdown();
            CachedCaptcha.setGenerated(true);
            executor.shutdown();
            FlameCord.getInstance().getLoggerWrapper().info("Captcha generated in " + (System.currentTimeMillis() - startTime) + " ms");
         }
      }, 0L, 1L, TimeUnit.SECONDS);
   }

   private static void drawRandomLines(BufferedImage image, FlameCordConfiguration config) {
      Graphics2D g2d = (Graphics2D)image.getGraphics();
      int count = Math.max(0, config.getAntibotLimboCaptchaLineCount());

      for (int i = 0; i < count; i++) {
         if (config.isAntibotLimboCaptchaLineRandomColor()) {
            g2d.setColor(randomLineColor());
         } else {
            g2d.setColor(randomForeground(config));
         }

         int x1 = rnd.nextInt(image.getWidth());
         int y1 = rnd.nextInt(image.getHeight());
         int x2 = rnd.nextInt(image.getWidth());
         int y2 = rnd.nextInt(image.getHeight());
         g2d.drawLine(x1, y1, x2, y2);
      }

      g2d.dispose();
   }

   private static Color randomLineColor() {
      return new Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));
   }

   private static Color randomForeground(FlameCordConfiguration config) {
      int min = config.getAntibotLimboCaptchaForegroundMin();
      int max = config.getAntibotLimboCaptchaForegroundMax();
      if (min < 0) {
         min = 0;
      }

      if (max > 255) {
         max = 255;
      }

      if (max < min) {
         max = min;
      }

      int range = max - min + 1;
      int threshold = 220;
      int attempts = 0;

      Color color;
      do {
         color = new Color(min + rnd.nextInt(range), min + rnd.nextInt(range), min + rnd.nextInt(range));
      } while (isNearWhite(color, threshold) && ++attempts < 20);

      return color;
   }

   private static boolean isNearWhite(Color color, int threshold) {
      return color.getRed() > threshold && color.getGreen() > threshold && color.getBlue() > threshold;
   }

   private static String randomAnswer(FlameCordConfiguration config) {
      int minLen = Math.max(1, config.getAntibotLimboCaptchaLengthMin());
      int maxLen = Math.max(minLen, config.getAntibotLimboCaptchaLengthMax());
      int length = minLen + rnd.nextInt(Math.max(1, maxLen - minLen + 1));
      return Integer.toString((int)Math.pow(10.0, length - 1) + rnd.nextInt((int)Math.pow(10.0, length) - (int)Math.pow(10.0, length - 1)));
   }

   @Generated
   private CaptchaGeneration() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
