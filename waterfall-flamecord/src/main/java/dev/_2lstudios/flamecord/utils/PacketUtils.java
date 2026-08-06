package dev._2lstudios.flamecord.utils;

import dev._2lstudios.flamecord.FlameCord;
import dev._2lstudios.flamecord.antibot.cached.CachedCaptcha;
import dev._2lstudios.flamecord.antibot.cached.CachedExpPackets;
import dev._2lstudios.flamecord.antibot.cached.CachedMessage;
import dev._2lstudios.flamecord.antibot.cached.CachedPacket;
import dev._2lstudios.flamecord.antibot.cached.CachedPacketType;
import dev._2lstudios.flamecord.antibot.cached.CachedRegistryData;
import dev._2lstudios.flamecord.antibot.cached.CachedTitle;
import dev._2lstudios.flamecord.packets.DefaultSpawnPosition;
import dev._2lstudios.flamecord.packets.EmptyChunkPacket;
import dev._2lstudios.flamecord.packets.JoinGame;
import dev._2lstudios.flamecord.packets.PlayerAbilities;
import dev._2lstudios.flamecord.packets.PlayerPositionAndLook;
import dev._2lstudios.flamecord.packets.SetExp;
import dev._2lstudios.flamecord.packets.SetSlot;
import dev._2lstudios.flamecord.packets.TimeUpdate;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.Channel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;
import net.md_5.bungee.protocol.packet.FinishConfiguration;
import net.md_5.bungee.protocol.packet.GameState;
import net.md_5.bungee.protocol.packet.KeepAlive;
import net.md_5.bungee.protocol.packet.Kick;
import net.md_5.bungee.protocol.packet.PluginMessage;

public class PacketUtils {
   public static final CachedCaptcha captchas = new CachedCaptcha();
   public static final List<CachedPacket> chunksPackets = new ArrayList<>();
   private static final Map<PacketUtils.KickType, CachedPacket> kickMessagesGame = new HashMap<>(3);
   private static final Map<PacketUtils.KickType, CachedPacket> kickMessagesLogin = new HashMap<>(4);
   private static final Map<Integer, CachedRegistryData> configurationRegistry = new HashMap<>();
   public static int PROTOCOLS_COUNT = ProtocolConstants.SUPPORTED_VERSION_IDS.size();
   public static int CLIENTID = new Random().nextInt(2147483547) + 50;
   public static int KEEPALIVE_ID = 9876;
   public static CachedExpPackets expPackets;
   private static final Map<CachedPacketType, CachedPacket> cachedPackets = new EnumMap<>(CachedPacketType.class);
   public static final Map<CachedPacketType, CachedTitle> titles = new EnumMap<>(CachedPacketType.class);
   public static final Map<CachedPacketType, CachedMessage> messages = new EnumMap<>(CachedPacketType.class);
   private static int[] VERSION_REWRITE = new int[1024];

   public static ByteBuf createPacket(DefinedPacket packet, Protocol protocol, int id, int protocolVersion) {
      ByteBuf tempBuffer = ByteBufAllocator.DEFAULT.buffer();
      DefinedPacket.writeVarInt(id, tempBuffer);
      if (protocol == null) {
         packet.write(tempBuffer, Direction.TO_CLIENT, protocolVersion);
      } else {
         packet.write(tempBuffer, protocol, Direction.TO_CLIENT, protocolVersion);
      }

      byte[] bytes = new byte[tempBuffer.readableBytes()];
      tempBuffer.readBytes(bytes);
      tempBuffer.release();
      return ByteBufAllocator.DEFAULT.buffer().writeBytes(bytes);
   }

   public static ByteBuf createPacket(DefinedPacket packet, int id, int protocolVersion) {
      return createPacket(packet, null, id, protocolVersion);
   }

   public static void release() {
      if (expPackets != null) {
         expPackets.release();
      }

      for (CachedPacket packet : cachedPackets.values()) {
         if (packet != null) {
            packet.release();
         }
      }

      for (CachedTitle title : titles.values()) {
         if (title != null) {
            title.release();
         }
      }

      for (CachedPacket packetx : kickMessagesGame.values()) {
         packetx.release();
      }

      for (CachedMessage message : messages.values()) {
         if (message != null) {
            message.release();
         }
      }

      for (CachedRegistryData packets : configurationRegistry.values()) {
         packets.release();
      }

      captchas.releaseAndClear();
   }

