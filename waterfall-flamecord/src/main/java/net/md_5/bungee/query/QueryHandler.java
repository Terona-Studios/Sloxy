package net.md_5.bungee.query;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import io.github.waterfallmc.waterfall.QueryResult;
import io.github.waterfallmc.waterfall.event.ProxyQueryEvent;
import io.github.waterfallmc.waterfall.utils.FastException;
import io.netty.buffer.ByteBuf;
import io.netty.channel.AddressedEnvelope;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.DatagramPacket;
import java.net.InetAddress;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.stream.Collectors;
import lombok.Generated;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ListenerInfo;

public class QueryHandler extends SimpleChannelInboundHandler<DatagramPacket> {
   private final ProxyServer bungee;
   private final ListenerInfo listener;
   private final Random random = new Random();
   private final Cache<InetAddress, QueryHandler.QuerySession> sessions = CacheBuilder.newBuilder().expireAfterWrite(30L, TimeUnit.SECONDS).build();
   private static FastException cachedNoSessionException = new FastException("No Session!");

   private void writeShort(ByteBuf buf, int s) {
      buf.writeShortLE(s);
   }

   private void writeNumber(ByteBuf buf, int i) {
      this.writeString(buf, Integer.toString(i));
   }

   private void writeString(ByteBuf buf, String s) {
      for (char c : s.toCharArray()) {
         buf.writeByte(c);
      }

      buf.writeByte(0);
   }

   protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket msg) throws Exception {
      try {
         this.handleMessage(ctx, msg);
      } catch (Throwable var4) {
         this.bungee.getLogger().log(Level.WARNING, "Error whilst handling query packet from " + msg.sender(), var4);
      }
   }

   private void handleMessage(ChannelHandlerContext ctx, DatagramPacket msg) {
      ByteBuf in = msg.content();
      if (in.readUnsignedByte() == 254 && in.readUnsignedByte() == 253) {
         ByteBuf out = ctx.alloc().buffer();
         AddressedEnvelope response = new DatagramPacket(out, msg.sender());
         byte type = in.readByte();
         int sessionId = in.readInt();
         if (type == 9) {
            out.writeByte(9);
            out.writeInt(sessionId);
            int challengeToken = this.random.nextInt();
            this.sessions.put(msg.sender().getAddress(), new QueryHandler.QuerySession(challengeToken, System.currentTimeMillis()));
            this.writeNumber(out, challengeToken);
         }

         if (type == 0) {
            int challengeToken = in.readInt();
            QueryHandler.QuerySession session = this.sessions.getIfPresent(msg.sender().getAddress());
            if (session == null || session.getToken() != challengeToken) {
               throw cachedNoSessionException;
            }

            List<String> players = this.bungee.getPlayers().stream().map(CommandSender::getName).collect(Collectors.toList());
            ProxyQueryEvent event = new ProxyQueryEvent(
               this.listener,
               new QueryResult(
                  this.listener.getMotd(),
                  "SMP",
                  "Sloxy_Proxy",
                  this.bungee.getOnlineCount(),
                  this.listener.getMaxPlayers(),
                  this.listener.getHost().getPort(),
                  this.listener.getHost().getHostString(),
                  "MINECRAFT",
                  players,
                  this.bungee.getGameVersion()
               )
            );
            QueryResult result = this.bungee.getPluginManager().callEvent(event).getResult();
            out.writeByte(0);
            out.writeInt(sessionId);
            if (in.readableBytes() == 0) {
               this.writeString(out, result.getMotd());
               this.writeString(out, result.getGameType());
               this.writeString(out, result.getWorldName());
               this.writeNumber(out, result.getOnlinePlayers());
               this.writeNumber(out, result.getMaxPlayers());
               this.writeShort(out, result.getPort());
               this.writeString(out, result.getAddress());
            } else {
               if (in.readableBytes() != 4) {
                  throw new IllegalStateException("Invalid data request packet");
               }

               out.writeBytes(new byte[]{115, 112, 108, 105, 116, 110, 117, 109, 0, -128, 0});
               Map<String, String> data = new LinkedHashMap<>();
               data.put("hostname", result.getMotd());
               data.put("gametype", result.getGameType());
               data.put("game_id", result.getGameId());
               data.put("version", result.getVersion());
               data.put("plugins", "");
               data.put("map", result.getWorldName());
               data.put("numplayers", Integer.toString(result.getOnlinePlayers()));
               data.put("maxplayers", Integer.toString(result.getMaxPlayers()));
               data.put("hostport", Integer.toString(result.getPort()));
               data.put("hostip", result.getAddress());

               for (Entry<String, String> entry : data.entrySet()) {
                  this.writeString(out, entry.getKey());
                  this.writeString(out, entry.getValue());
               }

               out.writeByte(0);
               this.writeString(out, "\u0001player_\u0000");
               result.getPlayers().stream().forEach(p -> this.writeString(out, p));
               out.writeByte(0);
            }
         }

         ctx.writeAndFlush(response);
      } else {
         this.bungee.getLogger().log(Level.WARNING, "Query - Incorrect magic!: {0}", msg.sender());
      }
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
      this.bungee.getLogger().log(Level.WARNING, "Error whilst handling query packet from " + ctx.channel().remoteAddress(), cause);
   }

   @Generated
   public QueryHandler(ProxyServer bungee, ListenerInfo listener) {
      this.bungee = bungee;
      this.listener = listener;
   }

   private static class QuerySession {
      private final int token;
      private final long time;

      @Generated
      public QuerySession(int token, long time) {
         this.token = token;
         this.time = time;
      }

      @Generated
      public int getToken() {
         return this.token;
      }

      @Generated
      public long getTime() {
         return this.time;
      }

      @Generated
      @Override
      public boolean equals(Object o) {
         if (o == this) {
            return true;
         } else if (!(o instanceof QueryHandler.QuerySession other)) {
            return false;
         } else if (!other.canEqual(this)) {
            return false;
         } else {
            return this.getToken() != other.getToken() ? false : this.getTime() == other.getTime();
         }
      }

      @Generated
      protected boolean canEqual(Object other) {
         return other instanceof QueryHandler.QuerySession;
      }

      @Generated
      @Override
      public int hashCode() {
         int PRIME = 59;
         int result = 1;
         result = result * 59 + this.getToken();
         long $time = this.getTime();
         return result * 59 + (int)($time >>> 32 ^ $time);
      }

      @Generated
      @Override
      public String toString() {
         return "QueryHandler.QuerySession(token=" + this.getToken() + ", time=" + this.getTime() + ")";
      }
   }
}
