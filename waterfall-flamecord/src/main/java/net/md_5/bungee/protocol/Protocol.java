package net.md_5.bungee.protocol;

import com.google.common.base.Preconditions;
import com.google.common.collect.Iterables;
import dev._2lstudios.flamecord.LimboProtocol;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.function.Supplier;
import lombok.Generated;
import net.md_5.bungee.protocol.packet.BossBar;
import net.md_5.bungee.protocol.packet.BundleDelimiter;
import net.md_5.bungee.protocol.packet.Chat;
import net.md_5.bungee.protocol.packet.ClearDialog;
import net.md_5.bungee.protocol.packet.ClearTitles;
import net.md_5.bungee.protocol.packet.ClientChat;
import net.md_5.bungee.protocol.packet.ClientChatAcknowledgement;
import net.md_5.bungee.protocol.packet.ClientCommand;
import net.md_5.bungee.protocol.packet.ClientSettings;
import net.md_5.bungee.protocol.packet.Commands;
import net.md_5.bungee.protocol.packet.CookieRequest;
import net.md_5.bungee.protocol.packet.CookieResponse;
import net.md_5.bungee.protocol.packet.CustomClickAction;
import net.md_5.bungee.protocol.packet.DisconnectReportDetails;
import net.md_5.bungee.protocol.packet.EncryptionRequest;
import net.md_5.bungee.protocol.packet.EncryptionResponse;
import net.md_5.bungee.protocol.packet.EntityStatus;
import net.md_5.bungee.protocol.packet.FinishConfiguration;
import net.md_5.bungee.protocol.packet.GameState;
import net.md_5.bungee.protocol.packet.Handshake;
import net.md_5.bungee.protocol.packet.KeepAlive;
import net.md_5.bungee.protocol.packet.Kick;
import net.md_5.bungee.protocol.packet.KnownPacks;
import net.md_5.bungee.protocol.packet.Login;
import net.md_5.bungee.protocol.packet.LoginAcknowledged;
import net.md_5.bungee.protocol.packet.LoginPayloadRequest;
import net.md_5.bungee.protocol.packet.LoginPayloadResponse;
import net.md_5.bungee.protocol.packet.LoginRequest;
import net.md_5.bungee.protocol.packet.LoginSuccess;
import net.md_5.bungee.protocol.packet.PingPacket;
import net.md_5.bungee.protocol.packet.PlayerListHeaderFooter;
import net.md_5.bungee.protocol.packet.PlayerListItem;
import net.md_5.bungee.protocol.packet.PlayerListItemRemove;
import net.md_5.bungee.protocol.packet.PlayerListItemUpdate;
import net.md_5.bungee.protocol.packet.PluginMessage;
import net.md_5.bungee.protocol.packet.ResourcePackResponse;
import net.md_5.bungee.protocol.packet.ResourcePackSend;
import net.md_5.bungee.protocol.packet.Respawn;
import net.md_5.bungee.protocol.packet.ScoreboardDisplay;
import net.md_5.bungee.protocol.packet.ScoreboardObjective;
import net.md_5.bungee.protocol.packet.ScoreboardScore;
import net.md_5.bungee.protocol.packet.ScoreboardScoreReset;
import net.md_5.bungee.protocol.packet.ServerData;
import net.md_5.bungee.protocol.packet.ServerLinks;
import net.md_5.bungee.protocol.packet.SetCompression;
import net.md_5.bungee.protocol.packet.ShowDialog;
import net.md_5.bungee.protocol.packet.ShowDialogDirect;
import net.md_5.bungee.protocol.packet.StartConfiguration;
import net.md_5.bungee.protocol.packet.StatusRequest;
import net.md_5.bungee.protocol.packet.StatusResponse;
import net.md_5.bungee.protocol.packet.StoreCookie;
import net.md_5.bungee.protocol.packet.Subtitle;
import net.md_5.bungee.protocol.packet.SystemChat;
import net.md_5.bungee.protocol.packet.TabCompleteRequest;
import net.md_5.bungee.protocol.packet.TabCompleteResponse;
import net.md_5.bungee.protocol.packet.Team;
import net.md_5.bungee.protocol.packet.Title;
import net.md_5.bungee.protocol.packet.TitleTimes;
import net.md_5.bungee.protocol.packet.Transfer;
import net.md_5.bungee.protocol.packet.UnsignedClientCommand;
import net.md_5.bungee.protocol.packet.ViewDistance;

