package dev._2lstudios.flamecord.configuration;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;

public class MessagesConfiguration extends FlameConfig {
   private static final String LOG_PREFIX = ChatColor.DARK_PURPLE + "[" + ChatColor.AQUA + "Sloxy" + ChatColor.DARK_PURPLE + "] " + ChatColor.RESET;
   private final Logger logger;
   private final Map<String, String> messages = new HashMap<>();

   public MessagesConfiguration(Logger logger, ConfigurationProvider configurationProvider) {
      this.logger = logger;
      Configuration legacyConfiguration = this.load(SloxyPaths.LEGACY_MESSAGES);
      Configuration configuration = this.load(SloxyPaths.MESSAGES);
      this.migrateIfUnexistant("flamecord_reload", "&aAll files had been successfully reloaded!", configuration, legacyConfiguration, "flamecord_reload");
      this.migrateIfUnexistant(
         "flamecord_help",
         "&5&lSloxy &bCommands\n&8&m------------------------------\n&b/sloxy help &7- Shows this message\n&b/sloxy reload &7- Reloads Sloxy files\n&b/sloxy firewall <add/remove> <ip> &7- Manage firewall IPs\n&b/sloxy accounts <add/remove/clear> <ip|name> &7- Manage player accounts\n&b/sloxy lockdown &7- Check lockdown status\n&b/bplugins &7- Show the plugin list\n&b/bip <player> &7- Show player IP information\n&b/bkick <player> &7- Kick a player from the proxy\n&8&m------------------------------",
         configuration,
         legacyConfiguration,
         "flamecord_help"
      );
      this.migrateIfUnexistant("flamecord_nopermission", "&cYou don't have permission to do this!", configuration, legacyConfiguration, "flamecord_nopermission");
      this.migrateIfUnexistant("alert", "&8[&4Alert&8]&r ", configuration, legacyConfiguration, "alert");
      this.migrateIfUnexistant("already_connected", "&cYou are already connected to this server!", configuration, legacyConfiguration, "already_connected");
      this.migrateIfUnexistant("already_connected_proxy", "&cYou are already connected to this proxy!", configuration, legacyConfiguration, "already_connected_proxy");
      this.migrateIfUnexistant("already_connecting", "&cAlready connecting to this server!", configuration, legacyConfiguration, "already_connecting");
      this.migrateIfUnexistant("command_list", "&a[{0}] &e({1}): &r{2}", configuration, legacyConfiguration, "command_list");
      this.migrateIfUnexistant("connect_kick", "&cKicked whilst connecting to {0}: {1}", configuration, legacyConfiguration, "connect_kick");
      this.migrateIfUnexistant("current_server", "&6You are currently connected to {0}.", configuration, legacyConfiguration, "current_server");
      this.migrateIfUnexistant("fallback_kick", "&cCould not connect to a default or fallback server, please try again later: {0}", configuration, legacyConfiguration, "fallback_kick");
      this.migrateIfUnexistant("fallback_lobby", "&cCould not connect to target server, you have been moved to a fallback server.", configuration, legacyConfiguration, "fallback_lobby");
      this.migrateIfUnexistant("lost_connection", "[Proxy] Lost connection to server.", configuration, legacyConfiguration, "lost_connection");
      this.migrateIfUnexistant("mojang_fail", "Error occurred while contacting login servers, are they down?", configuration, legacyConfiguration, "mojang_fail");
      this.migrateIfUnexistant("no_permission", "&cYou do not have permission to execute this command!", configuration, legacyConfiguration, "no_permission");
      this.migrateIfUnexistant("no_server", "&cThe specified server does not exist.", configuration, legacyConfiguration, "no_server");
      this.migrateIfUnexistant("no_server_permission", "&cYou don't have permission to access this server.", configuration, legacyConfiguration, "no_server_permission");
      this.migrateIfUnexistant("outdated_client", "Outdated client! Please use {0}", configuration, legacyConfiguration, "outdated_client");
      this.migrateIfUnexistant("outdated_server", "Outdated server! I'm still on {0}", configuration, legacyConfiguration, "outdated_server");
      this.migrateIfUnexistant("proxy_full", "Server is full!", configuration, legacyConfiguration, "proxy_full");
      this.migrateIfUnexistant("restart", "[Proxy] Proxy restarting.", configuration, legacyConfiguration, "restart");
      this.migrateIfUnexistant("server_list", "&6You may connect to the following servers at this time: ", configuration, legacyConfiguration, "server_list");
      this.migrateIfUnexistant("server_went_down", "&cThe server you were previously on went down, you have been connected to a fallback server", configuration, legacyConfiguration, "server_went_down");
      this.migrateIfUnexistant("total_players", "Total players online: {0}", configuration, legacyConfiguration, "total_players");
      this.migrateIfUnexistant("name_invalid", "Username contains invalid characters.", configuration, legacyConfiguration, "name_invalid");
      this.migrateIfUnexistant("ping_cannot_connect", "&c[Bungee] Can't connect to server.", configuration, legacyConfiguration, "ping_cannot_connect");
      this.migrateIfUnexistant("offline_mode_player", "Not authenticated with Minecraft.net", configuration, legacyConfiguration, "offline_mode_player");
      this.migrateIfUnexistant("secure_profile_required", "A secure profile is required to join this server.", configuration, legacyConfiguration, "secure_profile_required");
      this.migrateIfUnexistant("secure_profile_expired", "Secure profile expired.", configuration, legacyConfiguration, "secure_profile_expired");
      this.migrateIfUnexistant("secure_profile_invalid", "Secure profile invalid.", configuration, legacyConfiguration, "secure_profile_invalid");
      this.migrateIfUnexistant("message_needed", "&cYou must supply a message.", configuration, legacyConfiguration, "message_needed");
      this.migrateIfUnexistant("error_occurred_player", "&cAn error occurred while parsing your message. (Hover for details)", configuration, legacyConfiguration, "error_occurred_player");
      this.migrateIfUnexistant("error_occurred_console", "&cAn error occurred while parsing your message: {0}", configuration, legacyConfiguration, "error_occurred_console");
      this.migrateIfUnexistant("server_command_hover_players", "{0} players", configuration, legacyConfiguration, "server_command_hover_players");
      this.migrateIfUnexistant("click_to_connect", "Click to connect to the server", configuration, legacyConfiguration, "click_to_connect");
      this.migrateIfUnexistant("username_needed", "&cPlease follow this command by a user name.", configuration, legacyConfiguration, "username_needed");
      this.migrateIfUnexistant("user_not_online", "&cThat user is not online.", configuration, legacyConfiguration, "user_not_online");
      this.migrateIfUnexistant("user_online_at", "&a{0} &ris online at {1}", configuration, legacyConfiguration, "user_online_at");
      this.migrateIfUnexistant("send_cmd_usage", "&cNot enough arguments, usage: /send <server|player|all|current> <target>", configuration, legacyConfiguration, "send_cmd_usage");
      this.migrateIfUnexistant("player_only", "&cOnly in game players can use this command", configuration, legacyConfiguration, "player_only");
      this.migrateIfUnexistant("you_got_summoned", "&6Summoned to {0} by {1}", configuration, legacyConfiguration, "you_got_summoned");
      this.migrateIfUnexistant("command_perms_groups", "&6You have the following groups: {0}", configuration, legacyConfiguration, "command_perms_groups");
      this.migrateIfUnexistant("command_perms_permission", "&9- {0}", configuration, legacyConfiguration, "command_perms_permission");
      this.migrateIfUnexistant("command_ip", "&9IP of {0} is {1}", configuration, legacyConfiguration, "command_ip");
      this.migrateIfUnexistant("illegal_chat_characters", "&cIllegal characters in chat ({0})", configuration, legacyConfiguration, "illegal_chat_characters");
      this.migrateIfUnexistant("antibot_latency", "&c&lSloxy\n\n&c¡Your ping is too high! ({0}ms)", configuration, legacyConfiguration, "antibot_latency");
      this.migrateIfUnexistant("antibot_accounts", "&c&lSloxy\n\n&c¡You have too many accounts! ({0})", configuration, legacyConfiguration, "antibot_accounts");
      this.migrateIfUnexistant("antibot_fastchat", "&c&lSloxy\n\n&c¡You are chatting too fast!", configuration, legacyConfiguration, "antibot_fastchat");
      this.migrateIfUnexistant("antibot_fastchat_cancel", "&c¡You are repeating chats too fast! Please &lSTOP!!!&r", configuration, legacyConfiguration, "antibot_fastchat_cancel");
      this.migrateIfUnexistant("antibot_firewall", "&c&lSloxy\n\n&c¡You are blacklisted from this server!", configuration, legacyConfiguration, "antibot_firewall");
      this.migrateIfUnexistant("antibot_nickname", "&c&lSloxy\n\n&c¡Your nickname was detected as bot! ({0})", configuration, legacyConfiguration, "antibot_nickname");
      this.migrateIfUnexistant("antibot_password", "&c&lSloxy\n\n&c¡Use another password! ({0})", configuration, legacyConfiguration, "antibot_password");
      this.migrateIfUnexistant("antibot_ratelimit", "&c&lSloxy\n\n&c¡You are connecting too fast! ({0})", configuration, legacyConfiguration, "antibot_ratelimit");
      this.migrateIfUnexistant("antibot_reconnect_reconnect", "&cReconnect &b{0}&c more times", configuration, legacyConfiguration, "antibot_reconnect_reconnect");
      this.migrateIfUnexistant("antibot_reconnect_ping", "&cRefresh server list &b{0}&c more times", configuration, legacyConfiguration, "antibot_reconnect_ping");
      this.migrateIfUnexistant("antibot_reconnect_message", "&c&lSloxy\n\n{0}\n{1}\n\n&c(Do it slowly)", configuration, legacyConfiguration, "antibot_reconnect_message");
      this.migrateIfUnexistant("antibot_country", "&c&lSloxy\n\n&c¡Your country {0} is blacklisted!", configuration, legacyConfiguration, "antibot_country");
      this.migrateIfUnexistant("antibot_proxy", "&c&lSloxy\n\n&c¡You are using a Proxy/VPN!", configuration, legacyConfiguration, "antibot_proxy");
      this.migrateIfUnexistant("antibot_lockdown", "&c&lSloxy\n\n&cServer locked. ¡Wait a minute to join!", configuration, legacyConfiguration, "antibot_lockdown");
      this.migrateIfUnexistant("antibot_stats", "&c&lSloxy Antibot Stats\n &7■ Total Pings: &a{0}\n &7■ Total Connections: &b{1}\n\n &7■ Current Pings: &a{2}/s\n &7■ Current Connections: &b{3}/s\n\n &7■ Total Firewalled: &b{4}\n &7■ Current Firewalled: &b{5}/s", configuration, legacyConfiguration, "antibot_stats");
      this.migrateIfUnexistant("antibot_stats_actionbar", "&ePings: &f{0}/s &7- &eConnections: &f{1}/s&7 - &eFirewalled:&f {2}", configuration, legacyConfiguration, "antibot_stats_actionbar");
      this.migrateIfUnexistant("antibot_limbo_check_in_progress", "&eChecking...", configuration, legacyConfiguration, "antibot_limbo_check_in_progress");
      this.migrateIfUnexistant("antibot_limbo_check_completed", "&aPassed!", configuration, legacyConfiguration, "antibot_limbo_check_completed");
      this.migrateIfUnexistant("antibot_limbo_enter_captcha", "&cNeed Captcha", configuration, legacyConfiguration, "antibot_limbo_enter_captcha");
      this.migrateIfUnexistant("antibot_limbo_wrong_captcha", "&cWrong captcha", configuration, legacyConfiguration, "antibot_limbo_wrong_captcha");
      this.migrateIfUnexistant("antibot_limbo_wait_verification", "&eVerification in progress...", configuration, legacyConfiguration, "antibot_limbo_wait_verification");
      this.migrateIfUnexistant("antibot_limbo_enter_number", "&cPlease write the captcha number", configuration, legacyConfiguration, "antibot_limbo_enter_number");
      this.migrateIfUnexistant("antibot_limbo_verification_passed", "&aVerified!", configuration, legacyConfiguration, "antibot_limbo_verification_passed");
      this.migrateIfUnexistant("antibot_limbo_kick", "&c&lSloxy\n\n&c¡You failed the limbo check!", configuration, legacyConfiguration, "antibot_limbo_kick");
      this.migrateIfUnexistant("antibot_limbo_high_latency", "&c&lSloxy\n\n&c¡You failed the limbo check! (Latency)", configuration, legacyConfiguration, "antibot_limbo_high_latency");
      this.migrateIfUnexistant("antibot_limbo_too_big_packet", "&c&lSloxy\n\n&c¡You failed the limbo check! (Big Packet)", configuration, legacyConfiguration, "antibot_limbo_too_big_packet");
      this.migrateIfUnexistant("antibot_limbo_requires_ping", "&eRefresh the server list", configuration, legacyConfiguration, "antibot_limbo_requires_ping");
      this.migrateIfUnexistant("antibot_limbo_too_many_checks", "&cToo many checks. Wait 1 minute.", configuration, legacyConfiguration, "antibot_limbo_too_many_checks");
      this.migrateIfUnexistant("antibot_notify_blocked_single", "&5[&bSloxy&5] &cBlocked: &f{0}", configuration, legacyConfiguration, "antibot_notify_blocked_single");
      this.migrateIfUnexistant("antibot_notify_blocked_multiple", "&5[&bSloxy&5] &cBlocked: &f{0} players", configuration, legacyConfiguration, "antibot_notify_blocked_multiple");
      this.migrateIfUnexistant("flamecord_firewall_help", "&c/sloxy firewall <add/remove> <ip>", configuration, legacyConfiguration, "flamecord_firewall_help");
      this.migrateIfUnexistant("flamecord_firewall_add", "&cThe ip {0} was added to the firewall!", configuration, legacyConfiguration, "flamecord_firewall_add");
      this.migrateIfUnexistant("flamecord_firewall_remove", "&cThe ip {0} was removed from the firewall!", configuration, legacyConfiguration, "flamecord_firewall_remove");
      this.migrateIfUnexistant("flamecord_accounts_help", "&9Usage: /accounts &e<add/remove> <ip> <name>", configuration, legacyConfiguration, "flamecord_accounts_help");
      this.migrateIfUnexistant("flamecord_accounts_add", "&aNickname &e{0} &ahas been added to the account with IP &e{1}.", configuration, legacyConfiguration, "flamecord_accounts_add");
      this.migrateIfUnexistant("flamecord_accounts_remove", "&aNickname &e{0} &ahas been removed from the account with IP &e{1}.", configuration, legacyConfiguration, "flamecord_accounts_remove");
      this.migrateIfUnexistant("flamecord_accounts_clear", "&aAll nicknames have been cleared from the account with IP &e{0}.", configuration, legacyConfiguration, "flamecord_accounts_clear");
      this.migrateIfUnexistant("flamecord_bplugins_nopermission", "&cYou don't have permission to do this!", configuration, legacyConfiguration, "flamecord_bplugins_nopermission");
      this.migrateIfUnexistant("flamecord_bplugins_separator", ", ", configuration, legacyConfiguration, "flamecord_bplugins_separator");
      this.migrateIfUnexistant("flamecord_bplugins_header", "&aPlugins ({0}): ", configuration, legacyConfiguration, "flamecord_bplugins_header");
      this.migrateIfUnexistant("flamecord_bip_nopermission", "&cYou don't have permission to do this!", configuration, legacyConfiguration, "flamecord_bip_nopermission");
      this.migrateIfUnexistant("flamecord_bip_offline", "&cThe player is not online!", configuration, legacyConfiguration, "flamecord_bip_offline");
      this.migrateIfUnexistant("flamecord_bip_usage", "&c/bip <player>", configuration, legacyConfiguration, "flamecord_bip_usage");
      this.migrateIfUnexistant("flamecord_bip", "&aInformation about {0}&a:\n&aUUID: &b{1}\n&aIP: &b{2}\n&aPing: &b{3}ms\n&aLocale: &b{4}\n&aView Distance: &b{5}\n&aCurrent Server: &b{6}", configuration, legacyConfiguration, "flamecord_bip");
      this.migrateIfUnexistant("flamecord_bkick_nopermission", "&cYou don't have permission to use this command!", configuration, legacyConfiguration, "flamecord_bkick_nopermission");
      this.migrateIfUnexistant("flamecord_bkick_default", "&cYou have been kicked from the server.", configuration, legacyConfiguration, "flamecord_bkick_default");
      this.migrateIfUnexistant("flamecord_bkick_notfound", "&cPlayer not found or is not currently connected.", configuration, legacyConfiguration, "flamecord_bkick_notfound");
      this.migrateIfUnexistant("flamecord_bkick_usage", "&cUsage: /bkick <player> [reason]", configuration, legacyConfiguration, "flamecord_bkick_usage");
      this.migrateIfUnexistant("flamecord_bkick", "&c{0} has been kicked from the server.", configuration, legacyConfiguration, "flamecord_bkick");
      this.migrateIfUnexistant("command_list_format", "&aServers:&r", configuration, legacyConfiguration, "command_list_format");
      this.migrateIfUnexistant("flamecord_lobby_not_from_console", "&cThis command cannot be used from the console.", configuration, legacyConfiguration, "flamecord_lobby_not_from_console");
      this.migrateIfUnexistant("flamecord_lobby_command_disabled", "&cThe lobby command is disabled.", configuration, legacyConfiguration, "flamecord_lobby_command_disabled");
      this.migrateIfUnexistant("flamecord_lobby_balancer_disabled", "&cBalancer is currently disabled.", configuration, legacyConfiguration, "flamecord_lobby_balancer_disabled");
      this.migrateIfUnexistant("flamecord_lobby_no_fallback_configured", "&cThere is no fallback server configured.", configuration, legacyConfiguration, "flamecord_lobby_no_fallback_configured");
      this.migrateIfUnexistant("flamecord_lobby_already_connected", "&eYou are already connected to the fallback server.", configuration, legacyConfiguration, "flamecord_lobby_already_connected");
      this.migrateIfUnexistant("flamecord_lobby_command_blacklisted", "&cYou cannot use the lobby command from this server.", configuration, legacyConfiguration, "flamecord_lobby_command_blacklisted");
      this.migrateIfUnexistant("flamecord_lobby_no_servers_available", "&cNo available servers to connect to.", configuration, legacyConfiguration, "flamecord_lobby_no_servers_available");
      this.migrateIfUnexistant("flamecord_lobby_connecting", "&aConnecting you to the best available lobby...", configuration, legacyConfiguration, "flamecord_lobby_connecting");
      this.migrateIfUnexistant("flamecord_lobby_connection_failed", "&cFailed to connect to the server. Please try again later.", configuration, legacyConfiguration, "flamecord_lobby_connection_failed");

      for (String key : configuration.getKeys()) {
         Object value = configuration.get(key);
         if (value instanceof String) {
            this.messages.put(key, ChatColor.translateAlternateColorCodes('&', (String)value));
         }
      }

      SloxyPaths.ROOT.mkdirs();
      this.save(configuration, SloxyPaths.MESSAGES);
   }

   public String getTranslation(String name, Object... args) {
      if (!this.messages.containsKey(name)) {
         this.logger
            .warning(
               LOG_PREFIX
                  + "Tried to get translation '"
                  + name
                  + "' from messages.yml file but wasn't found. Please try resetting this file or report to a developer."
            );
      }

      return MessageFormat.format(this.messages.getOrDefault(name, "<translation '" + name + "' missing>"), args);
   }
}
