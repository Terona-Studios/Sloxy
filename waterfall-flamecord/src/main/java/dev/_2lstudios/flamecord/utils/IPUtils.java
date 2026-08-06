package dev._2lstudios.flamecord.utils;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.logging.Level;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.netty.ChannelWrapper;

public class IPUtils {
   private static final String LOG_PREFIX = ChatColor.DARK_PURPLE + "[" + ChatColor.AQUA + "Sloxy" + ChatColor.DARK_PURPLE + "] " + ChatColor.RESET;
   public static InetAddress getAddress(UserConnection userCon) {
      return userCon.getAddress().getAddress();
   }

   public static InetAddress getAddress(ChannelWrapper wrapper) {
      return ((InetSocketAddress)wrapper.getRemoteAddress()).getAddress();
   }

   public static InetAddress getAddress(String ip) {
      try {
         return InetAddress.getByName(ip);
      } catch (UnknownHostException var2) {
         BungeeCord.getInstance().getLogger().log(Level.WARNING, LOG_PREFIX + "Could not get InetAddress for " + ip, (Throwable)var2);
         return null;
      }
   }
}
