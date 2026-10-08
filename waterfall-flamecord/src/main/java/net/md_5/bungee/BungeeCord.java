package net.md_5.bungee;

import com.arkflame.flamecord.natives.Natives;
import com.google.common.base.Preconditions;
import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.SloxyVersion;
import dev._2lstudios.flamecord.antibot.LimboFilter;
import dev._2lstudios.flamecord.balancer.Balancer;
import dev._2lstudios.flamecord.commands.BungeeIPCommand;
import dev._2lstudios.flamecord.commands.BungeeKickCommand;
import dev._2lstudios.flamecord.commands.BungeePluginsCommand;
import dev._2lstudios.flamecord.commands.FlameCordCommand;
import dev._2lstudios.flamecord.commands.LobbyCommand;
import dev._2lstudios.flamecord.configuration.ModulesConfiguration;
import dev._2lstudios.flamecord.configuration.SloxyPaths;
import dev._2lstudios.flamecord.tasks.StatsTask;
import io.github.waterfallmc.waterfall.conf.WaterfallConfiguration;
import io.github.waterfallmc.waterfall.event.ProxyExceptionEvent;
import io.github.waterfallmc.waterfall.exception.ProxyPluginEnableDisableException;
import io.github.waterfallmc.waterfall.log4j.WaterfallLogger;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.util.ResourceLeakDetector;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.text.Format;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.Generated;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ReconnectHandler;
import net.md_5.bungee.api.Title;
import net.md_5.bungee.api.ProxyServer.Unsafe;
import net.md_5.bungee.api.ServerPing.PlayerInfo;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.md_5.bungee.api.config.ConfigurationAdapter;
import net.md_5.bungee.api.config.ListenerInfo;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.PluginManager;
import net.md_5.bungee.chat.ChatVersion;
import net.md_5.bungee.chat.ComponentSerializer;
import net.md_5.bungee.chat.TextComponentSerializer;
import net.md_5.bungee.chat.TranslatableComponentSerializer;
import net.md_5.bungee.chat.VersionedComponentSerializer;
import net.md_5.bungee.command.CommandBungee;
import net.md_5.bungee.command.CommandEnd;
import net.md_5.bungee.command.CommandIP;
import net.md_5.bungee.command.CommandPerms;
import net.md_5.bungee.command.CommandReload;
import net.md_5.bungee.command.ConsoleCommandSender;
import net.md_5.bungee.conf.Configuration;
import net.md_5.bungee.conf.YamlConfig;
import net.md_5.bungee.module.ModuleManager;
import net.md_5.bungee.module.cmd.alert.CommandAlert;
import net.md_5.bungee.module.cmd.alert.CommandAlertRaw;
import net.md_5.bungee.module.cmd.find.CommandFind;
import net.md_5.bungee.module.cmd.list.CommandList;
import net.md_5.bungee.module.cmd.send.CommandSend;
import net.md_5.bungee.module.cmd.server.CommandServer;
import net.md_5.bungee.module.reconnect.yaml.YamlReconnectHandler;
import net.md_5.bungee.netty.PipelineUtils;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.channel.BungeeChannelInitializer;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.query.RemoteQuery;
import net.md_5.bungee.scheduler.BungeeScheduler;
import net.md_5.bungee.util.CaseInsensitiveMap;
import org.apache.logging.log4j.LogManager;

