package dev._2lstudios.flamecord.balancer;

import dev._2lstudios.flamecord.FlameCord;
import net.md_5.bungee.ServerConnection;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;

public class Balancer {
   public static ServerInfo getBestServer() {
      ServerInfo serverWithLeastPlayers = null;
      int minPlayerCount = Integer.MAX_VALUE;

      for (String serverName : FlameCord.getInstance().getFlameCordConfiguration().getBalancerServers()) {
         ServerInfo serverInfo = ProxyServer.getInstance().getServerInfo(serverName);
         if (serverInfo != null) {
            int playerCount = serverInfo.getPlayers().size();
            if (playerCount < minPlayerCount) {
               minPlayerCount = playerCount;
               serverWithLeastPlayers = serverInfo;
            }
         }
      }

      return serverWithLeastPlayers;
   }

   public static boolean isEnabled() {
      return FlameCord.getInstance().getFlameCordConfiguration().isBalancerEnabled();
   }

   public static boolean isOnJoin() {
      return FlameCord.getInstance().getFlameCordConfiguration().isBalancerOnJoin();
   }

   public static boolean isServer(ServerConnection server) {
      return server == null ? false : isServer(server.getInfo());
   }

   public static boolean isServer(ServerInfo server) {
      return server == null ? false : FlameCord.getInstance().getFlameCordConfiguration().getBalancerServers().contains(server.getName());
   }

   public static boolean isFallback() {
      return FlameCord.getInstance().getFlameCordConfiguration().isBalancerFallback();
   }

   public static boolean isUseLobbyCommand() {
      return FlameCord.getInstance().getFlameCordConfiguration().isBalancerLobbyCommand();
   }

   public static boolean isServerCommandBlacklisted(ServerInfo server) {
      return server == null ? true : FlameCord.getInstance().getFlameCordConfiguration().getBalancerCommandBlacklist().contains(server.getName());
   }
}