public enum Protocol {
   HANDSHAKE {
      {
         this.TO_SERVER.registerPacket(Handshake.class, Handshake::new, map(4, 0));
      }
   },
   GAME {
      {
         this.TO_CLIENT.registerPacket(BundleDelimiter.class, BundleDelimiter::new, map(762, 0));
         this.TO_CLIENT
            .registerPacket(
               KeepAlive.class,
               KeepAlive::new,
               map(4, 0),
               map(107, 31),
               map(393, 33),
               map(477, 32),
               map(573, 33),
               map(735, 32),
               map(751, 31),
               map(755, 33),
               map(759, 30),
               map(760, 32),
               map(761, 31),
               map(762, 35),
               map(764, 36),
               map(766, 38),
               map(768, 39),
               map(770, 38),
               map(773, 43),
               map(775, 44)
            );
         this.TO_CLIENT
            .registerPacket(
               Login.class,
               Login::new,
               map(4, 1),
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
               map(773, 48),
               map(775, 49)
            );
         this.TO_CLIENT
            .registerPacket(
               Chat.class,
               Chat::new,
               Protocol.RegisterType.ENCODE,
               map(4, 2),
               map(107, 15),
               map(393, 14),
               map(573, 15),
               map(735, 14),
               map(755, 15),
               map(759, -1)
            );
         this.TO_CLIENT
            .registerPacket(
               Respawn.class,
               Respawn::new,
               map(4, 7),
               map(107, 51),
               map(335, 52),
               map(338, 53),
               map(393, 56),
               map(477, 58),
               map(573, 59),
               map(735, 58),
               map(751, 57),
               map(755, 61),
               map(759, 59),
               map(760, 62),
               map(761, 61),
               map(762, 65),
               map(764, 67),
               map(765, 69),
               map(766, 71),
               map(768, 76),
               map(770, 75),
               map(773, 80),
               map(775, 82)
            );
         this.TO_CLIENT
            .registerPacket(
               BossBar.class, BossBar::new, map(107, 12), map(573, 13), map(735, 12), map(755, 13), map(759, 10), map(762, 11), map(764, 10), map(770, 9)
            );
         this.TO_CLIENT
            .registerPacket(
               PlayerListItem.class,
               PlayerListItem::new,
               map(4, 56),
               map(107, 45),
               map(338, 46),
               map(393, 48),
               map(477, 51),
               map(573, 52),
               map(735, 51),
               map(751, 50),
               map(755, 54),
               map(759, 52),
               map(760, 55),
               map(761, -1)
            );
         this.TO_CLIENT
            .registerPacket(
               TabCompleteResponse.class,
               TabCompleteResponse::new,
               map(4, 58),
               map(107, 14),
               map(393, 16),
               map(573, 17),
               map(735, 16),
               map(751, 15),
               map(755, 17),
               map(759, 14),
               map(761, 13),
               map(762, 15),
               map(764, 16),
               map(770, 15)
            );
         this.TO_CLIENT
            .registerPacket(
               ScoreboardObjective.class,
               ScoreboardObjective::new,
               map(4, 59),
               map(107, 63),
               map(335, 65),
               map(338, 66),
               map(393, 69),
               map(477, 73),
               map(573, 74),
               map(755, 83),
               map(760, 86),
               map(761, 84),
               map(762, 88),
               map(764, 90),
               map(765, 92),
               map(766, 94),
               map(768, 100),
               map(770, 99),
               map(773, 104),
               map(775, 106)
            );
         this.TO_CLIENT
            .registerPacket(
               ScoreboardScore.class,
               ScoreboardScore::new,
               map(4, 60),
               map(107, 66),
               map(335, 68),
               map(338, 69),
               map(393, 72),
               map(477, 76),
               map(573, 77),
               map(755, 86),
               map(760, 89),
               map(761, 87),
               map(762, 91),
               map(764, 93),
               map(765, 95),
               map(766, 97),
               map(768, 104),
               map(770, 103),
               map(773, 108),
               map(775, 110)
            );
         this.TO_CLIENT
            .registerPacket(
               ScoreboardScoreReset.class, ScoreboardScoreReset::new, map(765, 66), map(766, 68), map(768, 73), map(770, 72), map(773, 77), map(775, 79)
            );
         this.TO_CLIENT
            .registerPacket(
               ScoreboardDisplay.class,
               ScoreboardDisplay::new,
               map(4, 61),
               map(107, 56),
               map(335, 58),
               map(338, 59),
               map(393, 62),
               map(477, 66),
               map(573, 67),
               map(755, 76),
               map(760, 79),
               map(761, 77),
               map(762, 81),
               map(764, 83),
               map(765, 85),
               map(766, 87),
               map(768, 92),
               map(770, 91),
               map(773, 96),
               map(775, 98)
            );
         this.TO_CLIENT
            .registerPacket(
               Team.class,
               Team::new,
               map(4, 62),
               map(107, 65),
               map(335, 67),
               map(338, 68),
               map(393, 71),
               map(477, 75),
               map(573, 76),
               map(755, 85),
               map(760, 88),
               map(761, 86),
               map(762, 90),
               map(764, 92),
               map(765, 94),
               map(766, 96),
               map(768, 103),
               map(770, 102),
               map(773, 107),
               map(775, 109)
            );
         this.TO_CLIENT
            .registerPacket(
               PluginMessage.class,
               PluginMessage::new,
               map(4, 63),
               map(107, 24),
               map(393, 25),
               map(477, 24),
               map(573, 25),
               map(735, 24),
               map(751, 23),
               map(755, 24),
               map(759, 21),
               map(760, 22),
               map(761, 21),
               map(762, 23),
               map(764, 24),
               map(766, 25),
               map(770, 24)
            );
         this.TO_CLIENT
            .registerPacket(
               Kick.class,
               Kick::new,
               map(4, 64),
               map(107, 26),
               map(393, 27),
               map(477, 26),
               map(573, 27),
               map(735, 26),
               map(751, 25),
               map(755, 26),
               map(759, 23),
               map(760, 25),
               map(761, 23),
               map(762, 26),
               map(764, 27),
               map(766, 29),
               map(770, 28),
               map(773, 32)
            );
         this.TO_CLIENT
            .registerPacket(
               Title.class,
               Title::new,
               Protocol.RegisterType.ENCODE,
               map(4, 69),
               map(335, 71),
               map(338, 72),
               map(393, 75),
               map(477, 79),
               map(573, 80),
               map(735, 79),
               map(755, 89),
               map(757, 90),
               map(760, 93),
               map(761, 91),
               map(762, 95),
               map(764, 97),
               map(765, 99),
               map(766, 101),
               map(768, 108),
               map(770, 107),
               map(773, 112),
               map(775, 114)
            );
         this.TO_CLIENT
            .registerPacket(
               ClearTitles.class,
               ClearTitles::new,
               Protocol.RegisterType.ENCODE,
               map(755, 16),
               map(759, 13),
               map(761, 12),
               map(762, 14),
               map(764, 15),
               map(770, 14)
            );
         this.TO_CLIENT
            .registerPacket(
               Subtitle.class,
               Subtitle::new,
               Protocol.RegisterType.ENCODE,
               map(755, 87),
               map(757, 88),
               map(760, 91),
               map(761, 89),
               map(762, 93),
               map(764, 95),
               map(765, 97),
               map(766, 99),
               map(768, 106),
               map(770, 105),
               map(773, 110),
               map(775, 112)
            );
         this.TO_CLIENT
            .registerPacket(
               TitleTimes.class,
               TitleTimes::new,
               Protocol.RegisterType.ENCODE,
               map(755, 90),
               map(757, 91),
               map(760, 94),
               map(761, 92),
               map(762, 96),
               map(764, 98),
               map(765, 100),
               map(766, 102),
               map(768, 109),
               map(770, 108),
               map(773, 113),
               map(775, 115)
            );
         this.TO_CLIENT
            .registerPacket(
               SystemChat.class,
               SystemChat::new,
               Protocol.RegisterType.ENCODE,
               map(759, 95),
               map(760, 98),
               map(761, 96),
               map(762, 100),
               map(764, 103),
               map(765, 105),
               map(766, 108),
               map(768, 115),
               map(770, 114),
               map(773, 119),
               map(775, 121)
            );
         this.TO_CLIENT
            .registerPacket(
               PlayerListHeaderFooter.class,
               PlayerListHeaderFooter::new,
               Protocol.RegisterType.ENCODE,
               map(4, 71),
               map(107, 72),
               map(110, 71),
               map(335, 73),
               map(338, 74),
               map(393, 78),
               map(477, 83),
               map(573, 84),
               map(735, 83),
               map(755, 94),
               map(757, 95),
               map(759, 96),
               map(760, 99),
               map(761, 97),
               map(762, 101),
               map(764, 104),
               map(765, 106),
               map(766, 109),
               map(768, 116),
               map(770, 115),
               map(773, 120),
               map(775, 122)
            );
         this.TO_CLIENT
            .registerPacket(
               EntityStatus.class,
               EntityStatus::new,
               Protocol.RegisterType.ENCODE,
               map(4, 26),
               map(107, 27),
               map(393, 28),
               map(477, 27),
               map(573, 28),
               map(735, 27),
               map(751, 26),
               map(755, 27),
               map(759, 24),
               map(760, 26),
               map(761, 25),
               map(762, 28),
               map(764, 29),
               map(766, 31),
               map(770, 30),
               map(773, 34)
            );
         this.TO_CLIENT
            .registerPacket(
               Commands.class,
               Commands::new,
               map(393, 17),
               map(573, 18),
               map(735, 17),
               map(751, 16),
               map(755, 18),
               map(759, 15),
               map(761, 14),
               map(762, 16),
               map(764, 17),
               map(770, 16)
            );
         this.TO_CLIENT
            .registerPacket(
               GameState.class,
               GameState::new,
               Protocol.RegisterType.ENCODE,
               map(573, 31),
               map(735, 30),
               map(751, 29),
               map(755, 30),
               map(759, 27),
               map(760, 29),
               map(761, 28),
               map(762, 31),
               map(764, 32),
               map(766, 34),
               map(768, 35),
               map(770, 34),
               map(773, 38)
            );
         this.TO_CLIENT
            .registerPacket(
               ViewDistance.class,
               ViewDistance::new,
               Protocol.RegisterType.ENCODE,
               map(477, 65),
               map(573, 66),
               map(735, 65),
               map(755, 74),
               map(759, 73),
               map(760, 76),
               map(761, 75),
               map(762, 79),
               map(764, 81),
               map(765, 83),
               map(766, 85),
               map(768, 89),
               map(770, 88),
               map(773, 93),
               map(775, 95)
            );
         this.TO_CLIENT
            .registerPacket(
               ServerData.class,
               ServerData::new,
               map(759, 63),
               map(760, 66),
               map(761, 65),
               map(762, 69),
               map(764, 71),
               map(765, 73),
               map(766, 75),
               map(768, 80),
               map(770, 79),
               map(773, 84),
               map(775, 86)
            );
         this.TO_CLIENT
            .registerPacket(
               PlayerListItemRemove.class,
               PlayerListItemRemove::new,
               map(761, 53),
               map(762, 57),
               map(764, 59),
               map(766, 61),
               map(768, 63),
               map(770, 62),
               map(773, 67),
               map(775, 69)
            );
         this.TO_CLIENT
            .registerPacket(
               PlayerListItemUpdate.class,
               PlayerListItemUpdate::new,
               map(761, 54),
               map(762, 58),
               map(764, 60),
               map(766, 62),
               map(768, 64),
               map(770, 63),
               map(773, 68),
               map(775, 70)
            );
         this.TO_CLIENT
            .registerPacket(
               StartConfiguration.class,
               StartConfiguration::new,
               map(764, 101),
               map(765, 103),
               map(766, 105),
               map(768, 112),
               map(770, 111),
               map(773, 116),
               map(775, 118)
            );
         this.TO_CLIENT.registerPacket(CookieRequest.class, CookieRequest::new, map(766, 22), map(770, 21));
         this.TO_CLIENT
            .registerPacket(
               StoreCookie.class, StoreCookie::new, Protocol.RegisterType.ENCODE, map(766, 107), map(768, 114), map(770, 113), map(773, 118), map(775, 120)
            );
         this.TO_CLIENT.registerPacket(Transfer.class, Transfer::new, Protocol.RegisterType.ENCODE, map(766, 115), map(768, 122), map(773, 127), map(775, 129));
         this.TO_CLIENT
            .registerPacket(
               DisconnectReportDetails.class,
               DisconnectReportDetails::new,
               Protocol.RegisterType.ENCODE,
               map(767, 122),
               map(768, 129),
               map(773, 134),
               map(775, 136)
            );
         this.TO_CLIENT
            .registerPacket(ServerLinks.class, ServerLinks::new, Protocol.RegisterType.ENCODE, map(767, 123), map(768, 130), map(773, 135), map(775, 137));
         this.TO_CLIENT.registerPacket(ClearDialog.class, ClearDialog::new, Protocol.RegisterType.ENCODE, map(771, 132), map(773, 137), map(775, 139));
         this.TO_CLIENT.registerPacket(ShowDialog.class, ShowDialog::new, Protocol.RegisterType.ENCODE, map(771, 133), map(773, 138), map(775, 140));
         this.TO_SERVER
            .registerPacket(
               KeepAlive.class,
               KeepAlive::new,
               map(4, 0),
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
               map(771, 27),
               map(775, 28)
            );
         this.TO_SERVER.registerPacket(Chat.class, Chat::new, map(4, 1), map(107, 2), map(335, 3), map(338, 2), map(477, 3), map(759, -1));
         this.TO_SERVER.registerPacket(ClientCommand.class, ClientCommand::new, map(759, 3), map(760, 4), map(766, 5), map(768, 6), map(771, 7), map(775, 8));
         this.TO_SERVER.registerPacket(UnsignedClientCommand.class, UnsignedClientCommand::new, map(766, 4), map(768, 5), map(771, 6), map(775, 7));
         this.TO_SERVER.registerPacket(ClientChat.class, ClientChat::new, map(759, 4), map(760, 5), map(766, 6), map(768, 7), map(771, 8), map(775, 9));
         this.TO_SERVER.registerPacket(ClientChatAcknowledgement.class, ClientChatAcknowledgement::new, map(761, 3), map(775, 6));
         this.TO_SERVER
            .registerPacket(
               TabCompleteRequest.class,
               TabCompleteRequest::new,
               map(4, 20),
               map(107, 1),
               map(335, 2),
               map(338, 1),
               map(393, 5),
               map(477, 6),
               map(759, 8),
               map(760, 9),
               map(761, 8),
               map(762, 9),
               map(764, 10),
               map(766, 11),
               map(768, 13),
               map(771, 14),
               map(775, 15)
            );
         this.TO_SERVER
            .registerPacket(
               ClientSettings.class,
               ClientSettings::new,
               map(4, 21),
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
               map(771, 13),
               map(775, 14)
            );
         this.TO_SERVER
            .registerPacket(
               PluginMessage.class,
               PluginMessage::new,
               map(4, 23),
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
               map(771, 21),
               map(775, 22)
            );
         this.TO_SERVER.registerPacket(StartConfiguration.class, StartConfiguration::new, map(764, 11), map(766, 12), map(768, 14), map(771, 15), map(775, 16));
         this.TO_SERVER.registerPacket(CookieResponse.class, CookieResponse::new, map(766, 17), map(768, 19), map(771, 20), map(775, 21));
         this.TO_SERVER.registerPacket(CustomClickAction.class, CustomClickAction::new, map(771, 65), map(775, 68));
         this.TO_CLIENT
            .registerPacket(
               ResourcePackSend.class,
               ResourcePackSend::new,
               Protocol.RegisterType.ENCODE,
               map(47, 72),
               map(107, 50),
               map(335, 51),
               map(338, 52),
               map(393, 55),
               map(477, 57),
               map(573, 58),
               map(735, 57),
               map(751, 56),
               map(755, 60),
               map(759, 58),
               map(760, 61),
               map(761, 60),
               map(762, 64),
               map(764, 66),
               map(765, 68),
               map(766, 70),
               map(768, 75),
               map(770, 74),
               map(773, 79),
               map(775, -1)
            );
         this.TO_SERVER
            .registerPacket(
               ResourcePackResponse.class,
               ResourcePackResponse::new,
               map(47, 25),
               map(107, 22),
               map(335, 24),
               map(393, 29),
               map(477, 31),
               map(735, 32),
               map(751, 33),
               map(759, 35),
               map(760, 36),
               map(764, 39),
               map(765, 40),
               map(766, 43),
               map(768, 45),
               map(769, 47),
               map(771, 48)
            );
      }
   },
   STATUS {
      {
         this.TO_CLIENT.registerPacket(StatusResponse.class, StatusResponse::new, map(4, 0));
         this.TO_CLIENT.registerPacket(PingPacket.class, PingPacket::new, map(4, 1));
         this.TO_SERVER.registerPacket(StatusRequest.class, StatusRequest::new, map(4, 0));
         this.TO_SERVER.registerPacket(PingPacket.class, PingPacket::new, map(4, 1));
      }
   },
   LOGIN {
      {
         this.TO_CLIENT.registerPacket(Kick.class, Kick::new, map(4, 0));
         this.TO_CLIENT.registerPacket(EncryptionRequest.class, EncryptionRequest::new, map(4, 1));
         this.TO_CLIENT.registerPacket(LoginSuccess.class, LoginSuccess::new, map(4, 2));
         this.TO_CLIENT.registerPacket(SetCompression.class, SetCompression::new, map(4, 3));
         this.TO_CLIENT.registerPacket(LoginPayloadRequest.class, LoginPayloadRequest::new, map(393, 4));
         this.TO_CLIENT.registerPacket(CookieRequest.class, CookieRequest::new, map(766, 5));
         this.TO_SERVER.registerPacket(LoginRequest.class, LoginRequest::new, map(4, 0));
         this.TO_SERVER.registerPacket(EncryptionResponse.class, EncryptionResponse::new, map(4, 1));
         this.TO_SERVER.registerPacket(LoginPayloadResponse.class, LoginPayloadResponse::new, map(393, 2));
         this.TO_SERVER.registerPacket(LoginAcknowledged.class, LoginAcknowledged::new, map(764, 3));
         this.TO_SERVER.registerPacket(CookieResponse.class, CookieResponse::new, map(766, 4));
      }
   },
   CONFIGURATION {
      {
         this.TO_CLIENT.registerPacket(CookieRequest.class, CookieRequest::new, map(766, 0));
         this.TO_CLIENT.registerPacket(PluginMessage.class, PluginMessage::new, map(764, 0), map(766, 1));
         this.TO_CLIENT.registerPacket(Kick.class, Kick::new, map(764, 1), map(766, 2));
         this.TO_CLIENT.registerPacket(FinishConfiguration.class, FinishConfiguration::new, map(764, 2), map(766, 3));
         this.TO_CLIENT.registerPacket(KeepAlive.class, KeepAlive::new, map(764, 3), map(766, 4));
         this.TO_CLIENT.registerPacket(StoreCookie.class, StoreCookie::new, Protocol.RegisterType.ENCODE, map(766, 10));
         this.TO_CLIENT.registerPacket(Transfer.class, Transfer::new, Protocol.RegisterType.ENCODE, map(766, 11));
         this.TO_CLIENT.registerPacket(KnownPacks.class, KnownPacks::new, map(766, 14));
         this.TO_CLIENT.registerPacket(DisconnectReportDetails.class, DisconnectReportDetails::new, Protocol.RegisterType.ENCODE, map(767, 15));
         this.TO_CLIENT.registerPacket(ServerLinks.class, ServerLinks::new, Protocol.RegisterType.ENCODE, map(767, 16));
         this.TO_CLIENT.registerPacket(ClearDialog.class, ClearDialog::new, Protocol.RegisterType.ENCODE, map(771, 17));
         this.TO_CLIENT.registerPacket(ShowDialogDirect.class, ShowDialogDirect::new, Protocol.RegisterType.ENCODE, map(771, 18));
         this.TO_SERVER.registerPacket(ClientSettings.class, ClientSettings::new, map(764, 0));
         this.TO_SERVER.registerPacket(PluginMessage.class, PluginMessage::new, map(764, 1), map(766, 2));
         this.TO_SERVER.registerPacket(FinishConfiguration.class, FinishConfiguration::new, map(764, 2), map(766, 3));
         this.TO_SERVER.registerPacket(KeepAlive.class, KeepAlive::new, map(764, 3), map(766, 4));
         this.TO_SERVER.registerPacket(CustomClickAction.class, CustomClickAction::new, map(771, 8));
      }
   },
   BOTFILTER_CONFIGURATION {
      {
         LimboProtocol.registerConfigurationPackets(this.TO_CLIENT);
      }
   },
   BOTFILTER {
      {
         LimboProtocol.registerPackets(this.TO_CLIENT, this.TO_SERVER);
      }
   };