public class BungeeCord extends ProxyServer {
   public volatile boolean isRunning;
   public final Configuration config = new WaterfallConfiguration();
   private Map<String, Format> messageFormats;
   public EventLoopGroup bossEventLoopGroup;
   public EventLoopGroup workerEventLoopGroup;
   public EventLoopGroup queryEventLoopGroup;
   private final Timer saveThread = new Timer("Reconnect Saver");
   private final Collection<Channel> listeners = new HashSet<>();
   private final Map<String, UserConnection> connections = new CaseInsensitiveMap<>();
   private final Map<UUID, UserConnection> connectionsByOfflineUUID = new HashMap<>();
   private final Map<UUID, UserConnection> connectionsByUUID = new HashMap<>();
   private final ReadWriteLock connectionLock = new ReentrantReadWriteLock();
   private final ReentrantLock shutdownLock = new ReentrantLock();
   public final PluginManager pluginManager;
   private ReconnectHandler reconnectHandler;
   private ConfigurationAdapter configurationAdapter = SloxyPaths.newPrimaryConfigAdapter();
   private final AtomicInteger pendingListenerBinds = new AtomicInteger();
   private final Collection<String> pluginChannels = new HashSet<>();
   private final File pluginsFolder = new File("plugins");
   private final BungeeScheduler scheduler = new BungeeScheduler();
   private final Logger logger;
   public final Gson gsonLegacy = new GsonBuilder()
      .registerTypeAdapter(BaseComponent.class, new ComponentSerializer())
      .registerTypeAdapter(TextComponent.class, new TextComponentSerializer(VersionedComponentSerializer.forVersion(ChatVersion.V1_16)))
      .registerTypeAdapter(TranslatableComponent.class, new TranslatableComponentSerializer(VersionedComponentSerializer.forVersion(ChatVersion.V1_16)))
      .registerTypeAdapter(PlayerInfo.class, new PlayerInfoSerializer(4))
      .registerTypeAdapter(Favicon.class, Favicon.getFaviconTypeAdapter())
      .create();
   private ConnectionThrottle connectionThrottle;
   private final ModuleManager moduleManager = new ModuleManager();
   private final Unsafe unsafe;

   public static BungeeCord getInstance() {
      return (BungeeCord)ProxyServer.getInstance();
   }

   public BungeeCord() throws IOException {
      this.registerChannel("BungeeCord");
      this.unsafe = new Unsafe() {
         private BungeeChannelInitializer frontendChannelInitializer;
         private BungeeChannelInitializer backendChannelInitializer;
         private BungeeChannelInitializer serverInfoChannelInitializer;

         @Generated
         @Override
         public BungeeChannelInitializer getFrontendChannelInitializer() {
            return this.frontendChannelInitializer;
         }

         @Generated
         @Override
         public void setFrontendChannelInitializer(BungeeChannelInitializer frontendChannelInitializer) {
            this.frontendChannelInitializer = frontendChannelInitializer;
         }

         @Generated
         @Override
         public BungeeChannelInitializer getBackendChannelInitializer() {
            return this.backendChannelInitializer;
         }

         @Generated
         @Override
         public void setBackendChannelInitializer(BungeeChannelInitializer backendChannelInitializer) {
            this.backendChannelInitializer = backendChannelInitializer;
         }

         @Generated
         @Override
         public BungeeChannelInitializer getServerInfoChannelInitializer() {
            return this.serverInfoChannelInitializer;
         }

         @Generated
         @Override
         public void setServerInfoChannelInitializer(BungeeChannelInitializer serverInfoChannelInitializer) {
            this.serverInfoChannelInitializer = serverInfoChannelInitializer;
         }
      };
      Preconditions.checkState(new File(".").getAbsolutePath().indexOf(33) == -1, "Cannot use Sloxy in directory with ! in path.");
      this.reloadMessages();
      System.setProperty("library.jansi.version", "BungeeCord");
      this.logger = WaterfallLogger.create();
      this.pluginManager = new PluginManager(this);
      this.logger.log(Level.INFO, "Sloxy is using " + Natives.getCompressorFactory().getName() + " compression");
   }