   public static void init() {
      Arrays.fill(VERSION_REWRITE, -1);
      int i = 0;

      while (i < ProtocolConstants.SUPPORTED_VERSION_IDS.size()) {
         int version = ProtocolConstants.SUPPORTED_VERSION_IDS.get(i);
         VERSION_REWRITE[version] = i++;
      }

      release();
      kickMessagesGame.clear();
      expPackets = new CachedExpPackets();
      titles.put(
         CachedPacketType.CHECK_IN_PROGRESS_TITLE, new CachedTitle(ProxyServer.getInstance().getTranslation("antibot_limbo_check_in_progress"), 5, 90, 15)
      );
      titles.put(CachedPacketType.ENTER_CAPTCHA_TITLE, new CachedTitle(ProxyServer.getInstance().getTranslation("antibot_limbo_enter_captcha"), 5, 35, 10));
      titles.put(CachedPacketType.CHECK_COMPLETED_TYPE, new CachedTitle(ProxyServer.getInstance().getTranslation("antibot_limbo_check_completed"), 5, 20, 10));
      i = FlameCord.getInstance().getFlameCordConfiguration().getAntibotLimboDimension();
      Dimension dimension = i == 2 ? Dimension.THE_END : (i == 1 ? Dimension.THE_NETHER : Dimension.OVERWORLD);
      EnumMap<CachedPacketType, DefinedPacket> packets = new EnumMap<>(CachedPacketType.class);
      packets.put(CachedPacketType.LOGIN, new JoinGame(CLIENTID, dimension));
      packets.put(CachedPacketType.TIME, new TimeUpdate(1L, 23700L));
      packets.put(CachedPacketType.PLAYERABILITIES, new PlayerAbilities((byte)6, 0.0F, 0.0F));
      packets.put(CachedPacketType.PLAYERPOSANDLOOK_CAPTCHA, new PlayerPositionAndLook(7.0, 120.0, 7.0, 90.0F, 38.0F, 9876, false));
      packets.put(CachedPacketType.SETSLOT_MAP, new SetSlot(0, 36, 358, 1, 0));
      packets.put(CachedPacketType.SETSLOT_RESET, new SetSlot(0, 36, -1, 0, 0));
      packets.put(CachedPacketType.KEEPALIVE, new KeepAlive(KEEPALIVE_ID));
      packets.put(CachedPacketType.PLAYERPOSANDLOOK, new PlayerPositionAndLook(7.0, 120.0, 7.0, 90.0F, 10.0F, 9876, false));
      packets.put(CachedPacketType.SETEXP_RESET, new SetExp(0.0F, 0, 0));
      packets.put(CachedPacketType.BRAND, createBrand(false));
      packets.put(CachedPacketType.BRAND_MODERN, createBrand(true));
      packets.put(CachedPacketType.DEFAULT_SPAWN_POSITION, new DefaultSpawnPosition(7, 120, 7, 123.0F));
      packets.put(CachedPacketType.FINISH_CONFIGURATION, new FinishConfiguration());
      packets.put(CachedPacketType.GAME_STATE, new GameState((short)13, 0.0F));

      for (Entry<CachedPacketType, DefinedPacket> entry : packets.entrySet()) {
         cachedPackets.put(
            entry.getKey(), new CachedPacket(entry.getValue(), Protocol.BOTFILTER, Protocol.BOTFILTER_CONFIGURATION, Protocol.GAME, Protocol.CONFIGURATION)
         );
      }

      for (int version : Arrays.asList(764, 765, 766, 767, 768, 769, 770, 771, 772, 773, 774)) {
         configurationRegistry.put(version, new CachedRegistryData(dimension, version));
      }

      if (chunksPackets.isEmpty()) {
         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               chunksPackets.add(new CachedPacket(new EmptyChunkPacket(x, z), Protocol.BOTFILTER));
            }
         }
      }

      messages.put(CachedPacketType.CAPTCHA_FAILED_2_MSG, new CachedMessage(ProxyServer.getInstance().getTranslation("antibot_limbo_wrong_captcha")));
      messages.put(CachedPacketType.CAPTCHA_FAILED_1_MSG, new CachedMessage(ProxyServer.getInstance().getTranslation("antibot_limbo_wrong_captcha")));
      messages.put(CachedPacketType.CHECKING_MSG, new CachedMessage(ProxyServer.getInstance().getTranslation("antibot_limbo_wait_verification")));
      messages.put(CachedPacketType.CHECKING_CAPTCHA_MSG, new CachedMessage(ProxyServer.getInstance().getTranslation("antibot_limbo_enter_number")));
      messages.put(CachedPacketType.CHECK_SUS_MSG, new CachedMessage(ProxyServer.getInstance().getTranslation("antibot_limbo_verification_passed")));
      Protocol kickGame = Protocol.GAME;
      Protocol kickLogin = Protocol.LOGIN;
      CachedPacket failedMessage = new CachedPacket(createKickPacket(ProxyServer.getInstance().getTranslation("antibot_limbo_kick")), kickGame);
      kickMessagesGame.put(
         PacketUtils.KickType.PING, new CachedPacket(createKickPacket(ProxyServer.getInstance().getTranslation("antibot_limbo_high_latency")), kickGame)
      );
      kickMessagesGame.put(PacketUtils.KickType.FAILED_CAPTCHA, failedMessage);
      kickMessagesGame.put(PacketUtils.KickType.FAILED_FALLING, failedMessage);
      kickMessagesGame.put(PacketUtils.KickType.TIMED_OUT, failedMessage);
      kickMessagesGame.put(
         PacketUtils.KickType.BIG_PACKET,
         new CachedPacket(createKickPacket(ProxyServer.getInstance().getTranslation("antibot_limbo_too_big_packet")), kickGame)
      );
      kickMessagesLogin.put(
         PacketUtils.KickType.PING,
         new CachedPacket(createKickPacket(String.join("", ProxyServer.getInstance().getTranslation("antibot_limbo_requires_ping"))), kickLogin)
      );
      kickMessagesLogin.put(
         PacketUtils.KickType.MANYCHECKS,
         new CachedPacket(createKickPacket(ProxyServer.getInstance().getTranslation("antibot_limbo_too_many_checks")), kickLogin)
      );
   }

   private static DefinedPacket createKickPacket(String message) {
      return new Kick(TextComponent.fromLegacy(message));
   }

   private static PluginMessage createBrand(boolean modern) {
      String text = ProxyServer.getInstance().getName() + " (" + ProxyServer.getInstance().getVersion() + ")";
      String channel = modern ? "minecraft:brand" : "MC|Brand";
      ByteBuf brand = ByteBufAllocator.DEFAULT.heapBuffer();
      DefinedPacket.writeString(text, brand);
      PluginMessage packet = new PluginMessage(channel, DefinedPacket.toArray(brand), false);
      brand.release();
      return packet;
   }

   public static int getPacketId(DefinedPacket packet, int version, Protocol protocol) {
      try {
         return protocol.TO_CLIENT.getId((Class<? extends DefinedPacket>)packet.getClass(), version);
      } catch (Exception var4) {
         System.out.println("No ID found for packet " + packet.getClass() + " for version " + version + " protocol " + protocol);
         return -1;
      }
   }

   public static Protocol findProtocolContainsPacket(DefinedPacket packet, int version, Protocol... protocols) {
      for (Protocol protocol : protocols) {
         try {
            protocol.TO_CLIENT.getId((Class<? extends DefinedPacket>)packet.getClass(), version);
            return protocol;
         } catch (Exception var8) {
         }
      }

      return null;
   }

   public static void releaseByteBuf(ByteBuf buf) {
      if (buf != null && buf.refCnt() != 0) {
         while (buf.refCnt() != 0) {
            buf.release();
         }
      }
   }

   public static void fillPackets(Map<Integer, ByteBuf> bufs, DefinedPacket packet, Protocol... protocols) {
      if (packet != null) {
         for (int version : ProtocolConstants.SUPPORTED_VERSION_IDS) {
            Protocol protocol = findProtocolContainsPacket(packet, version, protocols);
            if (protocol != null) {
               int id = getPacketId(packet, version, protocol);
               if (id != -1) {
                  if (bufs.containsKey(version)) {
                     System.out.println("===> Duplicated Packet Detected <===");
                     System.out.println("Packet Class: " + packet.getClass().getName());
                     System.out.println("Protocol Version: " + version);
                     System.out.println("Packet ID: " + id);
                     System.out.println("Protocol: " + protocol.getClass().getName());
                  } else {
                     bufs.put(version, createPacket(packet, protocol, id, version));
                  }
               }
            }
         }
      }
   }

   public static void fillArray(ByteBuf[] buffer, DefinedPacket packet, Protocol... protocols) {
      fillArray(buffer, packet, 0, Integer.MAX_VALUE, protocols);
   }

   public static void fillArray(ByteBuf[] buffer, DefinedPacket packet, int from, int to, Protocol... protocols) {
      if (packet != null) {
         int oldPacketId = -1;
         ByteBuf oldBuf = null;

         for (int version : ProtocolConstants.SUPPORTED_VERSION_IDS) {
            if (version >= from && version <= to) {
               int versionRewrited = rewriteVersion(version);
               Protocol protocol = findProtocolContainsPacket(packet, version, protocols);
               if (protocol != null) {
                  int newPacketId = getPacketId(packet, version, protocol);
                  if (newPacketId != -1) {
                     if (newPacketId != oldPacketId) {
                        oldPacketId = newPacketId;
                        oldBuf = createPacket(packet, protocol, newPacketId, version);
                        buffer[versionRewrited] = oldBuf;
                     } else {
                        ByteBuf newBuf = createPacket(packet, protocol, oldPacketId, version);
                        if (newBuf.equals(oldBuf)) {
                           buffer[versionRewrited] = oldBuf;
                           newBuf.release();
                        } else {
                           oldBuf = newBuf;
                           buffer[versionRewrited] = newBuf;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static int rewriteVersion(int version) {
      int rewritten = VERSION_REWRITE[version];
      if (rewritten == -1) {
         throw new IllegalArgumentException("Version is not supported");
      } else {
         return rewritten;
      }
   }

   public static void configure(Channel channel, int version) {
      if (version >= 764) {
         if (!configurationRegistry.containsKey(version)) {
            throw new IllegalArgumentException("Version " + version + " is not supported");
         }

         configurationRegistry.get(version).write(channel);
         channel.write(getCachedPacket(CachedPacketType.FINISH_CONFIGURATION).get(version), channel.voidPromise());
      }

      channel.flush();
   }

   public static void spawnPlayer(Channel channel, int version, boolean disableFall, boolean captcha) {
      channel.write(getCachedPacket(CachedPacketType.LOGIN).get(version), channel.voidPromise());
      channel.write(getCachedPacket(version >= 393 ? CachedPacketType.BRAND_MODERN : CachedPacketType.BRAND).get(version), channel.voidPromise());
      if (version >= 765) {
         channel.write(getCachedPacket(CachedPacketType.GAME_STATE).get(version), channel.voidPromise());
      }

      for (CachedPacket cachedPacket : chunksPackets) {
         channel.write(cachedPacket.get(version), channel.voidPromise());
      }

      if (disableFall) {
         channel.write(getCachedPacket(CachedPacketType.PLAYERABILITIES).get(version), channel.voidPromise());
      }

      channel.write(getCachedPacket(CachedPacketType.DEFAULT_SPAWN_POSITION).get(version), channel.voidPromise());
      if (captcha) {
         channel.write(getCachedPacket(CachedPacketType.PLAYERPOSANDLOOK_CAPTCHA).get(version), channel.voidPromise());
      } else {
         channel.write(getCachedPacket(CachedPacketType.PLAYERPOSANDLOOK).get(version), channel.voidPromise());
      }

      channel.write(getCachedPacket(CachedPacketType.TIME).get(version), channel.voidPromise());
      channel.flush();
   }

   public static void kickPlayer(PacketUtils.KickType kick, Protocol protocol, ChannelWrapper wrapper, int version) {
      if (wrapper.getHandle().isActive() && !wrapper.isClosed() && !wrapper.isClosing()) {
         if (protocol == Protocol.GAME) {
            wrapper.close(kickMessagesGame.get(kick).get(version));
         } else {
            wrapper.close(kickMessagesLogin.get(kick).get(version));
         }
      }
   }

   public static CachedPacket getCachedPacket(CachedPacketType type) {
      return cachedPackets.get(type);
   }

   public static enum KickType {
      MANYCHECKS,
      FAILED_CAPTCHA,
      FAILED_FALLING,
      TIMED_OUT,
      LEAVED,
      BIG_PACKET,
      PING;
   }
}
