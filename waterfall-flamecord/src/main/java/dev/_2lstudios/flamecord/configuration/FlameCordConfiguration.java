package dev._2lstudios.flamecord.configuration;

import dev._2lstudios.flamecord.utils.ColorUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import lombok.Generated;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;

public class FlameCordConfiguration extends FlameConfig {
   private boolean allowInvalidNames = false;
   private boolean largePayloads = false;
   private boolean optimisticExceptionsEnabled = true;
   private int optimisticExceptionsDefaultThreshold = 1;
   private int optimisticExceptionsDefaultPeriod = 60000;
   private int optimisticExceptionsClientChatAcknowledgementThreshold = 1;
   private int optimisticExceptionsClientChatAcknowledgementPeriod = 1000;
   private boolean balancerEnabled = false;
   private boolean balancerOnJoin = true;
   private boolean balancerFallback = true;
   private boolean balancerLobbyCommand = true;
   private List<String> balancerCommandBlacklist = Arrays.asList("auth");
   private List<String> balancerServers = Arrays.asList("lobby");
   private boolean antibotAccountsEnabled = true;
   private boolean antibotAccountsFirewall = true;
   private int antibotAccountsLimit = 3;
   private boolean antibotAccountsLog = true;
   private Collection<String> antibotAccountsWhitelist = Arrays.asList("Nickname");
   private boolean antibotLatencyEnabled = true;
   private boolean antibotLatencyFirewall = true;
   private int antibotLatencyLimit = 900;
   private boolean antibotLatencyLog = true;
   private boolean antibotCountryEnabled = true;
   private boolean antibotCountryFirewall = true;
   private Collection<String> antibotCountryBlacklist = Arrays.asList("CN", "HK", "RU", "IN", "TH", "ID", "DZ", "VN", "IR", "PK");
   private Collection<String> antibotCountryWhitelist = new ArrayList<>();
   private Collection<String> antibotFirewalledExceptions = Arrays.asList("BadPacketException", "QuietException", "IllegalStateConfig", "FastException");
   private boolean antibotCountryLog = true;
   private boolean antibotFastChatEnabled = true;
   private boolean antibotFastChatFirewall = true;
   private int antibotFastChatTime = 1000;
   private boolean antibotFastChatLog = true;
   private int antibotFastChatLogCooldown = 1000;
   private boolean isAntibotFastChatRepetitionEnabled = true;
   private boolean isAntibotFastChatRepetitionChat = true;
   private boolean isAntibotFastChatRepetitionFirewall = false;
   private boolean isAntibotFastChatRepetitionKick = false;
   private int antibotFastChatRepetitionThreshold = 2;
   private int antibotFastChatRepetitionLength = 16;
   private int antibotFastChatRepetitionPeriod = 5000;
   private List<String> antibotFastChatRepetitionCommands = Arrays.asList("/r", "/reg", "/register");
   private boolean antibotFirewallEnabled = true;
   private int antibotFirewallExpire = 60;
   private int compressionLevel = 6;
   private boolean antibotFirewallLog = true;
   private boolean antibotFirewallIpset = true;
   private Collection<String> antibotFirewallWhitelist = Arrays.asList("127.0.0.1");
   private boolean antibotNicknameEnabled = true;
   private boolean antibotNicknameFirewall = true;
   private Collection<String> antibotNicknameBlacklist = Arrays.asList("mcstorm", "mcdown", "mcbot", "theresa_bot", "dropbot", "kingbot");
   private boolean antibotNicknameLog = true;
   private boolean antibotPasswordEnabled = true;
   private boolean antibotPasswordFirewall = true;
   private int antibotPasswordLimit = 3;
   private boolean antibotPasswordLog = true;
   private Collection<String> antibotPasswordLoginCommands = Arrays.asList("/login ", "/l ", "/register ", "/reg ");
   private boolean antibotRatelimitEnabled = true;
   private boolean antibotRatelimitFirewall = true;
   private int antibotRatelimitConnectionsPerSecond = 3;
   private int antibotRatelimitPingsPerSecond = 8;
   private boolean antibotRatelimitLog = true;
   private Collection<String> antibotRatelimitWhitelist = Arrays.asList("127.0.0.1");
   private boolean antibotReconnectEnabled = true;
   private int antibotReconnectAttempts = 2;
   private int antibotReconnectPings = 0;
   private int antibotReconnectMaxTime = 15000;
   private int antibotReconnectMinTime = 1000;
   private boolean antibotReconnectLog = true;
   private int antibotReconnectConnectionsTrigger = 1;
   private int antibotReconnectSecondsActive = 5;
   private boolean antibotReconnectGeyserBypass = true;
   private boolean antibotReconnectWhitelist = true;
   private boolean antibotPacketsEnabled = true;
   private boolean antibotPacketsFirewall = true;
   private boolean antibotPacketsLog = true;
   private boolean antibotPacketsDebug = false;
   private double antibotPacketsVlsPerByte = 0.0017;
   private double antibotPacketsVlsPerPacket = 0.01;
   private double antibotPacketsVlsToKick = 100.0;
   private double antibotPacketsVlsToCancel = 25.0;
   private boolean antibotProxyEnabled = true;
   private boolean antibotProxyLog = true;
   private boolean antibotProxyFirewall = true;
   private boolean antibotProxyOnlineCheck = false;
   private String antibotProxyEmail = "flamecord@gmail.com";
   private Collection<String> antibotProxyWhitelist = Arrays.asList("127.0.0.1");
   private List<String> antibotProxyLists = Arrays.asList(
      "https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt",
      "https://raw.githubusercontent.com/clarketm/proxy-list/master/proxy-list-raw.txt",
      "https://raw.githubusercontent.com/scriptzteam/ProtonVPN-VPN-IPs/main/exit_ips.txt",
      "https://raw.githubusercontent.com/mmpx12/proxy-list/master/ips-list.txt",
      "https://check.torproject.org/torbulkexitlist?ip=1.1.1.1",
      "https://cinsscore.com/list/ci-badguys.txt",
      "https://lists.blocklist.de/lists/all.txt",
      "https://blocklist.greensnow.co/greensnow.txt",
      "https://raw.githubusercontent.com/firehol/blocklist-ipsets/master/stopforumspam_7d.ipset",
      "https://raw.githubusercontent.com/jetkai/proxy-list/main/online-proxies/txt/proxies.txt",
      "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/socks4.txt",
      "https://raw.githubusercontent.com/X4BNet/lists_vpn/refs/heads/main/output/vpn/ipv4.txt",
      "https://raw.githubusercontent.com/X4BNet/lists_vpn/refs/heads/main/output/datacenter/ipv4.txt",
      "https://raw.githubusercontent.com/TheSpeedX/SOCKS-List/master/http.txt",
      "https://raw.githubusercontent.com/TheSpeedX/SOCKS-List/master/socks4.txt",
      "https://raw.githubusercontent.com/TheSpeedX/SOCKS-List/master/socks5.txt",
      "https://raw.githubusercontent.com/ShiftyTR/Proxy-List/master/proxy.txt",
      "https://raw.githubusercontent.com/dpangestuw/Free-Proxy/main/allive.txt",
      "https://raw.githubusercontent.com/dpangestuw/Free-Proxy/main/http_proxies.txt",
      "https://raw.githubusercontent.com/dpangestuw/Free-Proxy/main/socks4_proxies.txt",
      "https://raw.githubusercontent.com/dpangestuw/Free-Proxy/main/socks5_proxies.txt",
      "https://raw.githubusercontent.com/officialputuid/KangProxy/main/http/http.txt",
      "https://raw.githubusercontent.com/officialputuid/KangProxy/main/https/https.txt",
      "https://raw.githubusercontent.com/officialputuid/KangProxy/main/socks4/socks4.txt",
      "https://raw.githubusercontent.com/officialputuid/KangProxy/main/socks5/socks5.txt",
      "https://vakhov.github.io/fresh-proxy-list/http.txt",
      "https://vakhov.github.io/fresh-proxy-list/https.txt",
      "https://vakhov.github.io/fresh-proxy-list/socks4.txt",
      "https://vakhov.github.io/fresh-proxy-list/socks5.txt",
      "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies.json",
      "https://raw.githubusercontent.com/Coocoobau/vpn-ip-lists/main/nordvpn-ips.txt",
      "https://raw.githubusercontent.com/Coocoobau/vpn-ip-lists/main/protonvpn-ips.txt",
      "https://raw.githubusercontent.com/Coocoobau/vpn-ip-lists/main/windscribevpn-ips.txt",
      "https://raw.githubusercontent.com/scriptzteam/ProtonVPN-VPN-IPs/main/entry_ips.txt",
      "http://az0-vpnip-public.oooninja.com/ip.txt",
      "https://www.dan.me.uk/tornodes",
      "https://raw.githubusercontent.com/avastel/proxy-bot-ips-lists/main/avastel-proxy-bot-ips-1day.txt",
      "https://raw.githubusercontent.com/avastel/proxy-bot-ips-lists/main/avastel-proxy-bot-ips-blocklist-5days.txt",
      "https://raw.githubusercontent.com/avastel/proxy-bot-ips-lists/main/avastel-proxy-bot-ips-blocklist-8days.txt"
   );
   private boolean antibotLockdownEnabled = true;
   private boolean antibotLockdownLog = true;
   private int antibotLockdownPeriodLimit = 4;
   private int antibotLockdownPeriod = 5000;
   private int antibotLockdownDuration = 5000;
   private boolean antibotLimboEnabled = true;
   private boolean antibotLimboLog = true;
   private boolean antibotLimboWhitelist = true;
   private int antibotLimboTriggerConnections = 2;
   private int antibotLimboTriggerPeriod = 5;
   private int antibotLimboTriggerSecondsActive = 5;
   private int antibotLimboDimension = 0;
   private int antibotLimboCaptchaCount = 100;
   private int antibotLimboTimeout = 30;
   private List<String> antibotLimboCaptchaFonts = Arrays.asList("SANS_SERIF", "SERIF", "MONOSPACED");
   private int antibotLimboCaptchaFontSizeMin = 45;
   private int antibotLimboCaptchaFontSizeMax = 55;
   private int antibotLimboCaptchaLengthMin = 4;
   private int antibotLimboCaptchaLengthMax = 6;
   private String antibotLimboCaptchaBackground = "WHITE";
   private int antibotLimboCaptchaForegroundMin = 50;
   private int antibotLimboCaptchaForegroundMax = 205;
   private boolean antibotLimboCaptchaLineRandomColor = true;
   private int antibotLimboCaptchaLineCount = 5;
   private boolean antibotBlockedActionbarEnabled = false;
   private boolean chainedProxySupportEnabled = false;
   private boolean chainedDownstreamProxySupportEnabled = false;
   private int tcpFastOpen = 3;
   private boolean motdEnabled = false;
   private boolean motdServerPlaceholders = false;
   private List<String> motds = Collections.singletonList(
      "&eDefault &cSloxy&e server &7(%onlineplayers%/%maxplayers%)\n&eEdit on &cflamecord.yml&7 (IridiumColorAPI HEX)"
   );
   private List<String> hexMotds;
   private boolean sampleEnabled = false;
   private List<String> samples = Collections.singletonList(
      "&eDefault &cSloxy&e server &7(%onlineplayers%/%maxplayers%)\n&eEdit on &cflamecord.yml&7 (IridiumColorAPI HEX)"
   );
   private List<String> hexSamples;
   private boolean protocolEnabled = false;
   private String protocolName = "&c&lMaintenance";
   private boolean protocolAlwaysShow = false;
   private boolean maxPlayersEnabled = false;
   private int maxPlayersAmount = 1000;
   private boolean maxPlayersOneMore = false;
   private boolean fakePlayersEnabled = false;
   private int fakePlayersAmount = 3;
   private String fakePlayersMode = "DIVISION";
   private boolean loggerInitialhandler = false;
   private boolean loggerExceptions = false;
   private boolean loggerDump = false;
   private boolean loggerHaProxy = false;
   private boolean loggerDetailedConnection = true;
   private boolean maintenanceEnabled = false;
   private String maintenanceProtocol = "&c&lMaintenance";
   private String maintenanceMotd = "&c&lMaintenance\n&cCome back later!";
   private List<String> maintenanceSample = Arrays.asList("&c&lMaintenance", "&cCome back later!");
   private String maintenanceKick = "&c&lMaintenance\n\n&cCome back later!";
   private List<String> maintenanceWhitelist = Arrays.asList("");
   private String icon = "default.png";

