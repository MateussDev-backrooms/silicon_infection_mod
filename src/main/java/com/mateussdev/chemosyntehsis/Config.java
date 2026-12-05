package com.mateussdev.chemosyntehsis;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.google.common.collect.Lists;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.core.jmx.Server;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Forge's config APIs
@Mod.EventBusSubscriber(modid = Chemosynthesis.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    public static final CommonConfig COMMON;
    public static final ForgeConfigSpec SPEC_COMMON;
    public static final ClientConfig CLIENT;
    public static final ForgeConfigSpec SPEC_CLIENT;
    public static final SystemsConfig SYSTEMS;
    public static final ForgeConfigSpec SPEC_SYSTEMS;

    public static class CommonConfig {

        //=====Global configs=====//
        //All siliconite
        public final ForgeConfigSpec.DoubleValue siliconites_tether_health_required;
        public final ForgeConfigSpec.DoubleValue siliconites_fire_damage_multiplier;
        public final ForgeConfigSpec.DoubleValue siliconites_bulb_breakoff_chance;

        //Tethered mobs
        public final ForgeConfigSpec.DoubleValue tethered_tether_chance;

        //Metabolized mobs
        public final ForgeConfigSpec.DoubleValue metabolized_tether_chance;
        public final ForgeConfigSpec.DoubleValue metabolized_dodge_chance;

        //Mutilator mobs

        //Cytokinetic mobs

        //Hybrid mobs
        public final ForgeConfigSpec.DoubleValue hybrid_tether_chance;

        //Gibs
        public final ForgeConfigSpec.IntValue gib_merge_requirement;
        public final ForgeConfigSpec.IntValue gib_merge_radius;

        //Vegetative mobs
        public final ForgeConfigSpec.IntValue bulb_projectile_to_veg_bulb_time;
        public final ForgeConfigSpec.IntValue bulb_projectile_merge_requirement;
        public final ForgeConfigSpec.DoubleValue bulb_harpoon_damage;

        //=====Per-mob configs=====//
        //Vascular roller
        public final ForgeConfigSpec.IntValue vasc_roller_harpoon_cooldown;

        public CommonConfig(ForgeConfigSpec.Builder builder) {
            builder.push("Chemosynthesis Common config");

            builder.push("===== Global configuration =====");
            builder.push("=== All siliconites ===");
            this.siliconites_tether_health_required = builder
                    .comment("How much health a mob must have to be able to be tethered. Value between 0-1. [DEFAULT: 0.15]")
                    .defineInRange("siliconites_tether_health_required", 0.15, 0, 1);
            this.siliconites_fire_damage_multiplier = builder
                    .comment("The multiplier of the damage dealt to siliconites from fire. Value between 0-0.9 [DEFAULT: 0.05]")
                    .defineInRange("siliconites_fire_damage_multiplier", 0.05, 0, 0.9);
            this.siliconites_bulb_breakoff_chance = builder
                    .comment("How often bulbs break off mobs. Value between 0-1. [DEFAULT: 0.4]")
                    .defineInRange("siliconites_bulb_breakoff_chance", 0.4, 0, 1);
            builder.pop();

            builder.push("=== Tethered mobs ===");
            this.tethered_tether_chance = builder
                    .comment("What is the chance for a tethered mob to tether another mob. Value between 0-1. [DEFAULT: 0.6]")
                    .defineInRange("tethered_tether_chance", 0.6, 0, 1);
            builder.pop();

            builder.push("=== Metabolized mobs ===");
            this.metabolized_tether_chance = builder
                    .comment("What is the chance for a metabolized mob to tether another mob. Value between 0-1. [DEFAULT: 0.6]")
                    .defineInRange("metabolized_tether_chance", 0.6, 0, 1);
            this.metabolized_dodge_chance = builder
                    .comment("What is the chance for a metabolized mob to dodge an attack/projectile. Value between 0-1. [DEFAULT: 0.75]")
                    .defineInRange("metabolized_dodge_chance", 0.75, 0, 1);
            builder.pop();

            builder.push("=== Hybrid mobs ===");
            this.hybrid_tether_chance = builder
                    .comment("What is the chance for a hybrid mob to tether another mob. Value between 0-1. [DEFAULT: 0.5]")
                    .defineInRange("hybrid_tether_chance", 0.5, 0, 1);
            builder.pop();

            builder.push("=== Gibs ===");
            this.gib_merge_requirement = builder
                    .comment("How many gibs are required at minimum to transform into a pile of flesh block. [DEFAULT: 4]")
                    .defineInRange("gib_merge_requirement", 4, 0, Integer.MAX_VALUE);
            this.gib_merge_radius = builder
                    .comment("The radius in blocks on how far away gibs will look for other gibs. Affects performance. [DEFAULT: 3]")
                    .defineInRange("gib_merge_radius", 3, 0, 1);
            builder.pop();

            builder.push("=== Vegetative mobs ===");
            this.bulb_projectile_to_veg_bulb_time = builder
                    .comment("How many seconds the projectile takes to turn into a vegetative bulb. [DEFAULT: 30]")
                    .defineInRange("bulb_projectile_to_veg_bulb_time", 30, 0, Integer.MAX_VALUE);
            this.bulb_projectile_merge_requirement = builder
                    .comment("How many bulb projectiles are required at minimum to transform into a vegetative bulb without a timer. [DEFAULT: 5]")
                    .defineInRange("bulb_projectile_merge_requirement", 5, 0, Integer.MAX_VALUE);
            this.bulb_harpoon_damage = builder
                    .comment("How much damage the harpoon deals to the player every tick it is lodged into the player [DEFAULT: 1.0]")
                    .defineInRange("bulb_harpoon_damage", 1.0, 0, Double.MAX_VALUE);
            builder.pop();

            builder.push("===== Specific mob configuration =====");
            builder.push("=== Vascular roller ===");
            this.vasc_roller_harpoon_cooldown = builder
                    .comment("How long the harpoon cooldown lasts in ticks. [DEFAULT: 80]")
                    .defineInRange("vasc_roller_harpoon_cooldown", 80, 0, Integer.MAX_VALUE);


        }
    }

    public static class ClientConfig {
        public ClientConfig(ForgeConfigSpec.Builder builder) {

        }
    }

    public static class SystemsConfig {
        //=====Universal tethering system=====//
        public final ForgeConfigSpec.BooleanValue universal_tethering_enabled;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> universal_tethering_blacklist;

        //=====Mob cap system=====//
        public final ForgeConfigSpec.IntValue cap_max_bulbs;
        public SystemsConfig(ForgeConfigSpec.Builder builder) {
            builder.push("Chemosynthesis Systems config");

            builder.push("===== Universal tethering system =====");
            universal_tethering_enabled = builder
                    .comment("[EXPERIMENTAL!!!] Whether the universal tethering is enabled. What it does is basically allow any mob from any mod to be infectable by the siliconites [DEFAULT: false]")
                    .define("universal_tethering_enabled", false);
            this.universal_tethering_blacklist = builder.defineList("What mobs will never get tethered by the system [Use system names like modid:mob_name]",
                    Lists.newArrayList(), o -> o instanceof String);
            builder.pop();

            builder.push("===== Mob cap system =====");
            this.cap_max_bulbs = builder
                    .comment("How many bulbs can at maximum exist in the loaded world. Affects performance [Default: 180]")
                    .defineInRange("cap_max_bulbs", 180, 0, Integer.MAX_VALUE);
        }
    }

    static {
        Pair<CommonConfig, ForgeConfigSpec> commonSpecPair = new ForgeConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = commonSpecPair.getLeft();
        SPEC_COMMON = commonSpecPair.getRight();

        Pair<ClientConfig, ForgeConfigSpec> clientSpecPair = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT = clientSpecPair.getLeft();
        SPEC_CLIENT = clientSpecPair.getRight();

        Pair<SystemsConfig, ForgeConfigSpec> systemsSpecPair = new ForgeConfigSpec.Builder().configure(SystemsConfig::new);
        SYSTEMS = systemsSpecPair.getLeft();
        SPEC_SYSTEMS = systemsSpecPair.getRight();
    }

    public static void loadConfig(ForgeConfigSpec config, String path) {
        final CommentedFileConfig file = CommentedFileConfig.builder(new File(path)).sync().autosave().writingMode(WritingMode.REPLACE).build();
        file.load();
        config.setConfig(file);
    }
}
