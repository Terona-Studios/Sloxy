package dev._2lstudios.flamecord.utils;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;
import lombok.Generated;
import lombok.Lombok;
import se.llbit.nbt.ByteTag;
import se.llbit.nbt.CompoundTag;
import se.llbit.nbt.DoubleTag;
import se.llbit.nbt.FloatTag;
import se.llbit.nbt.IntTag;
import se.llbit.nbt.ListTag;
import se.llbit.nbt.LongTag;
import se.llbit.nbt.NamedTag;
import se.llbit.nbt.SpecificTag;
import se.llbit.nbt.StringTag;
import se.llbit.nbt.Tag;

public class Dimension {
   static CompoundTag damageType;
   static CompoundTag damageType1_20;
   static CompoundTag damageType1_21;
   static CompoundTag damageType1_21_2;
   public static Dimension OVERWORLD;
   public static Dimension THE_NETHER;
   public static Dimension THE_END;
   private final String key;
   private final int dimensionId;
   private final int id;
   private final boolean piglinSafe;
   private final boolean natural;
   private final float ambientLight;
   private final String infiniburn;
   private final boolean respawnAnchorWorks;
   private final boolean hasSkylight;
   private final boolean bedWorks;
   private final String effects;
   private final boolean hasRaids;
   private final int monster_spawn_light_level;
   private final int monster_spawn_block_light_limit;
   private final int logicalHeight;
   private final float coordinateScale;
   private final boolean ultrawarm;
   private final boolean hasCeiling;
   private final int minY;
   private final int height;
   private final List<Dimension.Biome> biomes;

   private static void appendElementsDamageType(CompoundTag compoundTag, int version) {
      ListTag list = compoundTag.get("value").asList();
      CompoundTag campfire = new CompoundTag();
      campfire.add("name", new StringTag("minecraft:campfire"));
      campfire.add("id", new IntTag(44));
      CompoundTag campfireData = new CompoundTag();
      campfireData.add("scaling", new StringTag("when_caused_by_living_non_player"));
      campfireData.add("message_id", new StringTag("inFire"));
      campfireData.add("exhaustion", new FloatTag(0.1F));
      campfire.add("element", campfireData);
      list.add(campfire);
      if (version >= 768) {
         CompoundTag enderpearl = new CompoundTag();
         enderpearl.add("name", new StringTag("minecraft:ender_pearl"));
         enderpearl.add("id", new IntTag(45));
         CompoundTag maceSmash = new CompoundTag();
         maceSmash.add("name", new StringTag("minecraft:mace_smash"));
         maceSmash.add("id", new IntTag(46));
         CompoundTag enderpearlData = new CompoundTag();
         enderpearlData.add("scaling", new StringTag("when_caused_by_living_non_player"));
         enderpearlData.add("message_id", new StringTag("fall"));
         enderpearlData.add("exhaustion", new FloatTag(0.0F));
         CompoundTag maceSmashData = new CompoundTag();
         maceSmashData.add("scaling", new StringTag("when_caused_by_living_non_player"));
         maceSmashData.add("message_id", new StringTag("mace_smash"));
         maceSmashData.add("exhaustion", new FloatTag(0.1F));
         enderpearl.add("element", enderpearlData);
         maceSmash.add("element", maceSmashData);
         list.add(enderpearl);
         list.add(maceSmash);
      }
   }

