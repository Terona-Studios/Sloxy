package dev._2lstudios.flamecord.packets;

import dev._2lstudios.flamecord.utils.Dimension;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Generated;
import net.md_5.bungee.protocol.AbstractPacketHandler;
import net.md_5.bungee.protocol.DefinedPacket;
import net.md_5.bungee.protocol.ProtocolConstants.Direction;
import se.llbit.nbt.CompoundTag;
import se.llbit.nbt.ListTag;
import se.llbit.nbt.NamedTag;
import se.llbit.nbt.Tag;

public class RegistryData extends DefinedPacket {
   private Tag codec;
   private String name;
   private List<RegistryData.Entry> entries;

   public RegistryData(Tag codec) {
      this.codec = codec;
   }

   public RegistryData(String name, List<RegistryData.Entry> entries) {
      this.name = name;
      this.entries = entries;
   }

   @Override
   public void write(ByteBuf buf, Direction direction, int protocolVersion) {
      if (protocolVersion < 766) {
         writeTag(this.codec, buf, protocolVersion);
      } else {
         writeString(this.name, buf);
         writeVarInt(this.entries.size(), buf);

         for (RegistryData.Entry entry : this.entries) {
            writeString(entry.id, buf);
            if (entry.tag != null) {
               buf.writeBoolean(true);
               writeTag(entry.tag, buf, protocolVersion);
            } else {
               buf.writeBoolean(false);
            }
         }
      }
   }

   @Override
   public void handle(AbstractPacketHandler handler) throws Exception {
   }

   public static List<RegistryData> transform(Dimension dimension, int protocolVersion) {
      CompoundTag codec = (CompoundTag)dimension.getFullCodec(protocolVersion);
      if (protocolVersion <= 765) {
         return Collections.singletonList(new RegistryData(codec));
      } else {
         List<RegistryData> result = new ArrayList<>();

         for (NamedTag tag : codec) {
            String type = tag.getTag().get("type").stringValue();
            ListTag values = tag.getTag().get("value").asList();
            List<RegistryData.Entry> entries = new ArrayList<>(values.size());

            for (Tag value : values) {
               Tag element = value.get("element");
               entries.add(new RegistryData.Entry(value.get("name").stringValue(), element.isError() ? null : element));
            }

            result.add(new RegistryData(type, entries));
         }

         return result;
      }
   }

   @Generated
   public Tag getCodec() {
      return this.codec;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public List<RegistryData.Entry> getEntries() {
      return this.entries;
   }

   @Generated
   public void setCodec(Tag codec) {
      this.codec = codec;
   }

   @Generated
   public void setName(String name) {
      this.name = name;
   }

   @Generated
   public void setEntries(List<RegistryData.Entry> entries) {
      this.entries = entries;
   }

   @Generated
   @Override
   public String toString() {
      return "RegistryData(codec=" + this.getCodec() + ", name=" + this.getName() + ", entries=" + this.getEntries() + ")";
   }

   @Generated
   public RegistryData() {
   }

   @Generated
   public RegistryData(Tag codec, String name, List<RegistryData.Entry> entries) {
      this.codec = codec;
      this.name = name;
      this.entries = entries;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof RegistryData other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$codec = this.getCodec();
         Object other$codec = other.getCodec();
         if (this$codec == null ? other$codec == null : this$codec.equals(other$codec)) {
            Object this$name = this.getName();
            Object other$name = other.getName();
            if (this$name == null ? other$name == null : this$name.equals(other$name)) {
               Object this$entries = this.getEntries();
               Object other$entries = other.getEntries();
               return this$entries == null ? other$entries == null : this$entries.equals(other$entries);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof RegistryData;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $codec = this.getCodec();
      result = result * 59 + ($codec == null ? 43 : $codec.hashCode());
      Object $name = this.getName();
      result = result * 59 + ($name == null ? 43 : $name.hashCode());
      Object $entries = this.getEntries();
      return result * 59 + ($entries == null ? 43 : $entries.hashCode());
   }

   public static class Entry {
      private String id;
      private Tag tag;

      @Generated
      public Entry(String id, Tag tag) {
         this.id = id;
         this.tag = tag;
      }
   }
}