   public void start() throws Exception {
      System.setProperty("io.netty.selectorAutoRebuildThreshold", "0");
      if (System.getProperty("io.netty.leakDetectionLevel") == null && System.getProperty("io.netty.leakDetection.level") == null) {
         ResourceLeakDetector.setLevel(io.netty.util.ResourceLeakDetector.Level.DISABLED);
      }

      if (System.getProperty("io.netty.allocator.type") == null) {
         System.setProperty("io.netty.allocator.type", "pooled");
      }

      this.bossEventLoopGroup = PipelineUtils.newEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Boss IO Thread #%1$d").build());
      this.workerEventLoopGroup = PipelineUtils.newEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Worker IO Thread #%1$d").build());
      this.queryEventLoopGroup = PipelineUtils.newEventLoopGroup(1, new ThreadFactoryBuilder().setNameFormat("Query Netty IO Thread #%1$d").build());
      this.pluginsFolder.mkdir();
      this.pluginManager.detectPlugins(this.pluginsFolder);
      this.pluginManager.loadPlugins();
      this.config.load();
      Collection<String> whitelistedAddresses = new HashSet<>();

      for (ServerInfo serverInfo : this.getServers().values()) {
         whitelistedAddresses.add(serverInfo.getSocketAddress().toString());
      }

      FlameCord.initialize(this.logger, whitelistedAddresses);
      LimboFilter.enable();
      if (this.config.isForgeSupport()) {
         this.registerChannel("FML");
         this.registerChannel("FML|HS");
         this.registerChannel("FORGE");
      }

      this.isRunning = true;
      this.loadModules();
      this.pluginManager.enablePlugins();
      if (this.config.getThrottle() > 0) {
         this.connectionThrottle = new ConnectionThrottle(this.config.getThrottle(), this.config.getThrottleLimit());
      }

      this.startListeners();
      this.saveThread.scheduleAtFixedRate(new TimerTask() {
         @Override
         public void run() {
            if (BungeeCord.this.getReconnectHandler() != null) {
               BungeeCord.this.getReconnectHandler().save();
            }
         }
      }, 0L, TimeUnit.MINUTES.toMillis(5L));
      Runtime.getRuntime().addShutdownHook(new Thread() {
         @Override
         public void run() {
            BungeeCord.this.independentThreadStop(BungeeCord.this.getTranslation("restart"), false);
         }
      });
   }

   public void startListeners() {
      this.pendingListenerBinds.set(this.config.getListeners().size());

      for (final ListenerInfo info : this.config.getListeners()) {
         if (info.isProxyProtocol()) {
            this.getLogger()
               .log(Level.WARNING, "Using PROXY protocol for listener {0}, please ensure this listener is adequately firewalled.", info.getSocketAddress());
            if (this.connectionThrottle != null) {
               this.connectionThrottle = null;
               this.getLogger().log(Level.WARNING, "Since PROXY protocol is in use, internal connection throttle has been disabled.");
            }
         }

         ChannelFutureListener listener = new ChannelFutureListener() {
            public void operationComplete(ChannelFuture future) throws Exception {
               if (future.isSuccess()) {
                  BungeeCord.this.listeners.add(future.channel());
                  BungeeCord.this.getLogger().log(Level.INFO, "Listening on {0}", info.getSocketAddress());
               } else {
                  BungeeCord.this.getLogger().log(Level.WARNING, "Could not bind to host " + info.getSocketAddress(), future.cause());
               }

               if (BungeeCord.this.pendingListenerBinds.decrementAndGet() == 0) {
                  BungeeCord.this.getLogger()
                     .info(
                        ChatColor.DARK_PURPLE
                           + "["
                           + ChatColor.AQUA
                           + "Sloxy"
                           + ChatColor.DARK_PURPLE
                           + "] "
                           + ChatColor.GREEN
                           + "Sloxy has started successfully."
                     );
               }
            }
         };
         ServerBootstrap serverBootstrap = new ServerBootstrap();

         try {
            serverBootstrap.childOption(ChannelOption.IP_TOS, 24);
         } catch (ChannelException var6) {
         }

         serverBootstrap.childOption(ChannelOption.TCP_NODELAY, true);
         serverBootstrap.channelFactory(PipelineUtils.getServerChannelFactory(info.getSocketAddress()))
            .option(ChannelOption.SO_REUSEADDR, true)
            .childAttr(PipelineUtils.LISTENER, info)
            .childHandler(this.unsafe().getFrontendChannelInitializer().getChannelInitializer())
            .group(this.bossEventLoopGroup, this.workerEventLoopGroup)
            .localAddress(info.getSocketAddress())
            .bind()
            .addListener(listener);
         if (info.isQueryEnabled()) {
            Preconditions.checkArgument(info.getSocketAddress() instanceof InetSocketAddress, "Can only create query listener on UDP address");
            ChannelFutureListener bindListener = new ChannelFutureListener() {
               public void operationComplete(ChannelFuture future) throws Exception {
                  if (future.isSuccess()) {
                     BungeeCord.this.listeners.add(future.channel());
                     BungeeCord.this.getLogger().log(Level.INFO, "Started query on {0}", future.channel().localAddress());
                  } else {
                     BungeeCord.this.getLogger().log(Level.WARNING, "Could not bind to host " + info.getSocketAddress(), future.cause());
                  }
               }
            };
            new RemoteQuery(this, info)
               .start(
                  PipelineUtils.getDatagramChannel(),
                  new InetSocketAddress(info.getHost().getAddress(), info.getQueryPort()),
                  this.queryEventLoopGroup,
                  bindListener
               );
         }
      }
   }