   public static final int MAX_PACKET_ID = 255;
   public final Protocol.DirectionData TO_SERVER = new Protocol.DirectionData(this, ProtocolConstants.Direction.TO_SERVER);
   public final Protocol.DirectionData TO_CLIENT = new Protocol.DirectionData(this, ProtocolConstants.Direction.TO_CLIENT);

   public static void main(String[] args) {
      for (int version : ProtocolConstants.SUPPORTED_VERSION_IDS) {
         dump(version);
      }
   }

   private static void dump(int version) {
      for (Protocol protocol : values()) {
         dump(version, protocol);
      }
   }

   private static void dump(int version, Protocol protocol) {
      dump(version, protocol.TO_CLIENT);
      dump(version, protocol.TO_SERVER);
   }

   private static void dump(int version, Protocol.DirectionData data) {
      for (int id = 0; id < 255; id++) {
         DefinedPacket packet = data.createPacket(id, version);
         if (packet != null) {
            System.out.println(version + " " + data.protocolPhase + " " + data.direction + " " + id + " " + packet.getClass().getSimpleName());
         }
      }
   }

   public static Protocol.ProtocolMapping map(int protocol, int id) {
      return new Protocol.ProtocolMapping(protocol, id);
   }

   public static final class DirectionData {
      private final Int2ObjectMap<Protocol.ProtocolData> protocols = new Int2ObjectOpenHashMap();
      private final Protocol protocolPhase;
      private final ProtocolConstants.Direction direction;

