package dev._2lstudios.flamecord;

import dev._2lstudios.flamecord.packets.DefaultSpawnPosition;
import dev._2lstudios.flamecord.packets.EmptyChunkPacket;
import dev._2lstudios.flamecord.packets.JoinGame;
import dev._2lstudios.flamecord.packets.Player;
import dev._2lstudios.flamecord.packets.PlayerAbilities;
import dev._2lstudios.flamecord.packets.PlayerPosition;
import dev._2lstudios.flamecord.packets.PlayerPositionAndLook;
import dev._2lstudios.flamecord.packets.RegistryData;
import dev._2lstudios.flamecord.packets.SetExp;
import dev._2lstudios.flamecord.packets.SetSlot;
import dev._2lstudios.flamecord.packets.TeleportConfirm;
import dev._2lstudios.flamecord.packets.TimeUpdate;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.Protocol.DirectionData;
import net.md_5.bungee.protocol.Protocol.ProtocolMapping;
import net.md_5.bungee.protocol.packet.Chat;
import net.md_5.bungee.protocol.packet.ClientChat;
import net.md_5.bungee.protocol.packet.ClientSettings;
import net.md_5.bungee.protocol.packet.KeepAlive;
import net.md_5.bungee.protocol.packet.PluginMessage;

public class LimboProtocol {
   private static ProtocolMapping map(int protocol, int id) {
      return Protocol.map(protocol, id);
   }

   public static void registerConfigurationPackets(DirectionData TO_CLIENT) {
      TO_CLIENT.registerPacket(RegistryData.class, RegistryData::new, map(764, 5), map(766, 7));
   }