   public void stopListeners() {
      for (Channel listener : this.listeners) {
         this.getLogger().log(Level.INFO, "Closing listener {0}", listener);

         try {
            listener.close().syncUninterruptibly();
         } catch (ChannelException var4) {
            this.getLogger().severe("Could not close listen thread");
         }
      }

      this.listeners.clear();
   }

   @Override
   public void stop() {
      this.stop(this.getTranslation("restart"));
   }

   @Override
   public void stop(final String reason) {
      (new Thread("Shutdown Thread") {
         @Override
         public void run() {
            BungeeCord.this.independentThreadStop(reason, true);
         }
      }).start();
   }

   private void independentThreadStop(String reason, boolean callSystemExit) {
      this.shutdownLock.lock();
      if (!this.isRunning) {
         this.shutdownLock.unlock();
      } else {
         this.isRunning = false;
         this.stopListeners();
         this.getLogger().info("Closing pending connections");
         this.connectionLock.readLock().lock();

         try {
            this.getLogger().log(Level.INFO, "Disconnecting {0} connections", this.connections.size());

            for (UserConnection user : this.connections.values()) {
               user.disconnect(reason);
            }
         } finally {
            this.connectionLock.readLock().unlock();
         }

         try {
            Thread.sleep(500L);
         } catch (InterruptedException var13) {
         }

         if (this.reconnectHandler != null) {
            this.getLogger().info("Saving reconnect locations");
            this.reconnectHandler.save();
            this.reconnectHandler.close();
         }

         this.saveThread.cancel();
         this.getLogger().info("Disabling plugins");

         for (Plugin plugin : Lists.reverse(new ArrayList<>(this.pluginManager.getPlugins()))) {
            try {
               plugin.onDisable();

               for (Handler handler : plugin.getLogger().getHandlers()) {
                  handler.close();
               }
            } catch (Throwable var15) {
               String msg = "Exception disabling plugin " + plugin.getDescription().getName();
               this.getLogger().log(Level.SEVERE, msg, var15);
               this.pluginManager.callEvent(new ProxyExceptionEvent(new ProxyPluginEnableDisableException(msg, var15, plugin)));
            }

            this.getScheduler().cancel(plugin);
            plugin.getExecutorService().shutdownNow();
         }

         this.getLogger().info("Closing IO threads");
         this.bossEventLoopGroup.shutdownGracefully();
         this.workerEventLoopGroup.shutdownGracefully();
         this.queryEventLoopGroup.shutdownGracefully();

         while (true) {
            try {
               this.bossEventLoopGroup.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
               this.workerEventLoopGroup.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
               this.queryEventLoopGroup.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
               break;
            } catch (InterruptedException var14) {
            }
         }

         FlameCord.getInstance().getLoggerWrapper().info("Shutting down Sloxy linux command thread");
         FlameCord.getInstance().shutdown();
         FlameCord.getInstance().getLoggerWrapper().info("Saving Lockdown whitelisted items to file.");
         FlameCord.getInstance().getCheckManager().getLockdownCheck().saveWhitelist();
         FlameCord.getInstance().getLoggerWrapper().info("Saving Reconnect whitelisted items to file.");
         FlameCord.getInstance().getCheckManager().getReconnectCheck().saveWhitelist();
         FlameCord.getInstance().getLoggerWrapper().info("Saving Limbo whitelisted items to file.");
         FlameCord.getInstance().getCheckManager().getLimboCheck().saveWhitelist();
         this.getLogger().info("Thank you and goodbye");
         LogManager.shutdown();
         this.shutdownLock.unlock();
         if (callSystemExit) {
            System.exit(0);
         }
      }
   }