   public Tag getFullCodec(int protocolVersion) {
      try {
         CompoundTag attributes = this.encodeAttributes(protocolVersion);
         if (protocolVersion <= 736) {
            CompoundTag dimensions = new CompoundTag();
            dimensions.add("dimension", new ListTag(10, Collections.singletonList(attributes)));
            return new NamedTag("", dimensions);
         } else {
            CompoundTag dimensionData = new CompoundTag();
            dimensionData.add("name", new StringTag(this.key));
            dimensionData.add("id", new IntTag(this.id));
            dimensionData.add("element", attributes);
            CompoundTag dimensions = new CompoundTag();
            dimensions.add("type", new StringTag("minecraft:dimension_type"));
            dimensions.add("value", new ListTag(10, Collections.singletonList(dimensionData)));
            CompoundTag root = new CompoundTag();
            root.add("minecraft:dimension_type", dimensions);
            root.add("minecraft:worldgen/biome", this.createBiomeRegistry());
            if (protocolVersion >= 762) {
               CompoundTag damage = protocolVersion >= 763 ? damageType1_20 : damageType;
               if (protocolVersion == 767) {
                  damage = damageType1_21;
               }

               if (protocolVersion >= 768) {
                  damage = damageType1_21_2;
               }

               root.add("minecraft:damage_type", damage);
            }

            if (protocolVersion >= 759) {
               root.add("minecraft:chat_type", this.createChatRegistry(protocolVersion));
            }

            if (protocolVersion >= 767) {
               root.add("minecraft:painting_variant", this.createPaintingVariant(protocolVersion));
               root.add("minecraft:wolf_variant", this.createWoldVariant(protocolVersion));
            }

            return (Tag)(protocolVersion >= 764 ? root : new NamedTag("", root));
         }
      } catch (Throwable var7) {
         throw Lombok.sneakyThrow(var7);
      }
   }

   public Tag getAttributes(int protocolVersion) {
      return new NamedTag("", this.encodeAttributes(protocolVersion));
   }

   private CompoundTag encodeAttributes(int protocolVersion) {
      Map<String, SpecificTag> attributes = new HashMap<>();
      attributes.put("name", new StringTag(this.key));
      attributes.put("natural", new ByteTag(this.natural ? 1 : 0));
      attributes.put("has_skylight", new ByteTag(this.hasSkylight ? 1 : 0));
      attributes.put("has_ceiling", new ByteTag(this.hasCeiling ? 1 : 0));
      attributes.put("fixed_time", new LongTag(10000L));
      attributes.put("shrunk", new ByteTag(0));
      attributes.put("ambient_light", new FloatTag(this.ambientLight));
      attributes.put("ultrawarm", new ByteTag(this.ultrawarm ? 1 : 0));
      attributes.put("has_raids", new ByteTag(this.hasRaids ? 1 : 0));
      attributes.put("respawn_anchor_works", new ByteTag(this.respawnAnchorWorks ? 1 : 0));
      attributes.put("bed_works", new ByteTag(this.bedWorks ? 1 : 0));
      attributes.put("piglin_safe", new ByteTag(this.piglinSafe ? 1 : 0));
      attributes.put("infiniburn", new StringTag(this.infiniburn));
      attributes.put("logical_height", new ByteTag(this.logicalHeight));
      if (protocolVersion >= 751) {
         attributes.remove("name");
         attributes.remove("fixed_time");
         attributes.remove("shrunk");
         attributes.put("effects", new StringTag(this.effects));
         attributes.put("coordinate_scale", new FloatTag(this.coordinateScale));
      }

      attributes.put("height", new IntTag(this.height));
      attributes.put("min_y", new IntTag(this.minY));
      if (protocolVersion >= 758) {
         attributes.put("infiniburn", new StringTag("#" + this.infiniburn));
      }

      if (protocolVersion >= 759) {
         attributes.put("monster_spawn_light_level", new IntTag(this.monster_spawn_light_level));
         attributes.put("monster_spawn_block_light_limit", new IntTag(this.monster_spawn_block_light_limit));
      }

      CompoundTag tag = new CompoundTag();

      for (Entry<String, SpecificTag> entry : attributes.entrySet()) {
         tag.add(entry.getKey(), entry.getValue());
      }

      return tag;
   }