      public DirectionData(Protocol protocolPhase, ProtocolConstants.Direction direction) {
         this.protocolPhase = protocolPhase;
         this.direction = direction;

         for (int protocol : ProtocolConstants.SUPPORTED_VERSION_IDS) {
            this.protocols.put(protocol, new Protocol.ProtocolData(protocol));
         }
      }

      private Protocol.ProtocolData getProtocolData(int version) {
         Protocol.ProtocolData protocol = (Protocol.ProtocolData)this.protocols.get(version);
         if (protocol == null && this.protocolPhase != Protocol.GAME) {
            protocol = (Protocol.ProtocolData)Iterables.getFirst(this.protocols.values(), null);
         }

         return protocol;
      }

      public boolean hasPacket(int i, boolean supportsForge) {
         return supportsForge || i >= 0 && i <= 255;
      }

      public final DefinedPacket createPacket(int id, int version) {
         return this.createPacket(id, version, true);
      }

      public final DefinedPacket createPacket(int id, int version, boolean supportsForge) {
         Protocol.ProtocolData protocolData = this.getProtocolData(version);
         if (protocolData == null) {
            throw new BadPacketException("Unsupported protocol version " + version);
         } else if (!this.hasPacket(id, supportsForge)) {
            throw new BadPacketException("Packet with id " + id + " outside of range");
         } else {
            Supplier<? extends DefinedPacket> constructor = protocolData.packetConstructors[id];
            return constructor == null ? null : constructor.get();
         }
      }