   public void broadcast(DefinedPacket packet) {
      this.connectionLock.readLock().lock();

      try {
         for (UserConnection con : this.connections.values()) {
            con.unsafe().sendPacket(packet);
         }
      } finally {
         this.connectionLock.readLock().unlock();
      }
   }

   @Override
   public String getName() {
      return "Sloxy";
   }

   @Override
   public String getVersion() {
      return SloxyVersion.getVersion();
   }

   public final void reloadMessages() {
      Map<String, Format> cachedFormats = new HashMap<>();
      File file = new File("messages.properties");
      if (file.isFile()) {
         try (FileReader rd = new FileReader(file)) {
            this.cacheResourceBundle(cachedFormats, new PropertyResourceBundle(rd));
         } catch (IOException var9) {
            this.getLogger().log(Level.SEVERE, "Could not load custom messages.properties", (Throwable)var9);
         }
      }

      ResourceBundle baseBundle;
      try {
         baseBundle = ResourceBundle.getBundle("messages");
      } catch (MissingResourceException var6) {
         baseBundle = ResourceBundle.getBundle("messages", Locale.ENGLISH);
      }

      this.cacheResourceBundle(cachedFormats, baseBundle);
      this.messageFormats = Collections.unmodifiableMap(cachedFormats);
   }

   private void cacheResourceBundle(Map<String, Format> map, ResourceBundle resourceBundle) {
      Enumeration<String> keys = resourceBundle.getKeys();

      while (keys.hasMoreElements()) {
         map.computeIfAbsent(keys.nextElement(), key -> new MessageFormat(resourceBundle.getString(key)));
      }
   }

   @Override
   public String getTranslation(String name, Object... args) {
      return FlameCord.getInstance().getMessagesConfiguration().getTranslation(name, args);
   }

   @Override
   public Collection<ProxiedPlayer> getPlayers() {
      this.connectionLock.readLock().lock();

      Collection var1;
      try {
         var1 = Collections.unmodifiableCollection(new HashSet<>(this.connections.values()));
      } finally {
         this.connectionLock.readLock().unlock();
      }

      return var1;
   }

   @Override
   public int getOnlineCount() {
      return this.connections.size();
   }

   @Override
   public ProxiedPlayer getPlayer(String name) {
      this.connectionLock.readLock().lock();

      ProxiedPlayer var2;
      try {
         var2 = this.connections.get(name);
      } finally {
         this.connectionLock.readLock().unlock();
      }

      return var2;
   }

   public UserConnection getPlayerByOfflineUUID(UUID uuid) {
      if (uuid.version() != 3) {
         return null;
      } else {
         this.connectionLock.readLock().lock();

         UserConnection var2;
         try {
            var2 = this.connectionsByOfflineUUID.get(uuid);
         } finally {
            this.connectionLock.readLock().unlock();
         }

         return var2;
      }
   }

   @Override
   public ProxiedPlayer getPlayer(UUID uuid) {
      this.connectionLock.readLock().lock();

      ProxiedPlayer var2;
      try {
         var2 = this.connectionsByUUID.get(uuid);
      } finally {
         this.connectionLock.readLock().unlock();
      }

      return var2;
   }

   @Override
   public Map<String, ServerInfo> getServers() {
      return this.config.getServers();
   }

   @Override
   public Map<String, ServerInfo> getServersCopy() {
      return this.config.getServersCopy();
   }

   @Override
   public ServerInfo getServerInfo(String name) {
      return this.config.getServerInfo(name);
   }