   private CompoundTag createBiomeRegistry() {
      CompoundTag root = new CompoundTag();
      root.add("type", new StringTag("minecraft:worldgen/biome"));
      List<CompoundTag> biomes = new ArrayList<>();

      for (Dimension.Biome biome : this.biomes) {
         biomes.add(this.encodeBiome(biome));
      }

      root.add("value", new ListTag(10, biomes));
      return root;
   }

   private CompoundTag createChatRegistry(int version) {
      CompoundTag root = new CompoundTag();
      root.add("type", new StringTag("minecraft:chat_type"));
      CompoundTag systemChat = new CompoundTag();
      systemChat.add("name", new StringTag("minecraft:system"));
      systemChat.add("id", new IntTag(1));
      CompoundTag element = new CompoundTag();
      CompoundTag chat = new CompoundTag();
      if (version >= 760) {
         chat.add("style", new CompoundTag());
         chat.add("translation_key", new StringTag("chat.type.system"));
         chat.add("parameters", new ListTag(8, Arrays.asList(new StringTag("sender"), new StringTag("content"))));
      }

      element.add("chat", chat);
      CompoundTag narration = new CompoundTag();
      if (version >= 760) {
         narration.add("style", new CompoundTag());
         narration.add("translation_key", new StringTag("chat.type.system.narrate"));
         narration.add("parameters", new ListTag(8, Arrays.asList(new StringTag("sender"), new StringTag("content"))));
      } else {
         narration.add("priority", new StringTag("system"));
      }

      element.add("narration", narration);
      systemChat.add("element", element);
      root.add("value", new ListTag(10, Arrays.asList(systemChat)));
      return root;
   }

   private CompoundTag createPaintingVariant(int version) {
      CompoundTag root = new CompoundTag();
      root.add("type", new StringTag("minecraft:painting_variant"));
      CompoundTag alban = new CompoundTag();
      alban.add("name", new StringTag("minecraft:alban"));
      alban.add("id", new IntTag(0));
      CompoundTag paintingVariant = new CompoundTag();
      paintingVariant.add("width", new IntTag(1));
      paintingVariant.add("height", new IntTag(1));
      paintingVariant.add("asset_id", new StringTag("minecraft:alban"));
      alban.add("element", paintingVariant);
      root.add("value", new ListTag(10, Arrays.asList(alban)));
      return root;
   }

   private CompoundTag createWoldVariant(int version) {
      CompoundTag root = new CompoundTag();
      root.add("type", new StringTag("minecraft:wolf_variant"));
      CompoundTag ashen = new CompoundTag();
      ashen.add("name", new StringTag("minecraft:ashen"));
      ashen.add("id", new IntTag(0));
      CompoundTag ashenProperties = new CompoundTag();
      ashenProperties.add("wild_texture", new StringTag("minecraft:entity/wolf/wolf_ashen"));
      ashenProperties.add("tame_texture", new StringTag("minecraft:entity/wolf/wolf_ashen_tame"));
      ashenProperties.add("angry_texture", new StringTag("minecraft:entity/wolf/wolf_ashen_angry"));
      ashenProperties.add("biomes", new ListTag(8, Arrays.asList(new StringTag("minecraft:plains"))));
      ashen.add("element", ashenProperties);
      root.add("value", new ListTag(10, Arrays.asList(ashen)));
      return root;
   }

