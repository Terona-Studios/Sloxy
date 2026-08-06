package dev._2lstudios.flamecord.antibot.cached;

import dev._2lstudios.flamecord.utils.PacketUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.packet.Subtitle;
import net.md_5.bungee.protocol.packet.Title;
import net.md_5.bungee.protocol.packet.TitleTimes;
import net.md_5.bungee.protocol.packet.Title.Action;

public class CachedTitle {
   private ByteBuf[] times;
   private ByteBuf[] title;
   private ByteBuf[] subtitle;

   public CachedTitle(String raw, int in, int stay, int out) {
      if (!raw.isEmpty()) {
         String[] titles = raw.split("%nl%");
         String titleText = titles[0];
         String subtitleText = titles.length == 2 ? titles[1] : null;
         if (!titleText.isEmpty()) {
            this.initializeTitle(titleText);
         }

         if (subtitleText != null && !subtitleText.isEmpty()) {
            this.initializeSubtitle(subtitleText);
         }

         if (this.title != null || this.subtitle != null) {
            this.initializeTimes(in, stay, out);
         }
      }
   }

   private void initializeTitle(String titleText) {
      this.title = new ByteBuf[PacketUtils.PROTOCOLS_COUNT];
      Title titlePacket = new Title();
      titlePacket.setAction(Action.TITLE);
      titlePacket.setText(TextComponent.fromLegacy(ChatColor.translateAlternateColorCodes('&', titleText)));
      PacketUtils.fillArray(this.title, titlePacket, Protocol.GAME);
   }

   private void initializeSubtitle(String subtitleText) {
      this.subtitle = new ByteBuf[PacketUtils.PROTOCOLS_COUNT];
      Title subTitlePacket = new Title();
      subTitlePacket.setAction(Action.SUBTITLE);
      subTitlePacket.setText(TextComponent.fromLegacy(ChatColor.translateAlternateColorCodes('&', subtitleText)));
      PacketUtils.fillArray(this.subtitle, subTitlePacket, 4, 754, Protocol.GAME);
      Subtitle subtitlePacket = new Subtitle();
      subtitlePacket.setText(subTitlePacket.getText());
      PacketUtils.fillArray(this.subtitle, subtitlePacket, 755, ProtocolConstants.getLastSupportedProtocol(), Protocol.GAME);
   }

   private void initializeTimes(int in, int stay, int out) {
      this.times = new ByteBuf[PacketUtils.PROTOCOLS_COUNT];
      Title timesPacket = new Title();
      timesPacket.setFadeIn(in);
      timesPacket.setStay(stay);
      timesPacket.setFadeOut(out);
      timesPacket.setAction(Action.TIMES);
      PacketUtils.fillArray(this.times, timesPacket, 4, 754, Protocol.GAME);
      TitleTimes times1 = new TitleTimes();
      times1.setFadeIn(in);
      times1.setStay(stay);
      times1.setFadeOut(out);
      PacketUtils.fillArray(this.times, times1, 755, ProtocolConstants.getLastSupportedProtocol(), Protocol.GAME);
   }

   public void writeTitle(Channel channel, int version) {
      version = PacketUtils.rewriteVersion(version);
      if (this.title != null) {
         channel.write(this.title[version].retainedDuplicate());
      }

      if (this.subtitle != null) {
         channel.write(this.subtitle[version].retainedDuplicate());
      }

      if (this.times != null) {
         channel.write(this.times[version].retainedDuplicate());
      }
   }

   public void test() {
      this.releaseResources();
   }

   public void release() {
      this.releaseResources();
   }

   private void releaseResources() {
      this.releaseByteBufArray(this.title);
      this.releaseByteBufArray(this.subtitle);
      this.releaseByteBufArray(this.times);
   }

   private void releaseByteBufArray(ByteBuf[] bufferArray) {
      if (bufferArray != null) {
         for (ByteBuf buf : bufferArray) {
            PacketUtils.releaseByteBuf(buf);
         }
      }
   }
}
