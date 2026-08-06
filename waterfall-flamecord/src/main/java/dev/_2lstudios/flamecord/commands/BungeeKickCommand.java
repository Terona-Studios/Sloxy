package dev._2lstudios.flamecord.commands;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.configuration.MessagesConfiguration;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

public class BungeeKickCommand extends Command {
   public BungeeKickCommand() {
      super("bkick");
   }

   @Override
   public void execute(CommandSender sender, String[] args) {
      FlameCord flameCord = FlameCord.getInstance();
      MessagesConfiguration messagesConfiguration = flameCord.getMessagesConfiguration();
      if (!sender.hasPermission("flamecord.bkick")) {
         sender.sendMessage(TextComponent.fromLegacyText(messagesConfiguration.getTranslation("flamecord_bkick_nopermission")));
      } else if (args.length <= 0) {
         sender.sendMessage(TextComponent.fromLegacyText(messagesConfiguration.getTranslation("flamecord_bkick_usage")));
      } else {
         String name = args[0];
         ProxiedPlayer player = ProxyServer.getInstance().getPlayer(name);
         if (player != null && player.isConnected()) {
            String reason = null;
            if (args.length > 1) {
               StringBuilder result = new StringBuilder();

               for (int i = 1; i < args.length; i++) {
                  result.append(args[i]).append(" ");
               }

               reason = result.toString().trim();
            }

            player.disconnect(
               reason == null
                  ? ChatColor.translateAlternateColorCodes('&', FlameCord.getInstance().getMessagesConfiguration().getTranslation("flamecord_bkick_default"))
                  : ChatColor.RED + ChatColor.translateAlternateColorCodes('&', reason)
            );
            sender.sendMessage(
               ChatColor.translateAlternateColorCodes('&', FlameCord.getInstance().getMessagesConfiguration().getTranslation("flamecord_bkick", name))
            );
         } else {
            sender.sendMessage(
               ChatColor.translateAlternateColorCodes('&', FlameCord.getInstance().getMessagesConfiguration().getTranslation("flamecord_bkick_notfound"))
            );
         }
      }
   }
}