      public void registerPacket(
         Class<? extends DefinedPacket> packetClass, Supplier<? extends DefinedPacket> constructor, Protocol.ProtocolMapping... mappings
      ) {
         this.registerPacket(packetClass, constructor, Protocol.RegisterType.BOTH, mappings);
      }

      private void registerPacket(
         Class<? extends DefinedPacket> packetClass,
         Supplier<? extends DefinedPacket> constructor,
         Protocol.RegisterType registerType,
         Protocol.ProtocolMapping... mappings
      ) {
         int mappingIndex = 0;
         Protocol.ProtocolMapping mapping = mappings[mappingIndex];

         for (int protocol : ProtocolConstants.SUPPORTED_VERSION_IDS) {
            if (protocol >= mapping.protocolVersion) {
               if (mapping.protocolVersion < protocol && mappingIndex + 1 < mappings.length) {
                  Protocol.ProtocolMapping nextMapping = mappings[mappingIndex + 1];
                  if (nextMapping.protocolVersion == protocol) {
                     Preconditions.checkState(
                        nextMapping.packetID != mapping.packetID, "Duplicate packet mapping (%s, %s)", mapping.protocolVersion, nextMapping.protocolVersion
                     );
                     mapping = nextMapping;
                     mappingIndex++;
                  }
               }

               if (mapping.packetID < 0) {
                  break;
               }

               Protocol.ProtocolData data = (Protocol.ProtocolData)this.protocols.get(protocol);
               Preconditions.checkState(data.packetConstructors[mapping.packetID] == null, "Duplicate packet mapping (%s)", mapping.packetID);
               Preconditions.checkState(!data.packetMap.containsKey(packetClass), "Duplicate packet mapping (%s)", mapping.packetID);
               if (registerType.encode()) {
                  data.packetMap.put(packetClass, mapping.packetID);
               }

               if (registerType.decode()) {
                  data.packetConstructors[mapping.packetID] = constructor;
               }
            }
         }
      }

