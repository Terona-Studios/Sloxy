package dev._2lstudios.flamecord.antibot.handlers;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.LimboFilter;
import dev._2lstudios.flamecord.antibot.cached.CachedCaptcha;
import dev._2lstudios.flamecord.antibot.cached.CachedPacketType;
import dev._2lstudios.flamecord.utils.IPUtils;
import dev._2lstudios.flamecord.utils.PacketUtils;
import dev._2lstudios.flamecord.utils.Util;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import lombok.Generated;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.compress.PacketDecompressor;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.protocol.PacketWrapper;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.packet.Chat;
import net.md_5.bungee.protocol.packet.ClientChat;
import net.md_5.bungee.protocol.packet.ClientSettings;
import net.md_5.bungee.protocol.packet.FinishConfiguration;
import net.md_5.bungee.protocol.packet.KeepAlive;
import net.md_5.bungee.protocol.packet.LoginAcknowledged;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.protocol.packet.SetCompression;

public class LimboHandler extends MoveHandler {
   private static final double MAX_MOVEMENT_DIFFERENCE = 0.1;
   private final String name;
   private final String ip;
   private final int version;
   private UserConnection userConnection;
   private LimboFilter.CheckState state = LimboFilter.CheckState.CAPTCHA_POSITION;
   private Channel channel;
   private ChannelWrapper ch;
   private String captchaAnswer;
   private int aticks = 0;
   private int sentPings = 0;
   private int attemps = 3;
   private long joinTime = System.currentTimeMillis();
   private long lastSend = 0L;
   private long totalping = 9999L;
   private boolean markDisconnected = false;
   private int pluginMessagesBytes = 0;
   private boolean checkStarted;
   private boolean repeat = true;
   private long lastMessageSent = 0L;

   public LimboHandler(UserConnection userConnection) {
      super(userConnection);
      this.name = userConnection.getName();
      this.channel = userConnection.getCh().getHandle();
      this.ch = userConnection.getCh();
      this.userConnection = userConnection;
      this.version = userConnection.getPendingConnection().getVersion();
      this.userConnection.setClientEntityId(PacketUtils.CLIENTID);
      this.userConnection.setDimension(0);
      this.ip = IPUtils.getAddress(this.userConnection).getHostAddress();
   }

