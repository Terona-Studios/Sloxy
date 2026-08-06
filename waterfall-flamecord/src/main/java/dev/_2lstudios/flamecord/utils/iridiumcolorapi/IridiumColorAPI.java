package dev._2lstudios.flamecord.utils.iridiumcolorapi;

import com.google.common.collect.ImmutableMap;
import dev._2lstudios.flamecord.utils.iridiumcolorapi.patterns.GradientPattern;
import dev._2lstudios.flamecord.utils.iridiumcolorapi.patterns.Pattern;
import dev._2lstudios.flamecord.utils.iridiumcolorapi.patterns.RainbowPattern;
import dev._2lstudios.flamecord.utils.iridiumcolorapi.patterns.SolidPattern;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ChatColor;

public class IridiumColorAPI {
   private static final List<String> SPECIAL_COLORS = Arrays.asList("&l", "&n", "&o", "&k", "&m", "§l", "§n", "§o", "§k", "§m");
   private static final Map<Color, ChatColor> COLORS = ImmutableMap.<Color, ChatColor>builder()
      .put(new Color(0), ChatColor.getByChar('0'))
      .put(new Color(170), ChatColor.getByChar('1'))
      .put(new Color(43520), ChatColor.getByChar('2'))
      .put(new Color(43690), ChatColor.getByChar('3'))
      .put(new Color(11141120), ChatColor.getByChar('4'))
      .put(new Color(11141290), ChatColor.getByChar('5'))
      .put(new Color(16755200), ChatColor.getByChar('6'))
      .put(new Color(11184810), ChatColor.getByChar('7'))
      .put(new Color(5592405), ChatColor.getByChar('8'))
      .put(new Color(5592575), ChatColor.getByChar('9'))
      .put(new Color(5635925), ChatColor.getByChar('a'))
      .put(new Color(5636095), ChatColor.getByChar('b'))
      .put(new Color(16733525), ChatColor.getByChar('c'))
      .put(new Color(16733695), ChatColor.getByChar('d'))
      .put(new Color(16777045), ChatColor.getByChar('e'))
      .put(new Color(16777215), ChatColor.getByChar('f'))
      .build();
   private static final List<Pattern> PATTERNS = Arrays.asList(new GradientPattern(), new SolidPattern(), new RainbowPattern());

   private static final boolean SUPPORTS_RGB(int protocol) {
      return protocol >= 735;
   }

   public static String process(String string, int protocol) {
      for (Pattern pattern : PATTERNS) {
         string = pattern.process(string, protocol);
      }

      return ChatColor.translateAlternateColorCodes('&', string);
   }

   public static List<String> process(Collection<String> strings, int protocol) {
      return strings.stream().map(s -> process(s, protocol)).collect(Collectors.toList());
   }

   public static String color(String string, Color color, int protocol) {
      return (SUPPORTS_RGB(protocol) ? ChatColor.of(color) : getClosestColor(color)) + string;
   }

   public static String color(String string, Color start, Color end, int protocol) {
      ChatColor[] colors = createGradient(start, end, withoutSpecialChar(string).length(), protocol);
      return apply(string, colors);
   }

   public static String rainbow(String string, float saturation, int protocol) {
      ChatColor[] colors = createRainbow(withoutSpecialChar(string).length(), saturation, protocol);
      return apply(string, colors);
   }

   public static ChatColor getColor(String string, int protocol) {
      return SUPPORTS_RGB(protocol) ? ChatColor.of(new Color(Integer.parseInt(string, 16))) : getClosestColor(new Color(Integer.parseInt(string, 16)));
   }

   public static String stripColorFormatting(String string) {
      return string.replaceAll("<#[0-9A-F]{6}>|[&§][a-f0-9lnokm]|<[/]?[A-Z]{5,8}(:[0-9A-F]{6})?[0-9]*>", "");
   }

   private static String apply(String source, ChatColor[] colors) {
      StringBuilder specialColors = new StringBuilder();
      StringBuilder stringBuilder = new StringBuilder();
      String[] characters = source.split("");
      int outIndex = 0;

      for (int i = 0; i < characters.length; i++) {
         if (!characters[i].equals("&") && !characters[i].equals("§")) {
            stringBuilder.append(colors[outIndex++]).append((CharSequence)specialColors).append(characters[i]);
         } else if (i + 1 < characters.length) {
            if (characters[i + 1].equals("r")) {
               specialColors.setLength(0);
            } else {
               specialColors.append(characters[i]);
               specialColors.append(characters[i + 1]);
            }

            i++;
         } else {
            stringBuilder.append(colors[outIndex++]).append((CharSequence)specialColors).append(characters[i]);
         }
      }

      return stringBuilder.toString();
   }

   private static String withoutSpecialChar(String source) {
      String workingString = source;

      for (String color : SPECIAL_COLORS) {
         if (workingString.contains(color)) {
            workingString = workingString.replace(color, "");
         }
      }

      return workingString;
   }

   private static ChatColor[] createRainbow(int step, float saturation, int protocol) {
      ChatColor[] colors = new ChatColor[step];
      double colorStep = 1.0 / step;

      for (int i = 0; i < step; i++) {
         Color color = Color.getHSBColor((float)(colorStep * i), saturation, saturation);
         if (SUPPORTS_RGB(protocol)) {
            colors[i] = ChatColor.of(color);
         } else {
            colors[i] = getClosestColor(color);
         }
      }

      return colors;
   }

   private static ChatColor[] createGradient(Color start, Color end, int step, int protocol) {
      ChatColor[] colors = new ChatColor[step];
      int stepR = Math.abs(start.getRed() - end.getRed()) / (step - 1);
      int stepG = Math.abs(start.getGreen() - end.getGreen()) / (step - 1);
      int stepB = Math.abs(start.getBlue() - end.getBlue()) / (step - 1);
      int[] direction = new int[]{start.getRed() < end.getRed() ? 1 : -1, start.getGreen() < end.getGreen() ? 1 : -1, start.getBlue() < end.getBlue() ? 1 : -1};

      for (int i = 0; i < step; i++) {
         Color color = new Color(
            start.getRed() + stepR * i * direction[0], start.getGreen() + stepG * i * direction[1], start.getBlue() + stepB * i * direction[2]
         );
         if (SUPPORTS_RGB(protocol)) {
            colors[i] = ChatColor.of(color);
         } else {
            colors[i] = getClosestColor(color);
         }
      }

      return colors;
   }

   private static ChatColor getClosestColor(Color color) {
      Color nearestColor = null;
      double nearestDistance = 2.147483647E9;

      for (Color constantColor : COLORS.keySet()) {
         double distance = Math.pow(color.getRed() - constantColor.getRed(), 2.0)
            + Math.pow(color.getGreen() - constantColor.getGreen(), 2.0)
            + Math.pow(color.getBlue() - constantColor.getBlue(), 2.0);
         if (nearestDistance > distance) {
            nearestColor = constantColor;
            nearestDistance = distance;
         }
      }

      return COLORS.get(nearestColor);
   }
}