      public boolean hasPacket(Class<? extends DefinedPacket> packet, int version) {
         Protocol.ProtocolData protocolData = this.getProtocolData(version);
         if (protocolData == null) {
            throw new BadPacketException("Unsupported protocol version");
         } else {
            return protocolData.packetMap.containsKey(packet);
         }
      }

      public final int getId(Class<? extends DefinedPacket> packet, int version) {
         Protocol.ProtocolData protocolData = this.getProtocolData(version);
         if (protocolData == null) {
            throw new BadPacketException("Unsupported protocol version");
         } else {
            Integer boxedPacketId = protocolData.packetMap.get(packet);
            int packetId = boxedPacketId != null ? boxedPacketId : -1;
            boolean condition = packetId >= 0 && protocolData.packetMap.containsKey(packet);
            Preconditions.checkArgument(
               condition,
               "Cannot get ID for packet %s in phase %s with direction %s for protocol version %s",
               packet,
               this.protocolPhase,
               this.direction,
               version
            );
            return packetId;
         }
      }

      @Generated
      public ProtocolConstants.Direction getDirection() {
         return this.direction;
      }
   }

   private static class ProtocolData {
      private final int protocolVersion;
      private final Object2IntMap<Class<? extends DefinedPacket>> packetMap = new Object2IntOpenHashMap(256);
      private final Supplier<? extends DefinedPacket>[] packetConstructors = new Supplier[256];

