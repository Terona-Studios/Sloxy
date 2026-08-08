package net.md_5.bungee.command;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;

public class CommandBungee extends Command {
   public CommandBungee() {
      super("proxy");
   }

   @Override
   public void execute(CommandSender sender, String[] args) {
      sender.sendMessage(
         TextComponent.fromLegacyText(
            ChatColor.translateAlternateColorCodes(
               '&',
               "&8&m--------------------------------\n&7Running on &5Sloxy&7, a heavily modified fork of &bFlameCord&7\n&7Modified by &6Terona Studios\n&8&m--------------------------------"
            )
         )
      );
   }
}
