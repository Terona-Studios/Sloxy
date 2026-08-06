package net.md_5.bungee.command;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;

public class CommandBungee extends Command {
   public CommandBungee() {
      super("bungee");
   }

   @Override
   public void execute(CommandSender sender, String[] args) {
      sender.sendMessage(
         TextComponent.fromLegacyText(
            ChatColor.translateAlternateColorCodes(
               '&',
               "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n&eThis server is powered by &a"
                  + ProxyServer.getInstance().getName()
                  + "&e version &c"
                  + ProxyServer.getInstance().getVersion()
                  + "&e.\n&7A heavily modified fork of &bFlameCord&7.\n&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n&7&o\"Optimized performance, enhanced security.\""
            )
         )
      );
   }
}