      @Generated
      public ProtocolData(int protocolVersion) {
         this.protocolVersion = protocolVersion;
      }

      @Generated
      public int getProtocolVersion() {
         return this.protocolVersion;
      }

      @Generated
      public Object2IntMap<Class<? extends DefinedPacket>> getPacketMap() {
         return this.packetMap;
      }

      @Generated
      public Supplier<? extends DefinedPacket>[] getPacketConstructors() {
         return this.packetConstructors;
      }

      @Generated
      @Override
      public boolean equals(Object o) {
         if (o == this) {
            return true;
         } else if (!(o instanceof Protocol.ProtocolData other)) {
            return false;
         } else if (!other.canEqual(this)) {
            return false;
         } else if (this.getProtocolVersion() != other.getProtocolVersion()) {
            return false;
         } else {
            Object this$packetMap = this.getPacketMap();
            Object other$packetMap = other.getPacketMap();
            return (this$packetMap == null ? other$packetMap == null : this$packetMap.equals(other$packetMap))
               ? Arrays.deepEquals(this.getPacketConstructors(), other.getPacketConstructors())
               : false;
         }
      }

      @Generated
      protected boolean canEqual(Object other) {
         return other instanceof Protocol.ProtocolData;
      }

      @Generated
      @Override
      public int hashCode() {
         int PRIME = 59;
         int result = 1;
         result = result * 59 + this.getProtocolVersion();
         Object $packetMap = this.getPacketMap();
         result = result * 59 + ($packetMap == null ? 43 : $packetMap.hashCode());
         return result * 59 + Arrays.deepHashCode(this.getPacketConstructors());
      }