   public static void registerPackets(DirectionData TO_CLIENT, DirectionData TO_SERVER) {
      TO_CLIENT.registerPacket(
         JoinGame.class,
         JoinGame::new,
         map(47, 1),
         map(107, 35),
         map(393, 37),
         map(573, 38),
         map(735, 37),
         map(751, 36),
         map(755, 38),
         map(759, 35),
         map(760, 37),
         map(761, 36),
         map(762, 40),
         map(764, 41),
         map(766, 43),
         map(768, 44),
         map(770, 43),
         map(773, 48)
      );
      TO_CLIENT.registerPacket(
         TimeUpdate.class,
         TimeUpdate::new,
         map(47, 3),
         map(107, 68),
         map(335, 70),
         map(338, 71),
         map(393, 74),
         map(477, 78),
         map(573, 79),
         map(735, 78),
         map(755, 88),
         map(757, 89),
         map(760, 92),
         map(761, 90),
         map(762, 94),
         map(764, 96),
         map(765, 98),
         map(766, 100),
         map(768, 107),
         map(770, 106),
         map(773, 111)
      );
      TO_CLIENT.registerPacket(
         PlayerPositionAndLook.class,
         PlayerPositionAndLook::new,
         map(47, 8),
         map(107, 46),
         map(338, 47),
         map(393, 50),
         map(477, 53),
         map(573, 54),
         map(735, 53),
         map(751, 52),
         map(755, 56),
         map(759, 54),
         map(760, 57),
         map(761, 56),
         map(762, 60),
         map(764, 62),
         map(766, 64),
         map(768, 66),
         map(770, 65),
         map(773, 70)
      );
      TO_CLIENT.registerPacket(
         EmptyChunkPacket.class,
         EmptyChunkPacket::new,
         map(47, 33),
         map(107, 32),
         map(393, 34),
         map(477, 33),
         map(573, 34),
         map(735, 33),
         map(751, 32),
         map(755, 34),
         map(759, 31),
         map(760, 33),
         map(761, 32),
         map(762, 36),
         map(764, 37),
         map(766, 39),
         map(768, 40),
         map(770, 39),
         map(773, 44)
      );
      TO_CLIENT.registerPacket(
         SetSlot.class,
         SetSlot::new,
         map(47, 47),
         map(107, 22),
         map(393, 23),
         map(477, 22),
         map(573, 23),
         map(735, 22),
         map(751, 21),
         map(755, 22),
         map(759, 19),
         map(761, 18),
         map(762, 20),
         map(764, 21),
         map(765, 22),
         map(766, 24),
         map(767, 23),
         map(768, 26),
         map(770, 25),
         map(771, 26),
         map(773, 31)
      );
      TO_CLIENT.registerPacket(
         PlayerAbilities.class,
         PlayerAbilities::new,
         map(47, 57),
         map(107, 43),
         map(338, 44),
         map(393, 46),
         map(477, 49),
         map(573, 50),
         map(735, 49),
         map(751, 48),
         map(755, 50),
         map(759, 47),
         map(760, 49),
         map(761, 48),
         map(762, 52),
         map(764, 54),
         map(766, 56),
         map(768, 58),
         map(770, 57),
         map(773, 62)
      );
      TO_CLIENT.registerPacket(
         SetExp.class,
         SetExp::new,
         map(47, 31),
         map(107, 61),
         map(335, 63),
         map(338, 64),
         map(393, 67),
         map(477, 71),
         map(573, 72),
         map(755, 81),
         map(760, 84),
         map(761, 82),
         map(762, 86),
         map(764, 88),
         map(765, 90),
         map(766, 92),
         map(768, 97),
         map(770, 96),
         map(773, 101)
      );
      TO_CLIENT.registerPacket(
         DefaultSpawnPosition.class,
         DefaultSpawnPosition::new,
         map(47, 5),
         map(107, 67),
         map(335, 69),
         map(338, 70),
         map(393, 73),
         map(477, 77),
         map(573, 78),
         map(735, 66),
         map(755, 75),
         map(759, 74),
         map(760, 77),
         map(761, 76),
         map(762, 80),
         map(764, 82),
         map(765, 84),
         map(766, 86),
         map(768, 91),
         map(770, 90),
         map(773, 95)
      );
      TO_SERVER.registerPacket(
         ClientSettings.class,
         ClientSettings::new,
         map(47, 21),
         map(107, 4),
         map(335, 5),
         map(338, 4),
         map(477, 5),
         map(759, 7),
         map(760, 8),
         map(761, 7),
         map(762, 8),
         map(764, 9),
         map(766, 10),
         map(768, 12),
         map(771, 13)
      );
      TO_SERVER.registerPacket(TeleportConfirm.class, TeleportConfirm::new, map(107, 0));
      TO_SERVER.registerPacket(
         PlayerPositionAndLook.class,
         PlayerPositionAndLook::new,
         map(47, 6),
         map(107, 13),
         map(335, 15),
         map(338, 14),
         map(393, 17),
         map(477, 18),
         map(735, 19),
         map(755, 18),
         map(759, 20),
         map(760, 21),
         map(761, 20),
         map(762, 21),
         map(764, 23),
         map(765, 24),
         map(766, 27),
         map(768, 29),
         map(771, 30)
      );
      TO_SERVER.registerPacket(
         PlayerPosition.class,
         PlayerPosition::new,
         map(47, 4),
         map(107, 12),
         map(335, 14),
         map(338, 13),
         map(393, 16),
         map(477, 17),
         map(735, 18),
         map(755, 17),
         map(759, 19),
         map(760, 20),
         map(761, 19),
         map(762, 20),
         map(764, 22),
         map(765, 23),
         map(766, 26),
         map(768, 28),
         map(771, 29)
      );
      TO_SERVER.registerPacket(
         Player.class,
         Player::new,
         map(47, 3),
         map(107, 15),
         map(335, 13),
         map(338, 12),
         map(393, 15),
         map(477, 20),
         map(735, 21),
         map(755, 20),
         map(759, 22),
         map(760, 23),
         map(761, 22),
         map(762, 23),
         map(764, 25),
         map(765, 26),
         map(766, 29),
         map(768, 31),
         map(771, 32)
      );
      TO_SERVER.registerPacket(
         KeepAlive.class,
         KeepAlive::new,
         map(47, 0),
         map(107, 11),
         map(335, 12),
         map(338, 11),
         map(393, 14),
         map(477, 15),
         map(735, 16),
         map(755, 15),
         map(759, 17),
         map(760, 18),
         map(761, 17),
         map(762, 18),
         map(764, 20),
         map(765, 21),
         map(766, 24),
         map(768, 26),
         map(771, 27)
      );
      TO_SERVER.registerPacket(Chat.class, Chat::new, map(47, 1), map(107, 2), map(335, 3), map(338, 2), map(477, 3), map(759, -1));
      TO_SERVER.registerPacket(ClientChat.class, ClientChat::new, map(759, 4), map(760, 5), map(766, 6), map(768, 7), map(771, 8));
      TO_SERVER.registerPacket(
         PluginMessage.class,
         PluginMessage::new,
         map(47, 23),
         map(107, 9),
         map(335, 10),
         map(338, 9),
         map(393, 10),
         map(477, 11),
         map(755, 10),
         map(759, 12),
         map(760, 13),
         map(761, 12),
         map(762, 13),
         map(764, 15),
         map(765, 16),
         map(766, 18),
         map(768, 20),
         map(771, 21)
      );
   }
}