   @Override
   public void registerChannel(String channel) {
      synchronized (this.pluginChannels) {
         this.pluginChannels.add(channel);
      }
   }

   @Override
   public void unregisterChannel(String channel) {
      synchronized (this.pluginChannels) {
         this.pluginChannels.remove(channel);
      }
   }

   @Override
   public Collection<String> getChannels() {
      synchronized (this.pluginChannels) {
         return Collections.unmodifiableCollection(this.pluginChannels);
      }
   }

   public PluginMessage registerChannels(int protocolVersion) {
      return protocolVersion >= 393
         ? new PluginMessage(
            "minecraft:register",
            String.join("\u0000", Iterables.transform(this.pluginChannels, PluginMessage.MODERNISE)).getBytes(StandardCharsets.UTF_8),
            false
         )
         : new PluginMessage("REGISTER", String.join("\u0000", this.pluginChannels).getBytes(StandardCharsets.UTF_8), false);
   }

   @Override
   public int getProtocolVersion() {
      return ProtocolConstants.SUPPORTED_VERSION_IDS.get(ProtocolConstants.SUPPORTED_VERSION_IDS.size() - 1);
   }

   @Override
   public String getGameVersion() {
      return this.getConfig().getGameVersion();
   }

   @Override
   public ServerInfo constructServerInfo(String name, InetSocketAddress address, String motd, boolean restricted) {
      return this.constructServerInfo(name, (SocketAddress)address, motd, restricted);
   }

   @Override
   public ServerInfo constructServerInfo(String name, SocketAddress address, String motd, boolean restricted) {
      return new BungeeServerInfo(name, address, motd, restricted);
   }

   @Override
   public CommandSender getConsole() {
      return ConsoleCommandSender.getInstance();
   }

   @Override
   public void broadcast(String message) {
      this.broadcast(TextComponent.fromLegacy(message));
   }

   @Override
   public void broadcast(BaseComponent... message) {
      this.getConsole().sendMessage(message);

      for (ProxiedPlayer player : this.getPlayers()) {
         player.sendMessage(message);
      }
   }

   @Override
   public void broadcast(BaseComponent message) {
      this.getConsole().sendMessage(message);

      for (ProxiedPlayer player : this.getPlayers()) {
         player.sendMessage(message);
      }
   }

   public boolean addConnection(UserConnection con) {
      UUID offlineId = con.getPendingConnection().getOfflineId();
      if (offlineId != null && offlineId.version() != 3) {
         throw new IllegalArgumentException("Offline UUID must be a name-based UUID");
      } else {
         this.connectionLock.writeLock().lock();

         boolean var3;
         try {
            if (!this.connections.containsKey(con.getName())
               && !this.connectionsByUUID.containsKey(con.getUniqueId())
               && !this.connectionsByOfflineUUID.containsKey(offlineId)) {
               this.connections.put(con.getName(), con);
               this.connectionsByUUID.put(con.getUniqueId(), con);
               this.connectionsByOfflineUUID.put(offlineId, con);
               return true;
            }

            var3 = false;
         } finally {
            this.connectionLock.writeLock().unlock();
         }

         return var3;
      }
   }

   public void removeConnection(UserConnection con) {
      this.connectionLock.writeLock().lock();

      try {
         if (this.connections.get(con.getName()) == con) {
            this.connections.remove(con.getName());
            this.connectionsByUUID.remove(con.getUniqueId());
            this.connectionsByOfflineUUID.remove(con.getPendingConnection().getOfflineId());
            con.getScoreboard().clear();
         }
      } finally {
         this.connectionLock.writeLock().unlock();
      }
   }

   @Override
   public Collection<String> getDisabledCommands() {
      return this.config.getDisabledCommands();
   }

