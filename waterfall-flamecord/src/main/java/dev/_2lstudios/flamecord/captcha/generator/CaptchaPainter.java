package dev._2lstudios.flamecord.captcha.generator;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Point2D.Double;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.Random;

public class CaptchaPainter {
   private final int width = 128;
   private final int height = 128;
   private Color background = Color.WHITE;
   private final Random rnd = new Random();

   public void setBackground(Color background) {
      if (background != null) {
         this.background = background;
      }
   }

   public BufferedImage draw(Font font, Color fGround, String text) {
      if (font == null) {
         throw new IllegalArgumentException("Font can not be null.");
      } else if (fGround == null) {
         throw new IllegalArgumentException("Foreground color can not be null.");
      } else if (text != null && text.length() >= 1) {
         BufferedImage img = this.createImage();
         Graphics g = img.getGraphics();

         try {
            Graphics2D g2 = this.configureGraphics(g, font, fGround);
            this.draw(g2, text);
         } finally {
            g.dispose();
         }

         return this.postProcess(img);
      } else {
         throw new IllegalArgumentException("No text given.");
      }
   }

   protected BufferedImage createImage() {
      return new BufferedImage(128, 128, 5);
   }

   protected Graphics2D configureGraphics(Graphics g, Font font, Color fGround) {
      if (!(g instanceof Graphics2D g2)) {
         throw new IllegalStateException("Graphics (" + g + ") that is not an instance of Graphics2D.");
      } else {
         this.configureGraphicsQuality(g2);
         g2.setColor(fGround);
         g2.setBackground(this.background);
         g2.setFont(font);
         g2.clearRect(0, 0, 128, 128);
         return g2;
      }
   }

   protected void configureGraphicsQuality(Graphics2D g2) {
      g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
      g2.setRenderingHint(RenderingHints.KEY_DITHERING, RenderingHints.VALUE_DITHER_ENABLE);
      g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
      g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
      g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
   }

   protected void draw(Graphics2D g, String text) {
      GlyphVector vector = g.getFont().createGlyphVector(g.getFontRenderContext(), text);
      this.transform(g, text, vector);
      Rectangle bounds = vector.getPixelBounds(null, 0.0F, 128.0F);
      float bw = (float)bounds.getWidth();
      float bh = (float)bounds.getHeight();
      boolean outlineEnabled = true;
      float wr = 128.0F / bw * (this.rnd.nextFloat() / 20.0F + 0.89F) * 1.0F;
      float hr = 128.0F / bh * (this.rnd.nextFloat() / 20.0F + 0.68F) * 1.0F;
      g.translate((double)((128.0F - bw * wr) / 2.0F), (double)((128.0F - bh * hr) / 2.0F));
      g.scale(wr, hr);
      float bx = (float)bounds.getX();
      float by = (float)bounds.getY();
      g.draw(
         vector.getOutline(
            Math.signum(this.rnd.nextFloat() - 0.5F) * 1.0F * 128.0F / 200.0F - bx,
            Math.signum(this.rnd.nextFloat() - 0.5F) * 1.0F * 128.0F / 70.0F + 128.0F - by
         )
      );
      g.drawGlyphVector(vector, -bx, 128.0F - by);
   }

   protected void transform(Graphics2D g, String text, GlyphVector v) {
      int glyphNum = v.getNumGlyphs();
      Point2D prePos = null;
      Rectangle2D preBounds = null;
      double rotateCur = (this.rnd.nextDouble() - 0.5) * Math.PI / 8.0;
      double rotateStep = Math.signum(rotateCur) * (this.rnd.nextDouble() * 3.0 * Math.PI / 8.0 / glyphNum);
      boolean rotateEnabled = true;

      for (int fi = 0; fi < glyphNum; fi++) {
         AffineTransform tr = AffineTransform.getRotateInstance(rotateCur);
         if (this.rnd.nextDouble() < 0.25) {
            rotateStep *= -1.0;
         }

         rotateCur += rotateStep;
         v.setGlyphTransform(fi, tr);
         Point2D pos = v.getGlyphPosition(fi);
         Rectangle2D bounds = v.getGlyphVisualBounds(fi).getBounds2D();
         Point2D newPos;
         if (prePos == null) {
            newPos = new Double(pos.getX() - bounds.getX(), pos.getY());
         } else {
            newPos = new Double(
               preBounds.getMaxX() + pos.getX() - bounds.getX() - Math.min(preBounds.getWidth(), bounds.getWidth()) * (this.rnd.nextDouble() / 20.0 + 0.27),
               pos.getY()
            );
         }

         v.setGlyphPosition(fi, newPos);
         prePos = newPos;
         preBounds = v.getGlyphVisualBounds(fi).getBounds2D();
      }
   }

   protected BufferedImage postProcess(BufferedImage img) {
      Rippler.AxisConfig vertical = new Rippler.AxisConfig(
         this.rnd.nextDouble() * 2.0 * Math.PI, (1.0 + this.rnd.nextDouble() * 2.0) * Math.PI, img.getHeight() / 10.0
      );
      Rippler.AxisConfig horizontal = new Rippler.AxisConfig(
         this.rnd.nextDouble() * 2.0 * Math.PI, (2.0 + this.rnd.nextDouble() * 2.0) * Math.PI, img.getWidth() / 100.0
      );
      Rippler op = new Rippler(vertical, horizontal);
      img = op.filter(img, this.createImage());
      float[] blurArray = new float[9];
      this.fillBlurArray(blurArray);
      ConvolveOp opx = new ConvolveOp(new Kernel(3, 3, blurArray), 1, null);
      return opx.filter(img, this.createImage());
   }

   protected void fillBlurArray(float[] array) {
      float sum = 0.0F;

      for (int fi = 0; fi < array.length; fi++) {
         array[fi] = this.rnd.nextFloat();
         sum += array[fi];
      }

      for (int fi = 0; fi < array.length; fi++) {
         array[fi] /= sum;
      }
   }
}
