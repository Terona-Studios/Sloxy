package dev._2lstudios.flamecord.antibot.cached;

import dev._2lstudios.flamecord.utils.PacketUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.packet.Chat;
import net.md_5.bungee.protocol.packet.SystemChat;

public class CachedMessage {
   private ByteBuf[] bufs = new ByteBuf[PacketUtils.PROTOCOLS_COUNT];

   public CachedMessage(String message) {
      if (message != null && !message.isEmpty()) {
         PacketUtils.fillArray(this.bufs, createMessagePacket(message, false), 4, 758, Protocol.GAME);
         PacketUtils.fillArray(this.bufs, createMessagePacket(message, true), 759, ProtocolConstants.getLastSupportedProtocol(), Protocol.GAME);
      }
   }

   private static DefinedPacket createMessagePacket(String message, boolean is119) {
      BaseComponent baseComponent = TextComponent.fromLegacy(ChatColor.translateAlternateColorCodes('&', message.replace("%nl%", "\n")));
      message = ComponentSerializer.toString(baseComponent);
      return (DefinedPacket)(is119 ? new SystemChat(baseComponent, ChatMessageType.SYSTEM.ordinal()) : new Chat(message, (byte)ChatMessageType.CHAT.ordinal()));
   }

   public void write(Channel channel, int version) {
      ByteBuf buf = this.bufs[PacketUtils.rewriteVersion(version)];
      if (buf != null) {
         channel.write(buf.retainedDuplicate());
      }
   }

   public void release() {
      for (ByteBuf buf : this.bufs) {
         PacketUtils.releaseByteBuf(buf);
      }
   }
}