   @Override
   public Collection<ProxiedPlayer> matchPlayer(final String partialName) {
      Preconditions.checkNotNull(partialName, "partialName");
      ProxiedPlayer exactMatch = this.getPlayer(partialName);
      return (Collection<ProxiedPlayer>)(exactMatch != null
         ? Collections.singleton(exactMatch)
         : Sets.newHashSet(Iterables.filter(this.getPlayers(), new Predicate<ProxiedPlayer>() {
            public boolean apply(ProxiedPlayer input) {
               return input == null ? false : input.getName().toLowerCase(Locale.ROOT).startsWith(partialName.toLowerCase(Locale.ROOT));
            }
         })));
   }

   @Override
   public Title createTitle() {
      return new BungeeTitle();
   }

   @Override
   public Unsafe unsafe() {
      return this.unsafe;
   }

   public void loadModules() {
      ModulesConfiguration modulesConfiguration = FlameCord.getInstance().getModulesConfiguration();
      this.pluginManager.registerCommand(null, new CommandEnd());
      this.pluginManager.registerCommand(null, new CommandBungee());
      if (modulesConfiguration.reloadEnabled) {
         this.pluginManager.registerCommand(null, new CommandReload());
      }

      if (modulesConfiguration.ipEnabled) {
         this.pluginManager.registerCommand(null, new CommandIP());
      }

      if (modulesConfiguration.permsEnabled) {
         this.pluginManager.registerCommand(null, new CommandPerms());
      }

      if (modulesConfiguration.alertEnabled) {
         this.pluginManager.registerCommand(null, new CommandAlert());
         this.pluginManager.registerCommand(null, new CommandAlertRaw());
      }

      if (modulesConfiguration.findEnabled) {
         this.pluginManager.registerCommand(null, new CommandFind());
      }

      if (modulesConfiguration.listEnabled) {
         this.pluginManager.registerCommand(null, new CommandList());
      }

      if (modulesConfiguration.sendEnabled) {
         this.pluginManager.registerCommand(null, new CommandSend());
      }

      if (modulesConfiguration.serverEnabled) {
         this.pluginManager.registerCommand(null, new CommandServer());
      }

      if (modulesConfiguration.reconnectEnabled) {
         for (ListenerInfo info : this.getConfig().getListeners()) {
            if (!info.isForceDefault() && this.getReconnectHandler() == null) {
               this.setReconnectHandler(new YamlReconnectHandler());
               break;
            }
         }
      }

      FlameCordCommand flameCordCommand = new FlameCordCommand(this);
      this.pluginManager.registerCommand(null, flameCordCommand);
      this.pluginManager.registerCommand(null, new BungeePluginsCommand());
      this.pluginManager.registerCommand(null, new BungeeIPCommand());
      this.pluginManager.registerCommand(null, new BungeeKickCommand());
      if (Balancer.isEnabled() && Balancer.isUseLobbyCommand()) {
         this.pluginManager.registerCommand(null, new LobbyCommand());
      }

      new Thread(new StatsTask(flameCordCommand.getStatsCommand(), FlameCord.getInstance().getStatsData(), FlameCord.getInstance().getMessagesConfiguration()))
         .start();
   }

   @Generated
   public Configuration getConfig() {
      return this.config;
   }

   @Generated
   @Override
   public PluginManager getPluginManager() {
      return this.pluginManager;
   }

   @Generated
   @Override
   public ReconnectHandler getReconnectHandler() {
      return this.reconnectHandler;
   }

   @Generated
   @Override
   public void setReconnectHandler(ReconnectHandler reconnectHandler) {
      this.reconnectHandler = reconnectHandler;
   }

   @Generated
   @Override
   public ConfigurationAdapter getConfigurationAdapter() {
      return this.configurationAdapter;
   }

   @Generated
   @Override
   public void setConfigurationAdapter(ConfigurationAdapter configurationAdapter) {
      this.configurationAdapter = configurationAdapter;
   }

   @Generated
   @Override
   public File getPluginsFolder() {
      return this.pluginsFolder;
   }

   @Generated
   public BungeeScheduler getScheduler() {
      return this.scheduler;
   }

   @Generated
   @Override
   public Logger getLogger() {
      return this.logger;
   }

   @Generated
   public ConnectionThrottle getConnectionThrottle() {
      return this.connectionThrottle;
   }
}