   private CompoundTag encodeBiome(Dimension.Biome biome) {
      CompoundTag biomeTag = new CompoundTag();
      biomeTag.add("name", new StringTag(biome.getName()));
      biomeTag.add("id", new IntTag(biome.getId()));
      CompoundTag element = new CompoundTag();
      element.add("precipitation", new StringTag(biome.getPrecipitation()));
      element.add("has_precipitation", new ByteTag(biome.getPrecipitation().equals("none") ? 0 : 1));
      element.add("depth", new FloatTag(biome.getDepth()));
      element.add("temperature", new FloatTag(biome.getTemperature()));
      element.add("scale", new FloatTag(biome.getScale()));
      element.add("downfall", new FloatTag(biome.getDownfall()));
      element.add("category", new StringTag(biome.getCategory()));
      CompoundTag effects = new CompoundTag();
      effects.add("sky_color", new IntTag(biome.getSky_color()));
      effects.add("water_fog_color", new IntTag(biome.getWater_color()));
      effects.add("fog_color", new IntTag(biome.getFog_color()));
      effects.add("water_color", new IntTag(biome.getWater_color()));
      if (biome.getGrass_color_modiefer() != null) {
         effects.add("grass_color_modifier", new StringTag(biome.getGrass_color_modiefer()));
      }

      if (biome.getFoliage_color() != Integer.MIN_VALUE) {
         effects.add("foliage_color", new IntTag(biome.getFoliage_color()));
      }

      CompoundTag moodSound = new CompoundTag();
      moodSound.add("tick_delay", new IntTag(biome.getTick_delay()));
      moodSound.add("offset", new DoubleTag(biome.getOffset()));
      moodSound.add("block_search_extent", new IntTag(biome.getBlock_search_extent()));
      moodSound.add("sound", new StringTag(biome.getSound()));
      effects.add("mood_sound", moodSound);
      element.add("effects", effects);
      biomeTag.add("element", element);
      return biomeTag;
   }

   @Generated
   public Dimension(
      String key,
      int dimensionId,
      int id,
      boolean piglinSafe,
      boolean natural,
      float ambientLight,
      String infiniburn,
      boolean respawnAnchorWorks,
      boolean hasSkylight,
      boolean bedWorks,
      String effects,
      boolean hasRaids,
      int monster_spawn_light_level,
      int monster_spawn_block_light_limit,
      int logicalHeight,
      float coordinateScale,
      boolean ultrawarm,
      boolean hasCeiling,
      int minY,
      int height,
      List<Dimension.Biome> biomes
   ) {
      this.key = key;
      this.dimensionId = dimensionId;
      this.id = id;
      this.piglinSafe = piglinSafe;
      this.natural = natural;
      this.ambientLight = ambientLight;
      this.infiniburn = infiniburn;
      this.respawnAnchorWorks = respawnAnchorWorks;
      this.hasSkylight = hasSkylight;
      this.bedWorks = bedWorks;
      this.effects = effects;
      this.hasRaids = hasRaids;
      this.monster_spawn_light_level = monster_spawn_light_level;
      this.monster_spawn_block_light_limit = monster_spawn_block_light_limit;
      this.logicalHeight = logicalHeight;
      this.coordinateScale = coordinateScale;
      this.ultrawarm = ultrawarm;
      this.hasCeiling = hasCeiling;
      this.minY = minY;
      this.height = height;
      this.biomes = biomes;
   }

   @Generated
   public String getKey() {
      return this.key;
   }

   @Generated
   public int getDimensionId() {
      return this.dimensionId;
   }

   @Generated
   public int getId() {
      return this.id;
   }

   @Generated
   public boolean isPiglinSafe() {
      return this.piglinSafe;
   }

   @Generated
   public boolean isNatural() {
      return this.natural;
   }

   @Generated
   public float getAmbientLight() {
      return this.ambientLight;
   }

   @Generated
   public String getInfiniburn() {
      return this.infiniburn;
   }

   @Generated
   public boolean isRespawnAnchorWorks() {
      return this.respawnAnchorWorks;
   }

   @Generated
   public boolean isHasSkylight() {
      return this.hasSkylight;
   }

   @Generated
   public boolean isBedWorks() {
      return this.bedWorks;
   }

   @Generated
   public String getEffects() {
      return this.effects;
   }

   @Generated
   public boolean isHasRaids() {
      return this.hasRaids;
   }

   @Generated
   public int getMonster_spawn_light_level() {
      return this.monster_spawn_light_level;
   }

