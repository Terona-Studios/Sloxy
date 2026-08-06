package dev._2lstudios.flamecord.commands;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.StatsData;
import dev._2lstudios.flamecord.configuration.MessagesConfiguration;
import java.util.Collection;
import java.util.HashSet;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class FlameCordStatsCommand {
   private Collection<ProxiedPlayer> showStats = new HashSet<>();

   public boolean isShowStats(ProxiedPlayer proxiedPlayer) {
      return this.showStats.contains(proxiedPlayer);
   }

   public void hideStats(ProxiedPlayer proxiedPlayer) {
      this.showStats.remove(proxiedPlayer);
   }

   public void showStats(ProxiedPlayer proxiedPlayer) {
      this.showStats.add(proxiedPlayer);
   }

   public Collection<ProxiedPlayer> getShowStats() {
      return this.showStats;
   }

   public void execute(CommandSender sender) {
      MessagesConfiguration messagesConfiguration = FlameCord.getInstance().getMessagesConfiguration();
      StatsData statsData = FlameCord.getInstance().getStatsData();
      int totalPings = statsData.getTotalPings();
      int totalConnections = statsData.getTotalConnections();
      int firewalled = statsData.getTotalFirewalled();
      int lastPings = statsData.getLastPings();
      int lastConnections = statsData.getLastConnections();
      int lastFirewalled = statsData.getLastFirewalled();
      if (sender instanceof ProxiedPlayer proxiedPlayer) {
         if (this.isShowStats(proxiedPlayer)) {
            this.hideStats(proxiedPlayer);
         } else {
            this.showStats(proxiedPlayer);
         }
      } else {
         sender.sendMessage(
            TextComponent.fromLegacyText(
               messagesConfiguration.getTranslation("antibot_stats", totalPings, totalConnections, lastPings, lastConnections, firewalled, lastFirewalled)
            )
         );
      }
   }
}
