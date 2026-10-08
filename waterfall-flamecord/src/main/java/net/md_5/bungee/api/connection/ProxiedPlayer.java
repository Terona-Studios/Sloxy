package net.md_5.bungee.api.connection;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.md_5.bungee.api.Callback;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ServerConnectRequest;
import net.md_5.bungee.api.ServerLink;
import net.md_5.bungee.api.SkinConfiguration;
import net.md_5.bungee.api.Title;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.dialog.Dialog;
import net.md_5.bungee.api.event.ServerConnectEvent.Reason;
import net.md_5.bungee.api.score.Scoreboard;

public interface ProxiedPlayer extends Connection, CommandSender {
   String getDisplayName();

   void setDisplayName(String var1);

   void sendMessage(ChatMessageType var1, BaseComponent... var2);

   void sendMessage(ChatMessageType var1, BaseComponent var2);

   void sendMessage(UUID var1, BaseComponent... var2);

   void sendMessage(UUID var1, BaseComponent var2);

   void connect(ServerInfo var1);

   void connect(ServerInfo var1, Reason var2);

   void connect(ServerInfo var1, Callback<Boolean> var2);

   void connect(ServerInfo var1, Callback<Boolean> var2, boolean var3);

   void connect(ServerInfo var1, Callback<Boolean> var2, boolean var3, int var4);

   void connect(ServerInfo var1, Callback<Boolean> var2, Reason var3);

   void connect(ServerInfo var1, Callback<Boolean> var2, boolean var3, Reason var4, int var5);

   void connect(ServerConnectRequest var1);

   Server getServer();

   int getPing();

   void sendData(String var1, byte[] var2);

   PendingConnection getPendingConnection();

   void chat(String var1);

   ServerInfo getReconnectServer();

   void setReconnectServer(ServerInfo var1);

   @Deprecated
   String getUUID();

   UUID getUniqueId();

   Locale getLocale();

   byte getViewDistance();

   ProxiedPlayer.ChatMode getChatMode();

   boolean hasChatColors();

   SkinConfiguration getSkinParts();

   ProxiedPlayer.MainHand getMainHand();

   void setTabHeader(BaseComponent var1, BaseComponent var2);

   void setTabHeader(BaseComponent[] var1, BaseComponent[] var2);

   void resetTabHeader();

   void sendTitle(Title var1);

   boolean isForgeUser();

   Map<String, String> getModList();

   @Deprecated
   Scoreboard getScoreboard();

   CompletableFuture<byte[]> retrieveCookie(String var1);

   void storeCookie(String var1, byte[] var2);

   void transfer(String var1, int var2);

   String getClientBrand();

   void clearDialog();

   void showDialog(Dialog var1);

   void sendServerLinks(List<ServerLink> var1);

   /**
    * Sends a resource pack to this player. {@code hash} is the pack's SHA-1
    * (40 lowercase hex chars), or empty if unknown. {@code uuid} identifies
    * the pack on 1.20.3+ clients; a random one is used if null. {@code prompt}
    * is shown alongside the accept/decline dialog and may be null.
    * Not supported on clients older than 1.8 (protocol 47) - throws
    * {@link IllegalStateException} in that case.
    */
   void setResourcePack(String var1, String var2, boolean var3, UUID var4, BaseComponent var5);

   public static enum ChatMode {
      SHOWN,
      COMMANDS_ONLY,
      HIDDEN;
   }

   public static enum MainHand {
      LEFT,
      RIGHT;
   }
}
