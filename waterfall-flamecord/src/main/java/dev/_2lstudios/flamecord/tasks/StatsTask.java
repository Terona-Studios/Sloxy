package dev._2lstudios.flamecord.tasks;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.BlockedPlayersNotifier;
import dev._2lstudios.flamecord.antibot.StatsData;
import dev._2lstudios.flamecord.commands.FlameCordStatsCommand;
import dev._2lstudios.flamecord.configuration.MessagesConfiguration;
import java.util.Collection;
import java.util.HashSet;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class StatsTask implements Runnable {
   private FlameCordStatsCommand flameCordStatsCommand;
   private StatsData statsData;
   private MessagesConfiguration messagesConfiguration;

   public StatsTask(FlameCordStatsCommand flameCordStatsCommand, StatsData statsData, MessagesConfiguration messagesConfiguration) {
      this.flameCordStatsCommand = flameCordStatsCommand;
      this.statsData = statsData;
      this.messagesConfiguration = messagesConfiguration;
   }

   @Override
   public void run() {
      while (!Thread.interrupted()) {
         BlockedPlayersNotifier.Summary summary = FlameCord.getInstance().getBlockedPlayersNotifier().drainReadySummary();
         boolean blockedActionbarEnabled = FlameCord.getInstance().getFlameCordConfiguration().isAntibotBlockedActionbarEnabled();
         Collection<ProxiedPlayer> notifyPlayers = new HashSet<>();
         if (blockedActionbarEnabled) {
            for (ProxiedPlayer player : ProxyServer.getInstance().getPlayers()) {
               if (player.hasPermission("flamecord.notify")) {
                  notifyPlayers.add(player);
               }
            }
         }

         if (blockedActionbarEnabled && summary != null && !notifyPlayers.isEmpty()) {
            String message;
            if (summary.isSingle()) {
               message = this.messagesConfiguration.getTranslation("antibot_notify_blocked_single", summary.getSingleSubject());
            } else {
               message = this.messagesConfiguration.getTranslation("antibot_notify_blocked_multiple", summary.getCount());
            }

            BaseComponent[] actionMessage = TextComponent.fromLegacyText(message);

            for (ProxiedPlayer playerx : notifyPlayers) {
               playerx.sendMessage(ChatMessageType.ACTION_BAR, actionMessage);
            }
         } else {
            for (ProxiedPlayer proxiedPlayer : this.flameCordStatsCommand.getShowStats()) {
               if (!notifyPlayers.contains(proxiedPlayer)) {
                  int currentPings = this.statsData.getCurrentPings();
                  int currentConnections = this.statsData.getCurrentConnections();
                  int totalFirewalled = this.statsData.getTotalFirewalled();
                  BaseComponent[] actionMessage = TextComponent.fromLegacyText(
                     this.messagesConfiguration.getTranslation("antibot_stats_actionbar", currentPings, currentConnections, totalFirewalled)
                  );
                  proxiedPlayer.sendMessage(ChatMessageType.ACTION_BAR, actionMessage);
               }
            }
         }

         try {
            Thread.sleep(200L);
         } catch (InterruptedException var10) {
            var10.printStackTrace();
         }
      }
   }
}