   public void spawn() {
      this.checkStarted = true;
      if (this.state == LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED) {
         PacketUtils.spawnPlayer(this.channel, this.userConnection.getPendingConnection().getVersion(), false, false);
         PacketUtils.titles.get(CachedPacketType.CHECK_IN_PROGRESS_TITLE).writeTitle(this.channel, this.version);
      } else {
         PacketUtils.spawnPlayer(this.channel, this.userConnection.getPendingConnection().getVersion(), this.state == LimboFilter.CheckState.ONLY_CAPTCHA, true);
         this.sendCaptcha();
         PacketUtils.titles.get(CachedPacketType.ENTER_CAPTCHA_TITLE).writeTitle(this.channel, this.version);
      }

      this.sendPing();
      if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotLimboLog()) {
         FlameCord.getInstance().getLoggerWrapper().info("Player (" + this.name + "|" + this.ip + ") connected to limbo");
      }
   }

   @Override
   public void exception(Throwable t) throws Exception {
      this.markDisconnected = true;
      if (this.state == LimboFilter.CheckState.FAILED) {
         if (this.channel != null) {
            this.channel.close();
         }
      } else {
         this.userConnection.disconnect(Util.exception(t));
      }

      this.disconnected();
   }

   @Override
   public void handle(PacketWrapper packet) throws Exception {
      if (packet.packet == null && packet.buf.readableBytes() > 2048) {
         this.failed(PacketUtils.KickType.BIG_PACKET, "Sent packet larger than 2048 bytes (" + packet.buf.readableBytes() + ")");
      }
   }

   @Override
   public void disconnected(ChannelWrapper channel) throws Exception {
      switch (this.state) {
         case ONLY_CAPTCHA:
         case ONLY_POSITION:
         case CAPTCHA_POSITION:
            if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotLimboLog()) {
               FlameCord.getInstance().getLoggerWrapper().info("Player (" + this.name + "|" + this.ip + ") left the limbo");
            }
         default:
            LimboFilter.removeConnection(null, this);
            this.disconnected();
      }
   }

   @Override
   public void handlerChanged() {
      this.disconnected();
   }

   private void disconnected() {
      this.channel = null;
      this.userConnection = null;
   }

   public void completeCheck() {
      if (System.currentTimeMillis() - this.joinTime < LimboFilter.TOTAL_TIME && this.state != LimboFilter.CheckState.ONLY_CAPTCHA) {
         if (this.state == LimboFilter.CheckState.CAPTCHA_POSITION && this.aticks < LimboFilter.TOTAL_TICKS) {
            this.channel.writeAndFlush(PacketUtils.getCachedPacket(CachedPacketType.SETSLOT_RESET).get(this.version), this.channel.voidPromise());
            this.state = LimboFilter.CheckState.ONLY_POSITION;
         } else if (this.state == LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED) {
            this.changeStateToCaptcha();
         } else {
            this.failed(PacketUtils.KickType.FAILED_FALLING, "Too fast check passed");
         }
      } else {
         if (this.lastSend != 0L) {
            int var10000 = this.sentPings - 1;
         }

         this.state = LimboFilter.CheckState.SUCCESSFULLY;
         PacketUtils.titles.get(CachedPacketType.CHECK_COMPLETED_TYPE).writeTitle(this.channel, this.version);
         this.channel.flush();
         LimboFilter.removeConnection(null, this);
         this.sendMessage(CachedPacketType.CHECK_SUS_MSG);
         PacketDecompressor packetDecompressor = this.channel.pipeline().get(PacketDecompressor.class);
         if (packetDecompressor != null) {
         }

         this.userConnection.setNeedLogin(false);
         this.userConnection.getPendingConnection().finishLoginWithLoginEvent(true);
         this.markDisconnected = true;
         FlameCord.getInstance().getCheckManager().getLimboCheck().addToWhitelist(this.name, this.ip);
         FlameCord.getInstance().getLoggerWrapper().info("Player (" + this.name + "|" + this.ip + ") passed limbo check");
      }
   }

   @Override
   public void onMove() {
      if (this.lastY != -1.0 && this.state != LimboFilter.CheckState.FAILED && this.state != LimboFilter.CheckState.SUCCESSFULLY && !this.onGround) {
         if (this.state == LimboFilter.CheckState.ONLY_CAPTCHA) {
            if (this.lastY != this.y && this.waitingTeleportId == -1) {
               this.resetPosition(true);
            }
         } else {
            double diff = formatDouble(this.lastY - this.y);
            if (diff == 0.0 && this.y != 120.0 && !this.repeat) {
               this.repeat = true;
            } else {
               this.repeat = false;
               if (Math.abs(diff - getSpeed(this.ticks)) > 0.1) {
                  if (this.state == LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED) {
                     this.changeStateToCaptcha();
                  } else {
                     this.failed(PacketUtils.KickType.FAILED_FALLING, "Failed position check");
                  }
               } else if (this.y <= 60.0 && this.state == LimboFilter.CheckState.CAPTCHA_POSITION && this.waitingTeleportId == -1) {
                  this.resetPosition(false);
               } else if (this.aticks >= LimboFilter.TOTAL_TICKS && this.state != LimboFilter.CheckState.CAPTCHA_POSITION) {
                  this.completeCheck();
               } else {
                  if (this.state == LimboFilter.CheckState.CAPTCHA_POSITION
                     || this.state == LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED
                     || this.state == LimboFilter.CheckState.ONLY_POSITION) {
                     ByteBuf expBuf = PacketUtils.expPackets.get(this.aticks, this.version);
                     if (expBuf != null) {
                        this.channel.writeAndFlush(expBuf, this.channel.voidPromise());
                     }
                  }

                  this.ticks++;
                  this.aticks++;
               }
            }
         }
      }
   }

   private void resetPosition(boolean disableFall) {
      if (disableFall) {
         this.channel.write(PacketUtils.getCachedPacket(CachedPacketType.PLAYERABILITIES).get(this.version), this.channel.voidPromise());
      }

      this.waitingTeleportId = 9876;
      this.channel.writeAndFlush(PacketUtils.getCachedPacket(CachedPacketType.PLAYERPOSANDLOOK_CAPTCHA).get(this.version), this.channel.voidPromise());
   }

   @Override
   public void handle(Chat chat) throws Exception {
      this.handleChat(chat.getMessage());
   }

   @Override
   public void handle(LoginAcknowledged loginAcknowledged) throws Exception {
      this.userConnection.getCh().setDecodeProtocol(Protocol.CONFIGURATION);
      PacketUtils.configure(this.channel, this.version);
   }

   @Override
   public void handle(FinishConfiguration finishConfiguration) throws Exception {
      this.userConnection.getCh().setDecodeProtocol(Protocol.BOTFILTER);
      this.spawn();
   }

   @Override
   public void handle(ClientChat chat) throws Exception {
      this.handleChat(chat.getMessage());
   }

   private void handleChat(String message) {
      if (this.state != LimboFilter.CheckState.CAPTCHA_ON_POSITION_FAILED) {
         if (message.length() > 256) {
            this.failed(PacketUtils.KickType.FAILED_CAPTCHA, "Too long message");
            return;
         }

         if (message.replace("/", "").equals(this.captchaAnswer)) {
            this.setState(LimboFilter.CheckState.ONLY_POSITION);
         } else if (--this.attemps != 0) {
            this.sendMessage(this.attemps == 2 ? CachedPacketType.CAPTCHA_FAILED_2_MSG : CachedPacketType.CAPTCHA_FAILED_1_MSG);
            this.sendCaptcha();
         } else {
            this.failed(PacketUtils.KickType.FAILED_CAPTCHA, "Failed captcha check");
         }
      }
   }

   @Override
   public void handle(ClientSettings settings) throws Exception {
      this.userConnection.setSettings(settings);
   }

   @Override
   public void handle(KeepAlive keepAlive) throws Exception {
      if (keepAlive.getRandomId() == PacketUtils.KEEPALIVE_ID) {
         if (this.lastSend == 0L) {
            this.failed(PacketUtils.KickType.PING, "Tried send fake ping");
            return;
         }

         long ping = System.currentTimeMillis() - this.lastSend;
         this.totalping = this.totalping == 9999L ? ping : this.totalping + ping;
         this.lastSend = 0L;
      }
   }

   @Override
   public void handle(PluginMessage pluginMessage) throws Exception {
      this.pluginMessagesBytes = this.pluginMessagesBytes + pluginMessage.getTag().length() * 4;
      this.pluginMessagesBytes = this.pluginMessagesBytes + pluginMessage.getData().length;
      if (this.pluginMessagesBytes > 160000) {
         this.failed(PacketUtils.KickType.BIG_PACKET, "Bad PluginMessage's");
      } else {
         this.userConnection.getPendingConnection().relayMessage0(pluginMessage);
      }
   }

   @Override
   public void handle(SetCompression setCompression) throws Exception {
      this.ch.setCompressionThreshold(setCompression.getThreshold());
   }

   public void sendPing() {
      if (this.lastSend == 0L && this.state != LimboFilter.CheckState.FAILED && this.state != LimboFilter.CheckState.SUCCESSFULLY) {
         this.lastSend = System.currentTimeMillis();
         this.sentPings++;
         this.channel.writeAndFlush(PacketUtils.getCachedPacket(CachedPacketType.KEEPALIVE).get(this.version));
      }
   }

   private void sendCaptcha() {
      CachedCaptcha.CaptchaHolder captchaHolder = PacketUtils.captchas.randomCaptcha();
      if (captchaHolder != null) {
         this.captchaAnswer = captchaHolder.getAnswer();
         this.channel.write(PacketUtils.getCachedPacket(CachedPacketType.SETSLOT_MAP).get(this.version), this.channel.voidPromise());
         captchaHolder.write(this.channel, this.version, true);
      }
   }

   private void changeStateToCaptcha() {
      this.state = LimboFilter.CheckState.ONLY_CAPTCHA;
      this.joinTime = System.currentTimeMillis() + 3500L;
      this.channel.write(PacketUtils.getCachedPacket(CachedPacketType.SETEXP_RESET).get(this.version), this.channel.voidPromise());
      PacketUtils.titles.get(CachedPacketType.ENTER_CAPTCHA_TITLE).writeTitle(this.channel, this.version);
      this.resetPosition(true);
      this.sendCaptcha();
   }

   public String getName() {
      return this.name.toLowerCase();
   }

   public boolean isConnected() {
      return this.userConnection != null && this.channel != null && !this.markDisconnected && this.userConnection.isConnected();
   }

   public void failed(PacketUtils.KickType type, String kickMessage) {
      this.state = LimboFilter.CheckState.FAILED;
      FlameCord.getInstance().getBlockedPlayersNotifier().recordBlocked(this.name != null ? this.name : this.ip);
      PacketUtils.kickPlayer(type, Protocol.GAME, this.userConnection.getCh(), this.version);
      this.markDisconnected = true;
      if (FlameCord.getInstance().getFlameCordConfiguration().isAntibotLimboLog()) {
         FlameCord.getInstance().getLoggerWrapper().info("Player (" + this.name + "|" + this.ip + ") check failed: " + kickMessage);
      }
   }

   public void sendMessage(CachedPacketType type) {
      PacketUtils.messages.get(type).write(this.getChannel(), this.getVersion());
      this.getChannel().flush();
   }

   @Override
   public String toString() {
      return "[" + this.name + "|" + this.ip + "] <-> Limbo";
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof LimboHandler other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$name = this.getName();
         Object other$name = other.getName();
         return this$name == null ? other$name == null : this$name.equals(other$name);
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof LimboHandler;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $name = this.getName();
      return result * 59 + ($name == null ? 43 : $name.hashCode());
   }

   @Generated
   public int getVersion() {
      return this.version;
   }

   @Generated
   public UserConnection getUserConnection() {
      return this.userConnection;
   }

   @Generated
   public LimboFilter.CheckState getState() {
      return this.state;
   }

   @Generated
   public void setState(LimboFilter.CheckState state) {
      this.state = state;
   }

   @Generated
   public Channel getChannel() {
      return this.channel;
   }

   @Generated
   public long getJoinTime() {
      return this.joinTime;
   }

   @Generated
   public boolean isCheckStarted() {
      return this.checkStarted;
   }

   @Generated
   public long getLastMessageSent() {
      return this.lastMessageSent;
   }

   @Generated
   public void setLastMessageSent(long lastMessageSent) {
      this.lastMessageSent = lastMessageSent;
   }
}