   @Generated
   public int getMonster_spawn_block_light_limit() {
      return this.monster_spawn_block_light_limit;
   }

   @Generated
   public int getLogicalHeight() {
      return this.logicalHeight;
   }

   @Generated
   public float getCoordinateScale() {
      return this.coordinateScale;
   }

   @Generated
   public boolean isUltrawarm() {
      return this.ultrawarm;
   }

   @Generated
   public boolean isHasCeiling() {
      return this.hasCeiling;
   }

   @Generated
   public int getMinY() {
      return this.minY;
   }

   @Generated
   public int getHeight() {
      return this.height;
   }

   @Generated
   public List<Dimension.Biome> getBiomes() {
      return this.biomes;
   }

   static {
      try {
         damageType = (CompoundTag)CompoundTag.read(
               new DataInputStream(new BufferedInputStream(new GZIPInputStream(Dimension.class.getResourceAsStream("/damage-types-1.19.4.nbt"))))
            )
            .get("");
         damageType1_20 = (CompoundTag)CompoundTag.read(
               new DataInputStream(new BufferedInputStream(new GZIPInputStream(Dimension.class.getResourceAsStream("/damage-types-1.20.nbt"))))
            )
            .get("");
         damageType1_21 = (CompoundTag)CompoundTag.read(
               new DataInputStream(new BufferedInputStream(new GZIPInputStream(Dimension.class.getResourceAsStream("/damage-types-1.20.nbt"))))
            )
            .get("");
         damageType1_21_2 = (CompoundTag)CompoundTag.read(
               new DataInputStream(new BufferedInputStream(new GZIPInputStream(Dimension.class.getResourceAsStream("/damage-types-1.20.nbt"))))
            )
            .get("");
         appendElementsDamageType(damageType1_21, 767);
         appendElementsDamageType(damageType1_21_2, 768);
      } catch (IOException var1) {
         throw new RuntimeException(var1);
      }

      OVERWORLD = new Dimension(
         "minecraft:overworld",
         0,
         0,
         false,
         true,
         0.0F,
         "minecraft:infiniburn_overworld",
         false,
         true,
         true,
         "minecraft:overworld",
         true,
         0,
         0,
         256,
         1.0F,
         false,
         false,
         0,
         256,
         Arrays.asList(Dimension.Biome.PLAINS, Dimension.Biome.SWAMP, Dimension.Biome.SWAMP_HILLS)
      );
      THE_NETHER = new Dimension(
         "minecraft:the_nether",
         -1,
         1,
         false,
         true,
         0.0F,
         "minecraft:infiniburn_nether",
         false,
         true,
         true,
         "minecraft:the_nether",
         true,
         0,
         0,
         256,
         1.0F,
         false,
         false,
         0,
         256,
         Arrays.asList(Dimension.Biome.NETHER_WASTES)
      );
      THE_END = new Dimension(
         "minecraft:the_end",
         1,
         2,
         false,
         true,
         0.0F,
         "minecraft:infiniburn_end",
         false,
         true,
         true,
         "minecraft:the_end",
         true,
         0,
         0,
         256,
         1.0F,
         false,
         false,
         0,
         256,
         Arrays.asList(Dimension.Biome.THE_END)
      );
   }