      @Generated
      @Override
      public String toString() {
         return "Protocol.ProtocolData(protocolVersion="
            + this.getProtocolVersion()
            + ", packetMap="
            + this.getPacketMap()
            + ", packetConstructors="
            + Arrays.deepToString(this.getPacketConstructors())
            + ")";
      }
   }

   public static class ProtocolMapping {
      private final int protocolVersion;
      private final int packetID;

      @Generated
      public ProtocolMapping(int protocolVersion, int packetID) {
         this.protocolVersion = protocolVersion;
         this.packetID = packetID;
      }

      @Generated
      public int getProtocolVersion() {
         return this.protocolVersion;
      }

      @Generated
      public int getPacketID() {
         return this.packetID;
      }

      @Generated
      @Override
      public boolean equals(Object o) {
         if (o == this) {
            return true;
         } else if (!(o instanceof Protocol.ProtocolMapping other)) {
            return false;
         } else if (!other.canEqual(this)) {
            return false;
         } else {
            return this.getProtocolVersion() != other.getProtocolVersion() ? false : this.getPacketID() == other.getPacketID();
         }
      }

      @Generated
      protected boolean canEqual(Object other) {
         return other instanceof Protocol.ProtocolMapping;
      }

      @Generated
      @Override
      public int hashCode() {
         int PRIME = 59;
         int result = 1;
         result = result * 59 + this.getProtocolVersion();
         return result * 59 + this.getPacketID();
      }

      @Generated
      @Override
      public String toString() {
         return "Protocol.ProtocolMapping(protocolVersion=" + this.getProtocolVersion() + ", packetID=" + this.getPacketID() + ")";
      }
   }

   private static enum RegisterType {
      ENCODE,
      DECODE,
      BOTH;

      public boolean encode() {
         return this == BOTH || this == ENCODE;
      }

      public boolean decode() {
         return this == BOTH || this == DECODE;
      }
   }
}
