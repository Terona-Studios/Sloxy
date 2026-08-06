package dev._2lstudios.flamecord.utils.iridiumcolorapi.patterns;

import dev._2lstudios.flamecord.utils.iridiumcolorapi.IridiumColorAPI;
import java.awt.Color;
import java.util.regex.Matcher;

public class GradientPattern implements Pattern {
   java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("<GRADIENT:([0-9A-Fa-f]{6})>(.*?)</GRADIENT:([0-9A-Fa-f]{6})>");

   @Override
   public String process(String string, int protocol) {
      Matcher matcher = this.pattern.matcher(string);

      while (matcher.find()) {
         String start = matcher.group(1);
         String end = matcher.group(3);
         String content = matcher.group(2);
         string = string.replace(
            matcher.group(), IridiumColorAPI.color(content, new Color(Integer.parseInt(start, 16)), new Color(Integer.parseInt(end, 16)), protocol)
         );
      }

      return string;
   }
}
