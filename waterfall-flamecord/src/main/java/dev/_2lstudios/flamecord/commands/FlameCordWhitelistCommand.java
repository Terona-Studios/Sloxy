package dev._2lstudios.flamecord.commands;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.configuration.MessagesConfiguration;
import java.util.regex.Pattern;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;

public class FlameCordWhitelistCommand {
   private final Pattern IP_PATTERN = Pattern.compile("^([0-9]{1,3}\\.){3}[0-9]{1,3}$");
   private final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,16}$");

   public void execute(CommandSender sender, String[] args) {
      FlameCord flameCord = FlameCord.getInstance();
      MessagesConfiguration messages = flameCord.getMessagesConfiguration();
      if (args.length < 3) {
         sender.sendMessage(TextComponent.fromLegacyText(ChatColor.RED + "Usage: /sloxy whitelist <add|remove> <ip|name>"));
      } else {
         String action = args[1].toLowerCase();
         String target = args[2];
         boolean isIP = this.IP_PATTERN.matcher(target).matches();
         boolean isName = this.NAME_PATTERN.matcher(target).matches();
         if (!isIP && !isName) {
            sender.sendMessage(TextComponent.fromLegacyText(ChatColor.RED + "Invalid format! Use a valid IP address or Minecraft nickname."));
         } else {
            if (action.equals("add")) {
               flameCord.getUserWhitelistManager().add(target);
               sender.sendMessage(
                  TextComponent.fromLegacyText(
                     ChatColor.GREEN + "Successfully added " + ChatColor.WHITE + target + ChatColor.GREEN + " to the persistent user whitelist."
                  )
               );
            } else if (action.equals("remove")) {
               flameCord.getUserWhitelistManager().remove(target);
               sender.sendMessage(
                  TextComponent.fromLegacyText(
                     ChatColor.YELLOW + "Successfully removed " + ChatColor.WHITE + target + ChatColor.YELLOW + " from the persistent user whitelist."
                  )
               );
            } else {
               sender.sendMessage(TextComponent.fromLegacyText(ChatColor.RED + "Usage: /sloxy whitelist <add|remove> <ip|name>"));
            }
         }
      }
   }
}