   public static enum Biome {
      PLAINS(
         "minecraft:plains",
         0,
         "rain",
         0.125F,
         0.8F,
         0.05F,
         0.4F,
         "plains",
         7907327,
         329011,
         12638463,
         4159204,
         6000,
         2.0,
         8,
         "minecraft:ambient.cave",
         null,
         Integer.MIN_VALUE
      ),
      SWAMP(
         "minecraft:swamp",
         1,
         "rain",
         -0.2F,
         0.8F,
         0.1F,
         0.9F,
         "swamp",
         7907327,
         2302743,
         12638463,
         6388580,
         6000,
         2.0,
         8,
         "minecraft:ambient.cave",
         "swamp",
         6975545
      ),
      SWAMP_HILLS(
         "minecraft:swamp_hills",
         2,
         "rain",
         -0.1F,
         0.8F,
         0.3F,
         0.9F,
         "swamp",
         7907327,
         2302743,
         12638463,
         6388580,
         6000,
         2.0,
         8,
         "minecraft:ambient.cave",
         "swamp",
         6975545
      ),
      NETHER_WASTES(
         "minecraft:nether_wastes",
         3,
         "none",
         0.1F,
         2.0F,
         0.2F,
         0.0F,
         "nether",
         7254527,
         329011,
         3344392,
         4159204,
         6000,
         2.0,
         8,
         "minecraft:ambient.cave",
         "swamp",
         6975545
      ),
      THE_END(
         "minecraft:the_end",
         4,
         "none",
         0.1F,
         0.5F,
         0.2F,
         0.5F,
         "the_end",
         7907327,
         10518688,
         12638463,
         4159204,
         6000,
         2.0,
         8,
         "minecraft:ambient.cave",
         "swamp",
         6975545
      );

      private final String name;
      private final int id;
      private final String precipitation;
      private final float depth;
      private final float temperature;
      private final float scale;
      private final float downfall;
      private final String category;
      private final int sky_color;
      private final int water_fog_color;
      private final int fog_color;
      private final int water_color;
      private final int tick_delay;
      private final double offset;
      private final int block_search_extent;
      private final String sound;
      private final String grass_color_modiefer;
      private final int foliage_color;

      @Generated
      private Biome(
         final String name,
         final int id,
         final String precipitation,
         final float depth,
         final float temperature,
         final float scale,
         final float downfall,
         final String category,
         final int sky_color,
         final int water_fog_color,
         final int fog_color,
         final int water_color,
         final int tick_delay,
         final double offset,
         final int block_search_extent,
         final String sound,
         final String grass_color_modiefer,
         final int foliage_color
      ) {
         this.name = name;
         this.id = id;
         this.precipitation = precipitation;
         this.depth = depth;
         this.temperature = temperature;
         this.scale = scale;
         this.downfall = downfall;
         this.category = category;
         this.sky_color = sky_color;
         this.water_fog_color = water_fog_color;
         this.fog_color = fog_color;
         this.water_color = water_color;
         this.tick_delay = tick_delay;
         this.offset = offset;
         this.block_search_extent = block_search_extent;
         this.sound = sound;
         this.grass_color_modiefer = grass_color_modiefer;
         this.foliage_color = foliage_color;
      }

      @Generated
      public String getName() {
         return this.name;
      }

      @Generated
      public int getId() {
         return this.id;
      }

      @Generated
      public String getPrecipitation() {
         return this.precipitation;
      }

      @Generated
      public float getDepth() {
         return this.depth;
      }

      @Generated
      public float getTemperature() {
         return this.temperature;
      }

      @Generated
      public float getScale() {
         return this.scale;
      }

      @Generated
      public float getDownfall() {
         return this.downfall;
      }

      @Generated
      public String getCategory() {
         return this.category;
      }

      @Generated
      public int getSky_color() {
         return this.sky_color;
      }

      @Generated
      public int getWater_fog_color() {
         return this.water_fog_color;
      }

      @Generated
      public int getFog_color() {
         return this.fog_color;
      }

      @Generated
      public int getWater_color() {
         return this.water_color;
      }

      @Generated
      public int getTick_delay() {
         return this.tick_delay;
      }

      @Generated
      public double getOffset() {
         return this.offset;
      }

      @Generated
      public int getBlock_search_extent() {
         return this.block_search_extent;
      }

      @Generated
      public String getSound() {
         return this.sound;
      }

      @Generated
      public String getGrass_color_modiefer() {
         return this.grass_color_modiefer;
      }

      @Generated
      public int getFoliage_color() {
         return this.foliage_color;
      }
   }
}
