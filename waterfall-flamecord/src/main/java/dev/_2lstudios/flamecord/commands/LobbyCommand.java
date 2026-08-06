package dev._2lstudios.flamecord.commands;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.balancer.Balancer;
import dev._2lstudios.flamecord.configuration.MessagesConfiguration;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

public class LobbyCommand extends Command {
   public LobbyCommand() {
      super("lobby", null, "hub");
   }

   @Override
   public void execute(CommandSender sender, String[] args) {
      FlameCord flameCord = FlameCord.getInstance();
      MessagesConfiguration messagesConfiguration = flameCord.getMessagesConfiguration();
      if (!(sender instanceof ProxiedPlayer)) {
         sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_not_from_console")));
      } else if (!Balancer.isUseLobbyCommand()) {
         sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_command_disabled")));
      } else if (!Balancer.isEnabled()) {
         sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_balancer_disabled")));
      } else if (!Balancer.isFallback()) {
         sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_no_fallback_configured")));
      } else {
         ProxiedPlayer player = (ProxiedPlayer)sender;
         ServerInfo server = player.getServer().getInfo();
         if (Balancer.isServer(server)) {
            sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_already_connected")));
         } else if (Balancer.isServerCommandBlacklisted(server)) {
            sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_command_blacklisted")));
         } else {
            ServerInfo bestServer = Balancer.getBestServer();
            if (bestServer == null) {
               sender.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_no_servers_available")));
            } else {
               try {
                  player.connect(bestServer);
                  player.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_connecting")));
               } catch (Exception var9) {
                  player.sendMessage(new TextComponent(messagesConfiguration.getTranslation("flamecord_lobby_connection_failed")));
               }
            }
         }
      }
   }
}