   public void loadAntibot(Configuration config, Configuration legacyConfig, Collection<String> whitelistedAddresses) {
      this.antibotBlockedActionbarEnabled = this.migrateIfUnexistant(
         "antibot.notifications.blocked-actionbar.enabled", this.antibotBlockedActionbarEnabled, config, legacyConfig, "antibot.notifications.blocked-actionbar.enabled"
      );
      this.antibotLatencyEnabled = this.migrateIfUnexistant("antibot.latency.enabled", this.antibotLatencyEnabled, config, legacyConfig, "antibot.latency.enabled");
      this.antibotLatencyFirewall = this.migrateIfUnexistant("antibot.latency.firewall", this.antibotLatencyFirewall, config, legacyConfig, "antibot.latency.firewall");
      this.antibotLatencyLimit = this.migrateIfUnexistant("antibot.latency.limit", this.antibotLatencyLimit, config, legacyConfig, "antibot.latency.limit");
      this.antibotLatencyLog = this.migrateIfUnexistant("antibot.latency.log", this.antibotLatencyLog, config, legacyConfig, "antibot.latency.log");
      this.antibotAccountsEnabled = this.migrateIfUnexistant("antibot.accounts.enabled", this.antibotAccountsEnabled, config, legacyConfig, "antibot.accounts.enabled");
      this.antibotAccountsFirewall = this.migrateIfUnexistant("antibot.accounts.firewall", this.antibotAccountsFirewall, config, legacyConfig, "antibot.accounts.firewall");
      this.antibotAccountsLimit = this.migrateIfUnexistant("antibot.accounts.limit", this.antibotAccountsLimit, config, legacyConfig, "antibot.accounts.limit");
      this.antibotAccountsLog = this.migrateIfUnexistant("antibot.accounts.log", this.antibotAccountsLog, config, legacyConfig, "antibot.accounts.log");
      this.antibotAccountsWhitelist = this.migrateIfUnexistant("antibot.accounts.whitelist", this.antibotAccountsWhitelist, config, legacyConfig, "antibot.accounts.whitelist");
      this.antibotCountryEnabled = this.migrateIfUnexistant("antibot.country.enabled", this.antibotCountryEnabled, config, legacyConfig, "antibot.country.enabled");
      this.antibotCountryFirewall = this.migrateIfUnexistant("antibot.country.firewall", this.antibotCountryFirewall, config, legacyConfig, "antibot.country.firewall");
      this.antibotCountryBlacklist = this.migrateIfUnexistant("antibot.country.blacklist", this.antibotCountryBlacklist, config, legacyConfig, "antibot.country.blacklist");
      this.antibotCountryWhitelist = this.migrateIfUnexistant("antibot.country.whitelist", this.antibotCountryWhitelist, config, legacyConfig, "antibot.country.whitelist");
      this.antibotCountryLog = this.migrateIfUnexistant("antibot.country.log", this.antibotCountryLog, config, legacyConfig, "antibot.country.log");
      this.antibotFastChatEnabled = this.migrateIfUnexistant("antibot.fastchat.enabled", this.antibotFastChatEnabled, config, legacyConfig, "antibot.fastchat.enabled");
      this.antibotFastChatFirewall = this.migrateIfUnexistant("antibot.fastchat.firewall", this.antibotFastChatFirewall, config, legacyConfig, "antibot.fastchat.firewall");
      this.antibotFastChatTime = this.migrateIfUnexistant("antibot.fastchat.time", this.antibotFastChatTime, config, legacyConfig, "antibot.fastchat.time");
      this.antibotFastChatLog = this.migrateIfUnexistant("antibot.fastchat.log", this.antibotFastChatLog, config, legacyConfig, "antibot.fastchat.log");
      this.antibotFastChatLogCooldown = this.migrateIfUnexistant("antibot.fastchat.log_cooldown", this.antibotFastChatLogCooldown, config, legacyConfig, "antibot.fastchat.log_cooldown");
      this.isAntibotFastChatRepetitionEnabled = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.enabled", this.isAntibotFastChatRepetitionEnabled, config, legacyConfig, "antibot.fastchat.repetition.enabled"
      );
      this.isAntibotFastChatRepetitionChat = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.chat", this.isAntibotFastChatRepetitionChat, config, legacyConfig, "antibot.fastchat.repetition.chat"
      );
      this.antibotFastChatRepetitionThreshold = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.threshold", this.antibotFastChatRepetitionThreshold, config, legacyConfig, "antibot.fastchat.repetition.threshold"
      );
      this.antibotFastChatRepetitionLength = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.length", this.antibotFastChatRepetitionLength, config, legacyConfig, "antibot.fastchat.repetition.length"
      );
      this.antibotFastChatRepetitionPeriod = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.period", this.antibotFastChatRepetitionPeriod, config, legacyConfig, "antibot.fastchat.repetition.period"
      );
      this.antibotFastChatRepetitionCommands = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.commands", this.antibotFastChatRepetitionCommands, config, legacyConfig, "antibot.fastchat.repetition.commands"
      );
      this.isAntibotFastChatRepetitionFirewall = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.firewall", this.isAntibotFastChatRepetitionFirewall, config, legacyConfig, "antibot.fastchat.repetition.firewall"
      );
      this.isAntibotFastChatRepetitionKick = this.migrateIfUnexistant(
         "antibot.fastchat.repetition.kick", this.isAntibotFastChatRepetitionKick, config, legacyConfig, "antibot.fastchat.repetition.kick"
      );
      this.antibotFirewallEnabled = this.migrateIfUnexistant("antibot.firewall.enabled", this.antibotFirewallEnabled, config, legacyConfig, "antibot.firewall.enabled");
      this.antibotFirewalledExceptions = this.migrateIfUnexistant(
         "antibot.firewall.exceptions", this.antibotFirewalledExceptions, config, legacyConfig, "antibot.firewall.exceptions"
      );
      this.antibotFirewallExpire = this.migrateIfUnexistant("antibot.firewall.time", this.antibotFirewallExpire, config, legacyConfig, "antibot.firewall.time");
      this.antibotFirewallLog = this.migrateIfUnexistant("antibot.firewall.log", this.antibotFirewallLog, config, legacyConfig, "antibot.firewall.log");
      this.antibotFirewallWhitelist = new HashSet<>(
         this.migrateIfUnexistant("antibot.firewall.whitelist", this.antibotFirewallWhitelist, config, legacyConfig, "antibot.firewall.whitelist")
      );
      this.antibotFirewallIpset = this.migrateIfUnexistant("antibot.firewall.ipset", this.antibotFirewallIpset, config, legacyConfig, "antibot.firewall.ipset");
      this.antibotFirewallWhitelist.addAll(whitelistedAddresses);
      this.antibotNicknameEnabled = this.migrateIfUnexistant("antibot.nickname.enabled", this.antibotNicknameEnabled, config, legacyConfig, "antibot.nickname.enabled");
      this.antibotNicknameFirewall = this.migrateIfUnexistant("antibot.nickname.firewall", this.antibotNicknameFirewall, config, legacyConfig, "antibot.nickname.firewall");
      this.antibotNicknameBlacklist = this.migrateIfUnexistant("antibot.nickname.blacklist", this.antibotNicknameBlacklist, config, legacyConfig, "antibot.nickname.blacklist");
      this.antibotNicknameLog = this.migrateIfUnexistant("antibot.nickname.log", this.antibotNicknameLog, config, legacyConfig, "antibot.nickname.log");
      this.antibotPasswordEnabled = this.migrateIfUnexistant("antibot.password.enabled", this.antibotPasswordEnabled, config, legacyConfig, "antibot.password.enabled");
      this.antibotPasswordFirewall = this.migrateIfUnexistant("antibot.password.firewall", this.antibotPasswordFirewall, config, legacyConfig, "antibot.password.firewall");
      this.antibotPasswordLimit = this.migrateIfUnexistant("antibot.password.limit", this.antibotPasswordLimit, config, legacyConfig, "antibot.password.limit");
      this.antibotPasswordLoginCommands = this.migrateIfUnexistant(
         "antibot.password.login-commands", this.antibotPasswordLoginCommands, config, legacyConfig, "antibot.password.login-commands"
      );
      this.antibotPasswordLog = this.migrateIfUnexistant("antibot.password.log", this.antibotPasswordLog, config, legacyConfig, "antibot.password.log");
      this.antibotRatelimitEnabled = this.migrateIfUnexistant("antibot.ratelimit.enabled", this.antibotRatelimitEnabled, config, legacyConfig, "antibot.ratelimit.enabled");
      this.antibotRatelimitFirewall = this.migrateIfUnexistant("antibot.ratelimit.firewall", this.antibotRatelimitFirewall, config, legacyConfig, "antibot.ratelimit.firewall");
      this.antibotRatelimitConnectionsPerSecond = this.migrateIfUnexistant(
         "antibot.ratelimit.connections-per-second", this.antibotRatelimitConnectionsPerSecond, config, legacyConfig, "antibot.ratelimit.connections-per-second"
      );
      this.antibotRatelimitPingsPerSecond = this.migrateIfUnexistant(
         "antibot.ratelimit.pings-per-second", this.antibotRatelimitPingsPerSecond, config, legacyConfig, "antibot.ratelimit.pings-per-second"
      );
      this.antibotRatelimitLog = this.migrateIfUnexistant("antibot.ratelimit.log", this.antibotRatelimitLog, config, legacyConfig, "antibot.ratelimit.log");
      this.antibotRatelimitWhitelist = new HashSet<>(
         this.migrateIfUnexistant("antibot.ratelimit.whitelist", this.antibotRatelimitWhitelist, config, legacyConfig, "antibot.ratelimit.whitelist")
      );
      this.antibotReconnectEnabled = this.migrateIfUnexistant("antibot.reconnect.enabled", this.antibotReconnectEnabled, config, legacyConfig, "antibot.reconnect.enabled");
      this.antibotReconnectAttempts = this.migrateIfUnexistant("antibot.reconnect.attempts", this.antibotReconnectAttempts, config, legacyConfig, "antibot.reconnect.attempts");
      this.antibotReconnectPings = this.migrateIfUnexistant("antibot.reconnect.ping-attempts", this.antibotReconnectPings, config, legacyConfig, "antibot.reconnect.ping-attempts");
      this.antibotReconnectMaxTime = this.migrateIfUnexistant("antibot.reconnect.max-time", this.antibotReconnectMaxTime, config, legacyConfig, "antibot.reconnect.max-time");
      this.antibotReconnectMinTime = this.migrateIfUnexistant("antibot.reconnect.min-time", this.antibotReconnectMinTime, config, legacyConfig, "antibot.reconnect.min-time");
      this.antibotReconnectLog = this.migrateIfUnexistant("antibot.reconnect.log", this.antibotReconnectLog, config, legacyConfig, "antibot.reconnect.log");
      this.antibotReconnectConnectionsTrigger = this.migrateIfUnexistant(
         "antibot.reconnect.connections-trigger", this.antibotReconnectConnectionsTrigger, config, legacyConfig, "antibot.reconnect.connections-trigger"
      );
      this.antibotReconnectSecondsActive = this.migrateIfUnexistant(
         "antibot.reconnect.seconds-active", this.antibotReconnectSecondsActive, config, legacyConfig, "antibot.reconnect.seconds-active"
      );
      this.antibotReconnectGeyserBypass = this.migrateIfUnexistant(
         "antibot.reconnect.geyser-bypass", this.antibotReconnectGeyserBypass, config, legacyConfig, "antibot.reconnect.geyser-bypass"
      );
      this.antibotReconnectWhitelist = this.migrateIfUnexistant("antibot.reconnect.whitelist", this.antibotReconnectWhitelist, config, legacyConfig, "antibot.reconnect.whitelist");
      this.antibotPacketsEnabled = this.migrateIfUnexistant("antibot.packets.enabled", this.antibotPacketsEnabled, config, legacyConfig, "antibot.packets.enabled");
      this.antibotPacketsFirewall = this.migrateIfUnexistant("antibot.packets.firewall", this.antibotPacketsFirewall, config, legacyConfig, "antibot.packets.firewall");
      this.antibotPacketsLog = this.migrateIfUnexistant("antibot.packets.log", this.antibotPacketsLog, config, legacyConfig, "antibot.packets.log");
      this.antibotPacketsDebug = this.migrateIfUnexistant("antibot.packets.debug", this.antibotPacketsDebug, config, legacyConfig, "antibot.packets.debug");
      this.antibotPacketsVlsPerByte = this.migrateIfUnexistant("antibot.packets.vls-per-byte", this.antibotPacketsVlsPerByte, config, legacyConfig, "antibot.packets.vls-per-byte");
      this.antibotPacketsVlsPerPacket = this.migrateIfUnexistant(
         "antibot.packets.vls-per-packet", this.antibotPacketsVlsPerPacket, config, legacyConfig, "antibot.packets.vls-per-packet"
      );
      this.antibotPacketsVlsToKick = this.migrateIfUnexistant("antibot.packets.vls-to-kick", this.antibotPacketsVlsToKick, config, legacyConfig, "antibot.packets.vls-to-kick");
      this.antibotPacketsVlsToCancel = this.migrateIfUnexistant("antibot.packets.vls-to-cancel", this.antibotPacketsVlsToCancel, config, legacyConfig, "antibot.packets.vls-to-cancel");
      this.antibotProxyEnabled = this.migrateIfUnexistant("antibot.proxy.enabled", this.antibotProxyEnabled, config, legacyConfig, "antibot.proxy.enabled");
      this.antibotProxyLog = this.migrateIfUnexistant("antibot.proxy.log", this.antibotProxyLog, config, legacyConfig, "antibot.proxy.log");
      this.antibotProxyFirewall = this.migrateIfUnexistant("antibot.proxy.firewall", this.antibotProxyFirewall, config, legacyConfig, "antibot.proxy.firewall");
      this.antibotProxyOnlineCheck = this.migrateIfUnexistant("antibot.proxy.online-check", this.antibotProxyOnlineCheck, config, legacyConfig, "antibot.proxy.online-check");
      this.antibotProxyEmail = this.migrateIfUnexistant("antibot.proxy.email", this.antibotProxyEmail, config, legacyConfig, "antibot.proxy.email");
      this.antibotProxyWhitelist = this.migrateIfUnexistant("antibot.proxy.whitelist", this.antibotProxyWhitelist, config, legacyConfig, "antibot.proxy.whitelist");
      this.antibotProxyLists = this.migrateIfUnexistant("antibot.proxy.lists", this.antibotProxyLists, config, legacyConfig, "antibot.proxy.lists");
      this.antibotLockdownEnabled = this.migrateIfUnexistant("antibot.lockdown.enabled", this.antibotLockdownEnabled, config, legacyConfig, "antibot.lockdown.enabled");
      this.antibotLockdownLog = this.migrateIfUnexistant("antibot.lockdown.log", this.antibotLockdownLog, config, legacyConfig, "antibot.lockdown.log");
      this.antibotLockdownDuration = this.migrateIfUnexistant("antibot.lockdown.duration", this.antibotLockdownDuration, config, legacyConfig, "antibot.lockdown.duration");
      this.antibotLockdownPeriod = this.migrateIfUnexistant("antibot.lockdown.period", this.antibotLockdownPeriod, config, legacyConfig, "antibot.lockdown.period");
      this.antibotLockdownPeriodLimit = this.migrateIfUnexistant("antibot.lockdown.period-limit", this.antibotLockdownPeriodLimit, config, legacyConfig, "antibot.lockdown.period-limit");
      this.antibotLimboEnabled = this.migrateIfUnexistant("antibot.limbo.enabled", this.antibotLimboEnabled, config, legacyConfig, "antibot.limbo.enabled");
      this.antibotLimboLog = this.migrateIfUnexistant("antibot.limbo.log", this.antibotLimboLog, config, legacyConfig, "antibot.limbo.log");
      this.antibotLimboWhitelist = this.migrateIfUnexistant("antibot.limbo.whitelist", this.antibotLimboWhitelist, config, legacyConfig, "antibot.limbo.whitelist");
      this.antibotLimboTriggerConnections = this.migrateIfUnexistant(
         "antibot.limbo.trigger.connections", this.antibotLimboTriggerConnections, config, legacyConfig, "antibot.limbo.trigger.connections"
      );
      this.antibotLimboTriggerPeriod = this.migrateIfUnexistant("antibot.limbo.trigger.period", this.antibotLimboTriggerPeriod, config, legacyConfig, "antibot.limbo.trigger.period");
      this.antibotLimboTriggerSecondsActive = this.migrateIfUnexistant(
         "antibot.limbo.trigger.seconds-active", this.antibotLimboTriggerSecondsActive, config, legacyConfig, "antibot.limbo.trigger.seconds-active"
      );
      this.antibotLimboDimension = this.migrateIfUnexistant("antibot.limbo.dimension", this.antibotLimboDimension, config, legacyConfig, "antibot.limbo.dimension");
      this.antibotLimboCaptchaCount = this.migrateIfUnexistant("antibot.limbo.captcha-count", this.antibotLimboCaptchaCount, config, legacyConfig, "antibot.limbo.captcha-count");
      this.antibotLimboTimeout = this.migrateIfUnexistant("antibot.limbo.timeout", this.antibotLimboTimeout, config, legacyConfig, "antibot.limbo.timeout");
      this.antibotLimboCaptchaFonts = this.migrateIfUnexistant("antibot.limbo.captcha.fonts", this.antibotLimboCaptchaFonts, config, legacyConfig, "antibot.limbo.captcha.fonts");
      this.antibotLimboCaptchaFontSizeMin = this.migrateIfUnexistant(
         "antibot.limbo.captcha.font-size-min", this.antibotLimboCaptchaFontSizeMin, config, legacyConfig, "antibot.limbo.captcha.font-size-min"
      );
      this.antibotLimboCaptchaFontSizeMax = this.migrateIfUnexistant(
         "antibot.limbo.captcha.font-size-max", this.antibotLimboCaptchaFontSizeMax, config, legacyConfig, "antibot.limbo.captcha.font-size-max"
      );
      this.antibotLimboCaptchaLengthMin = this.migrateIfUnexistant(
         "antibot.limbo.captcha.length-min", this.antibotLimboCaptchaLengthMin, config, legacyConfig, "antibot.limbo.captcha.length-min"
      );
      this.antibotLimboCaptchaLengthMax = this.migrateIfUnexistant(
         "antibot.limbo.captcha.length-max", this.antibotLimboCaptchaLengthMax, config, legacyConfig, "antibot.limbo.captcha.length-max"
      );
      this.antibotLimboCaptchaBackground = this.migrateIfUnexistant(
         "antibot.limbo.captcha.background", this.antibotLimboCaptchaBackground, config, legacyConfig, "antibot.limbo.captcha.background"
      );
      this.antibotLimboCaptchaForegroundMin = this.migrateIfUnexistant(
         "antibot.limbo.captcha.foreground-min", this.antibotLimboCaptchaForegroundMin, config, legacyConfig, "antibot.limbo.captcha.foreground-min"
      );
      this.antibotLimboCaptchaForegroundMax = this.migrateIfUnexistant(
         "antibot.limbo.captcha.foreground-max", this.antibotLimboCaptchaForegroundMax, config, legacyConfig, "antibot.limbo.captcha.foreground-max"
      );
      this.antibotLimboCaptchaLineRandomColor = this.migrateIfUnexistant(
         "antibot.limbo.captcha.line-random-color", this.antibotLimboCaptchaLineRandomColor, config, legacyConfig, "antibot.limbo.captcha.line-random-color"
      );
      this.antibotLimboCaptchaLineCount = this.migrateIfUnexistant(
         "antibot.limbo.captcha.line-count", this.antibotLimboCaptchaLineCount, config, legacyConfig, "antibot.limbo.captcha.line-count"
      );
   }

   public String getMOTD(int maxPlayers, int onlinePlayers, int protocol) {
      String motd;
      if (protocol >= 735) {
         motd = this.hexMotds.get(new Random().nextInt(this.hexMotds.size()));
      } else {
         motd = this.motds.get(new Random().nextInt(this.motds.size()));
      }

      return motd.replace("%maxplayers%", String.valueOf(maxPlayers)).replace("%onlineplayers%", String.valueOf(onlinePlayers));
   }

   public String[] getSample(int maxPlayers, int onlinePlayers, int protocol) {
      String sample;
      if (protocol >= 735) {
         sample = this.hexSamples.get(new Random().nextInt(this.hexSamples.size()));
      } else {
         sample = this.samples.get(new Random().nextInt(this.samples.size()));
      }

      sample = sample.replace("%maxplayers%", String.valueOf(maxPlayers)).replace("%onlineplayers%", String.valueOf(onlinePlayers));
      return sample.split("\n");
   }

   public String getProtocolName(int maxPlayers, int onlinePlayers) {
      return this.protocolName.replace("%maxplayers%", String.valueOf(maxPlayers)).replace("%onlineplayers%", String.valueOf(onlinePlayers));
   }

   public int getFakePlayersAmount(int players) {
      String var2 = this.fakePlayersMode;
      switch (var2) {
         case "STATIC":
            return this.fakePlayersAmount;
         case "RANDOM":
            return (int)(Math.floor(Math.random() * this.fakePlayersAmount) + 1.0);
         case "DIVISION":
            return players / this.fakePlayersAmount;
         default:
            return 0;
      }
   }

   public FlameCordConfiguration(ConfigurationProvider configurationProvider, Collection<String> whitelistedAddresses) {
      Configuration legacyConfiguration = this.load(SloxyPaths.LEGACY_CONFIG);

      Configuration configuration = this.load(SloxyPaths.CONFIG);
      this.loggerInitialhandler = this.migrateIfUnexistant("logger.initialhandler", this.loggerInitialhandler, configuration, legacyConfiguration, "logger.initialhandler");
      this.loggerExceptions = this.migrateIfUnexistant("logger.exceptions", this.loggerExceptions, configuration, legacyConfiguration, "logger.exceptions");
      this.loggerDump = this.migrateIfUnexistant("logger.dump", this.loggerDump, configuration, legacyConfiguration, "logger.dump");
      this.loggerHaProxy = this.migrateIfUnexistant("logger.haproxy", this.loggerHaProxy, configuration, legacyConfiguration, "logger.haproxy");
      this.loggerDetailedConnection = this.migrateIfUnexistant(
         "logger.detailed-connect-errors", this.loggerDetailedConnection, configuration, legacyConfiguration, "logger.detailed-connect-errors"
      );
      this.tcpFastOpen = this.migrateIfUnexistant("tcp-fast-open", this.tcpFastOpen, configuration, legacyConfiguration, "tcp-fast-open");
      this.allowInvalidNames = this.migrateIfUnexistant("allow-invalid-names", this.allowInvalidNames, configuration, legacyConfiguration, "allow-invalid-names");
      this.balancerEnabled = this.migrateIfUnexistant("balancer.enabled", this.balancerEnabled, configuration, legacyConfiguration, "balancer.enabled");
      this.balancerOnJoin = this.migrateIfUnexistant("balancer.on-join", this.balancerOnJoin, configuration, legacyConfiguration, "balancer.on-join");
      this.balancerFallback = this.migrateIfUnexistant("balancer.fallback", this.balancerFallback, configuration, legacyConfiguration, "balancer.fallback");
      this.balancerLobbyCommand = this.migrateIfUnexistant("balancer.lobby-command", this.balancerLobbyCommand, configuration, legacyConfiguration, "balancer.lobby-command");
      this.balancerCommandBlacklist = this.migrateIfUnexistant(
         "balancer.command-blacklist", this.balancerCommandBlacklist, configuration, legacyConfiguration, "balancer.command-blacklist"
      );
      this.balancerServers = this.migrateIfUnexistant("balancer.servers", this.balancerServers, configuration, legacyConfiguration, "balancer.servers");
      this.chainedProxySupportEnabled = this.migrateIfUnexistant(
         "chained-proxy-support", this.chainedProxySupportEnabled, configuration, legacyConfiguration, "chained-proxy-support"
      );
      this.chainedDownstreamProxySupportEnabled = this.migrateIfUnexistant(
         "chained-proxy.support-downstream", this.chainedDownstreamProxySupportEnabled, configuration, legacyConfiguration, "chained-proxy.support-downstream"
      );
      this.largePayloads = this.migrateIfUnexistant("large-payloads", this.largePayloads, configuration, legacyConfiguration, "large-payloads");
      this.optimisticExceptionsEnabled = this.migrateIfUnexistant(
         "optimistic-exceptions.enabled", this.optimisticExceptionsEnabled, configuration, legacyConfiguration, "optimistic-exceptions.enabled"
      );
      this.optimisticExceptionsDefaultThreshold = this.migrateIfUnexistant(
         "optimistic-exceptions.default.threshold",
         this.optimisticExceptionsDefaultThreshold,
         configuration,
         legacyConfiguration,
         "optimistic-exceptions.default.threshold"
      );
      this.optimisticExceptionsDefaultPeriod = this.migrateIfUnexistant(
         "optimistic-exceptions.default.period", this.optimisticExceptionsDefaultPeriod, configuration, legacyConfiguration, "optimistic-exceptions.default.period"
      );
      this.optimisticExceptionsClientChatAcknowledgementThreshold = this.migrateIfUnexistant(
         "optimistic-exceptions.client-chat-acknowledgement.threshold",
         this.optimisticExceptionsClientChatAcknowledgementThreshold,
         configuration,
         legacyConfiguration,
         "optimistic-exceptions.client-chat-acknowledgement.threshold"
      );
      this.optimisticExceptionsClientChatAcknowledgementPeriod = this.migrateIfUnexistant(
         "optimistic-exceptions.client-chat-acknowledgement.period",
         this.optimisticExceptionsClientChatAcknowledgementPeriod,
         configuration,
         legacyConfiguration,
         "optimistic-exceptions.client-chat-acknowledgement.period"
      );
      this.maintenanceEnabled = this.migrateIfUnexistant("maintenance.enabled", this.maintenanceEnabled, configuration, legacyConfiguration, "maintenance.enabled");
      this.maintenanceProtocol = ColorUtil.hexColor(
         this.migrateIfUnexistant("maintenance.protocol", this.maintenanceProtocol, configuration, legacyConfiguration, "maintenance.protocol"), 735
      );
      this.maintenanceMotd = ColorUtil.hexColor(
         this.migrateIfUnexistant("maintenance.motd", this.maintenanceMotd, configuration, legacyConfiguration, "maintenance.motd"), 735
      );
      this.maintenanceSample = ColorUtil.hexColor(
         this.migrateIfUnexistant("maintenance.sample", this.maintenanceSample, configuration, legacyConfiguration, "maintenance.sample"), 735
      );
      this.maintenanceKick = ColorUtil.hexColor(
         this.migrateIfUnexistant("maintenance.kick", this.maintenanceKick, configuration, legacyConfiguration, "maintenance.kick"), 735
      );
      this.maintenanceWhitelist = this.migrateIfUnexistant(
         "maintenance.whitelist", this.maintenanceWhitelist, configuration, legacyConfiguration, "maintenance.whitelist"
      );
      SloxyPaths.ROOT.mkdirs();
      this.save(configuration, SloxyPaths.CONFIG);

      Configuration securityConfiguration = this.load(SloxyPaths.SECURITY);
      this.loadAntibot(securityConfiguration, legacyConfiguration, whitelistedAddresses);
      this.save(securityConfiguration, SloxyPaths.SECURITY);

      Configuration motdConfiguration = this.load(SloxyPaths.MOTD);
      this.motdEnabled = this.migrateIfUnexistant("motd.enabled", this.motdEnabled, motdConfiguration, legacyConfiguration, "custom-motd.motd.enabled");
      this.motdServerPlaceholders = this.migrateIfUnexistant(
         "motd.server-placeholders", this.motdServerPlaceholders, motdConfiguration, legacyConfiguration, "custom-motd.motd.server-placeholders"
      );
      this.hexMotds = ColorUtil.hexColor(
         new ArrayList<>(this.migrateIfUnexistant("motd.motds", this.motds, motdConfiguration, legacyConfiguration, "custom-motd.motd.motds")), 735
      );
      this.motds = ColorUtil.hexColor(
         new ArrayList<>(this.migrateIfUnexistant("motd.motds", this.motds, motdConfiguration, legacyConfiguration, "custom-motd.motd.motds")), 734
      );
      this.sampleEnabled = this.migrateIfUnexistant("sample.enabled", this.sampleEnabled, motdConfiguration, legacyConfiguration, "custom-motd.sample.enabled");
      this.hexSamples = ColorUtil.hexColor(
         new ArrayList<>(this.migrateIfUnexistant("sample.samples", this.samples, motdConfiguration, legacyConfiguration, "custom-motd.sample.samples")), 735
      );
      this.samples = ColorUtil.hexColor(
         new ArrayList<>(this.migrateIfUnexistant("sample.samples", this.samples, motdConfiguration, legacyConfiguration, "custom-motd.sample.samples")), 734
      );
      this.protocolEnabled = this.migrateIfUnexistant("protocol.enabled", this.protocolEnabled, motdConfiguration, legacyConfiguration, "custom-motd.protocol.enabled");
      this.protocolName = ColorUtil.hexColor(
         this.migrateIfUnexistant("protocol.name", this.protocolName, motdConfiguration, legacyConfiguration, "custom-motd.protocol.name"), 735
      );
      this.protocolAlwaysShow = this.migrateIfUnexistant(
         "protocol.always-show", this.protocolAlwaysShow, motdConfiguration, legacyConfiguration, "custom-motd.protocol.always-show"
      );
      this.maxPlayersEnabled = this.migrateIfUnexistant(
         "maxplayers.enabled", this.maxPlayersEnabled, motdConfiguration, legacyConfiguration, "custom-motd.maxplayers.enabled"
      );
      this.maxPlayersAmount = this.migrateIfUnexistant(
         "maxplayers.amount", this.maxPlayersAmount, motdConfiguration, legacyConfiguration, "custom-motd.maxplayers.amount"
      );
      this.maxPlayersOneMore = this.migrateIfUnexistant(
         "maxplayers.justonemore", this.maxPlayersOneMore, motdConfiguration, legacyConfiguration, "custom-motd.maxplayers.justonemore"
      );
      this.fakePlayersEnabled = this.migrateIfUnexistant(
         "fakeplayers.enabled", this.fakePlayersEnabled, motdConfiguration, legacyConfiguration, "custom-motd.fakeplayers.enabled"
      );
      this.fakePlayersAmount = this.migrateIfUnexistant(
         "fakeplayers.amount", this.fakePlayersAmount, motdConfiguration, legacyConfiguration, "custom-motd.fakeplayers.amount"
      );
      this.fakePlayersMode = this.migrateIfUnexistant("fakeplayers.mode", this.fakePlayersMode, motdConfiguration, legacyConfiguration, "custom-motd.fakeplayers.mode");
      this.icon = this.migrateIfUnexistant("icon", this.icon, motdConfiguration, legacyConfiguration, "icon");
      SloxyPaths.ICONS.mkdirs();
      this.save(motdConfiguration, SloxyPaths.MOTD);
   }

   @Generated
   public boolean isAllowInvalidNames() {
      return this.allowInvalidNames;
   }

   @Generated
   public boolean isLargePayloads() {
      return this.largePayloads;
   }

   @Generated
   public boolean isOptimisticExceptionsEnabled() {
      return this.optimisticExceptionsEnabled;
   }

   @Generated
   public int getOptimisticExceptionsDefaultThreshold() {
      return this.optimisticExceptionsDefaultThreshold;
   }

   @Generated
   public int getOptimisticExceptionsDefaultPeriod() {
      return this.optimisticExceptionsDefaultPeriod;
   }

   @Generated
   public int getOptimisticExceptionsClientChatAcknowledgementThreshold() {
      return this.optimisticExceptionsClientChatAcknowledgementThreshold;
   }

   @Generated
   public int getOptimisticExceptionsClientChatAcknowledgementPeriod() {
      return this.optimisticExceptionsClientChatAcknowledgementPeriod;
   }

   @Generated
   public boolean isBalancerEnabled() {
      return this.balancerEnabled;
   }

   @Generated
   public boolean isBalancerOnJoin() {
      return this.balancerOnJoin;
   }

   @Generated
   public boolean isBalancerFallback() {
      return this.balancerFallback;
   }

   @Generated
   public boolean isBalancerLobbyCommand() {
      return this.balancerLobbyCommand;
   }

   @Generated
   public List<String> getBalancerCommandBlacklist() {
      return this.balancerCommandBlacklist;
   }

   @Generated
   public List<String> getBalancerServers() {
      return this.balancerServers;
   }

   @Generated
   public boolean isAntibotAccountsEnabled() {
      return this.antibotAccountsEnabled;
   }

   @Generated
   public boolean isAntibotAccountsFirewall() {
      return this.antibotAccountsFirewall;
   }

   @Generated
   public int getAntibotAccountsLimit() {
      return this.antibotAccountsLimit;
   }

   @Generated
   public boolean isAntibotAccountsLog() {
      return this.antibotAccountsLog;
   }

   @Generated
   public Collection<String> getAntibotAccountsWhitelist() {
      return this.antibotAccountsWhitelist;
   }

   @Generated
   public boolean isAntibotLatencyEnabled() {
      return this.antibotLatencyEnabled;
   }

   @Generated
   public boolean isAntibotLatencyFirewall() {
      return this.antibotLatencyFirewall;
   }

   @Generated
   public int getAntibotLatencyLimit() {
      return this.antibotLatencyLimit;
   }

   @Generated
   public boolean isAntibotLatencyLog() {
      return this.antibotLatencyLog;
   }

   @Generated
   public boolean isAntibotCountryEnabled() {
      return this.antibotCountryEnabled;
   }

   @Generated
   public boolean isAntibotCountryFirewall() {
      return this.antibotCountryFirewall;
   }

   @Generated
   public Collection<String> getAntibotCountryBlacklist() {
      return this.antibotCountryBlacklist;
   }

   @Generated
   public Collection<String> getAntibotCountryWhitelist() {
      return this.antibotCountryWhitelist;
   }

   @Generated
   public Collection<String> getAntibotFirewalledExceptions() {
      return this.antibotFirewalledExceptions;
   }

   @Generated
   public boolean isAntibotCountryLog() {
      return this.antibotCountryLog;
   }

   @Generated
   public boolean isAntibotFastChatEnabled() {
      return this.antibotFastChatEnabled;
   }

   @Generated
   public boolean isAntibotFastChatFirewall() {
      return this.antibotFastChatFirewall;
   }

   @Generated
   public int getAntibotFastChatTime() {
      return this.antibotFastChatTime;
   }

   @Generated
   public boolean isAntibotFastChatLog() {
      return this.antibotFastChatLog;
   }

   @Generated
   public int getAntibotFastChatLogCooldown() {
      return this.antibotFastChatLogCooldown;
   }

   @Generated
   public boolean isAntibotFastChatRepetitionEnabled() {
      return this.isAntibotFastChatRepetitionEnabled;
   }

   @Generated
   public boolean isAntibotFastChatRepetitionChat() {
      return this.isAntibotFastChatRepetitionChat;
   }

   @Generated
   public boolean isAntibotFastChatRepetitionFirewall() {
      return this.isAntibotFastChatRepetitionFirewall;
   }

   @Generated
   public boolean isAntibotFastChatRepetitionKick() {
      return this.isAntibotFastChatRepetitionKick;
   }

   @Generated
   public int getAntibotFastChatRepetitionThreshold() {
      return this.antibotFastChatRepetitionThreshold;
   }

   @Generated
   public int getAntibotFastChatRepetitionLength() {
      return this.antibotFastChatRepetitionLength;
   }

   @Generated
   public int getAntibotFastChatRepetitionPeriod() {
      return this.antibotFastChatRepetitionPeriod;
   }

   @Generated
   public List<String> getAntibotFastChatRepetitionCommands() {
      return this.antibotFastChatRepetitionCommands;
   }

   @Generated
   public boolean isAntibotFirewallEnabled() {
      return this.antibotFirewallEnabled;
   }

   @Generated
   public int getAntibotFirewallExpire() {
      return this.antibotFirewallExpire;
   }

   @Generated
   public int getCompressionLevel() {
      return this.compressionLevel;
   }

   @Generated
   public boolean isAntibotFirewallLog() {
      return this.antibotFirewallLog;
   }

   @Generated
   public boolean isAntibotFirewallIpset() {
      return this.antibotFirewallIpset;
   }

   @Generated
   public Collection<String> getAntibotFirewallWhitelist() {
      return this.antibotFirewallWhitelist;
   }

   @Generated
   public boolean isAntibotNicknameEnabled() {
      return this.antibotNicknameEnabled;
   }

   @Generated
   public boolean isAntibotNicknameFirewall() {
      return this.antibotNicknameFirewall;
   }

   @Generated
   public Collection<String> getAntibotNicknameBlacklist() {
      return this.antibotNicknameBlacklist;
   }

   @Generated
   public boolean isAntibotNicknameLog() {
      return this.antibotNicknameLog;
   }

   @Generated
   public boolean isAntibotPasswordEnabled() {
      return this.antibotPasswordEnabled;
   }

   @Generated
   public boolean isAntibotPasswordFirewall() {
      return this.antibotPasswordFirewall;
   }

   @Generated
   public int getAntibotPasswordLimit() {
      return this.antibotPasswordLimit;
   }

   @Generated
   public boolean isAntibotPasswordLog() {
      return this.antibotPasswordLog;
   }

   @Generated
   public Collection<String> getAntibotPasswordLoginCommands() {
      return this.antibotPasswordLoginCommands;
   }

   @Generated
   public boolean isAntibotRatelimitEnabled() {
      return this.antibotRatelimitEnabled;
   }

   @Generated
   public boolean isAntibotRatelimitFirewall() {
      return this.antibotRatelimitFirewall;
   }

   @Generated
   public int getAntibotRatelimitConnectionsPerSecond() {
      return this.antibotRatelimitConnectionsPerSecond;
   }

   @Generated
   public int getAntibotRatelimitPingsPerSecond() {
      return this.antibotRatelimitPingsPerSecond;
   }

   @Generated
   public boolean isAntibotRatelimitLog() {
      return this.antibotRatelimitLog;
   }

   @Generated
   public Collection<String> getAntibotRatelimitWhitelist() {
      return this.antibotRatelimitWhitelist;
   }

   @Generated
   public boolean isAntibotReconnectEnabled() {
      return this.antibotReconnectEnabled;
   }

   @Generated
   public int getAntibotReconnectAttempts() {
      return this.antibotReconnectAttempts;
   }

   @Generated
   public int getAntibotReconnectPings() {
      return this.antibotReconnectPings;
   }

   @Generated
   public int getAntibotReconnectMaxTime() {
      return this.antibotReconnectMaxTime;
   }

   @Generated
   public int getAntibotReconnectMinTime() {
      return this.antibotReconnectMinTime;
   }

   @Generated
   public boolean isAntibotReconnectLog() {
      return this.antibotReconnectLog;
   }

   @Generated
   public int getAntibotReconnectConnectionsTrigger() {
      return this.antibotReconnectConnectionsTrigger;
   }

   @Generated
   public int getAntibotReconnectSecondsActive() {
      return this.antibotReconnectSecondsActive;
   }

   @Generated
   public boolean isAntibotReconnectGeyserBypass() {
      return this.antibotReconnectGeyserBypass;
   }

   @Generated
   public boolean isAntibotReconnectWhitelist() {
      return this.antibotReconnectWhitelist;
   }

   @Generated
   public boolean isAntibotPacketsEnabled() {
      return this.antibotPacketsEnabled;
   }

   @Generated
   public boolean isAntibotPacketsFirewall() {
      return this.antibotPacketsFirewall;
   }

   @Generated
   public boolean isAntibotPacketsLog() {
      return this.antibotPacketsLog;
   }

   @Generated
   public boolean isAntibotPacketsDebug() {
      return this.antibotPacketsDebug;
   }

   @Generated
   public double getAntibotPacketsVlsPerByte() {
      return this.antibotPacketsVlsPerByte;
   }

   @Generated
   public double getAntibotPacketsVlsPerPacket() {
      return this.antibotPacketsVlsPerPacket;
   }

   @Generated
   public double getAntibotPacketsVlsToKick() {
      return this.antibotPacketsVlsToKick;
   }

   @Generated
   public double getAntibotPacketsVlsToCancel() {
      return this.antibotPacketsVlsToCancel;
   }

   @Generated
   public boolean isAntibotProxyEnabled() {
      return this.antibotProxyEnabled;
   }

   @Generated
   public boolean isAntibotProxyLog() {
      return this.antibotProxyLog;
   }

   @Generated
   public boolean isAntibotProxyFirewall() {
      return this.antibotProxyFirewall;
   }

   @Generated
   public boolean isAntibotProxyOnlineCheck() {
      return this.antibotProxyOnlineCheck;
   }

   @Generated
   public String getAntibotProxyEmail() {
      return this.antibotProxyEmail;
   }

   @Generated
   public Collection<String> getAntibotProxyWhitelist() {
      return this.antibotProxyWhitelist;
   }

   @Generated
   public List<String> getAntibotProxyLists() {
      return this.antibotProxyLists;
   }

   @Generated
   public boolean isAntibotLockdownEnabled() {
      return this.antibotLockdownEnabled;
   }

   @Generated
   public boolean isAntibotLockdownLog() {
      return this.antibotLockdownLog;
   }

   @Generated
   public int getAntibotLockdownPeriodLimit() {
      return this.antibotLockdownPeriodLimit;
   }

   @Generated
   public int getAntibotLockdownPeriod() {
      return this.antibotLockdownPeriod;
   }

   @Generated
   public int getAntibotLockdownDuration() {
      return this.antibotLockdownDuration;
   }

   @Generated
   public boolean isAntibotLimboEnabled() {
      return this.antibotLimboEnabled;
   }

   @Generated
   public boolean isAntibotLimboLog() {
      return this.antibotLimboLog;
   }

   @Generated
   public boolean isAntibotLimboWhitelist() {
      return this.antibotLimboWhitelist;
   }

   @Generated
   public int getAntibotLimboTriggerConnections() {
      return this.antibotLimboTriggerConnections;
   }

   @Generated
   public int getAntibotLimboTriggerPeriod() {
      return this.antibotLimboTriggerPeriod;
   }

   @Generated
   public int getAntibotLimboTriggerSecondsActive() {
      return this.antibotLimboTriggerSecondsActive;
   }

   @Generated
   public int getAntibotLimboDimension() {
      return this.antibotLimboDimension;
   }

   @Generated
   public int getAntibotLimboCaptchaCount() {
      return this.antibotLimboCaptchaCount;
   }

   @Generated
   public int getAntibotLimboTimeout() {
      return this.antibotLimboTimeout;
   }

   @Generated
   public List<String> getAntibotLimboCaptchaFonts() {
      return this.antibotLimboCaptchaFonts;
   }

   @Generated
   public int getAntibotLimboCaptchaFontSizeMin() {
      return this.antibotLimboCaptchaFontSizeMin;
   }

   @Generated
   public int getAntibotLimboCaptchaFontSizeMax() {
      return this.antibotLimboCaptchaFontSizeMax;
   }

   @Generated
   public int getAntibotLimboCaptchaLengthMin() {
      return this.antibotLimboCaptchaLengthMin;
   }

   @Generated
   public int getAntibotLimboCaptchaLengthMax() {
      return this.antibotLimboCaptchaLengthMax;
   }

   @Generated
   public String getAntibotLimboCaptchaBackground() {
      return this.antibotLimboCaptchaBackground;
   }

   @Generated
   public int getAntibotLimboCaptchaForegroundMin() {
      return this.antibotLimboCaptchaForegroundMin;
   }

   @Generated
   public int getAntibotLimboCaptchaForegroundMax() {
      return this.antibotLimboCaptchaForegroundMax;
   }

   @Generated
   public boolean isAntibotLimboCaptchaLineRandomColor() {
      return this.antibotLimboCaptchaLineRandomColor;
   }

   @Generated
   public int getAntibotLimboCaptchaLineCount() {
      return this.antibotLimboCaptchaLineCount;
   }

   @Generated
   public boolean isAntibotBlockedActionbarEnabled() {
      return this.antibotBlockedActionbarEnabled;
   }

   @Generated
   public boolean isChainedProxySupportEnabled() {
      return this.chainedProxySupportEnabled;
   }

   @Generated
   public boolean isChainedDownstreamProxySupportEnabled() {
      return this.chainedDownstreamProxySupportEnabled;
   }

   @Generated
   public int getTcpFastOpen() {
      return this.tcpFastOpen;
   }

   @Generated
   public boolean isMotdEnabled() {
      return this.motdEnabled;
   }

   @Generated
   public boolean isMotdServerPlaceholders() {
      return this.motdServerPlaceholders;
   }

   @Generated
   public boolean isSampleEnabled() {
      return this.sampleEnabled;
   }

   @Generated
   public boolean isProtocolEnabled() {
      return this.protocolEnabled;
   }

   @Generated
   public String getProtocolName() {
      return this.protocolName;
   }

   @Generated
   public boolean isProtocolAlwaysShow() {
      return this.protocolAlwaysShow;
   }

   @Generated
   public boolean isMaxPlayersEnabled() {
      return this.maxPlayersEnabled;
   }

   @Generated
   public int getMaxPlayersAmount() {
      return this.maxPlayersAmount;
   }

   @Generated
   public boolean isMaxPlayersOneMore() {
      return this.maxPlayersOneMore;
   }

   @Generated
   public boolean isFakePlayersEnabled() {
      return this.fakePlayersEnabled;
   }

   @Generated
   public int getFakePlayersAmount() {
      return this.fakePlayersAmount;
   }

   @Generated
   public boolean isLoggerInitialhandler() {
      return this.loggerInitialhandler;
   }

   @Generated
   public boolean isLoggerExceptions() {
      return this.loggerExceptions;
   }

   @Generated
   public boolean isLoggerDump() {
      return this.loggerDump;
   }

   @Generated
   public boolean isLoggerHaProxy() {
      return this.loggerHaProxy;
   }

   @Generated
   public boolean isLoggerDetailedConnection() {
      return this.loggerDetailedConnection;
   }

   @Generated
   public boolean isMaintenanceEnabled() {
      return this.maintenanceEnabled;
   }

   @Generated
   public String getMaintenanceProtocol() {
      return this.maintenanceProtocol;
   }

   @Generated
   public String getMaintenanceMotd() {
      return this.maintenanceMotd;
   }

   @Generated
   public List<String> getMaintenanceSample() {
      return this.maintenanceSample;
   }

   @Generated
   public String getMaintenanceKick() {
      return this.maintenanceKick;
   }

   @Generated
   public List<String> getMaintenanceWhitelist() {
      return this.maintenanceWhitelist;
   }

   @Generated
   public String getIcon() {
      return this.icon;
   }
}
