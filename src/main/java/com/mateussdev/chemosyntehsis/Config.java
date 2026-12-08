package com.mateussdev.chemosyntehsis;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.google.common.collect.Lists;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingData;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

        //Global configs//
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

        //Per-mob configs//
        //Vascular roller
        public final ForgeConfigSpec.IntValue vasc_roller_harpoon_cooldown;

        public CommonConfig(ForgeConfigSpec.Builder builder) {
            builder.push("Chemosynthesis Common config");

            builder.push("Global configuration ");
            builder.push("All siliconites ");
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

            builder.push("Tethered mobs ");
            this.tethered_tether_chance = builder
                    .comment("What is the chance for a tethered mob to tether another mob. Value between 0-1. [DEFAULT: 0.6]")
                    .defineInRange("tethered_tether_chance", 0.6, 0, 1);
            builder.pop();

            builder.push("Metabolized mobs ");
            this.metabolized_tether_chance = builder
                    .comment("What is the chance for a metabolized mob to tether another mob. Value between 0-1. [DEFAULT: 0.6]")
                    .defineInRange("metabolized_tether_chance", 0.6, 0, 1);
            this.metabolized_dodge_chance = builder
                    .comment("What is the chance for a metabolized mob to dodge an attack/projectile. Value between 0-1. [DEFAULT: 0.75]")
                    .defineInRange("metabolized_dodge_chance", 0.75, 0, 1);
            builder.pop();

            builder.push("Hybrid mobs ");
            this.hybrid_tether_chance = builder
                    .comment("What is the chance for a hybrid mob to tether another mob. Value between 0-1. [DEFAULT: 0.5]")
                    .defineInRange("hybrid_tether_chance", 0.5, 0, 1);
            builder.pop();

            builder.push("Gibs ");
            this.gib_merge_requirement = builder
                    .comment("How many gibs are required at minimum to transform into a pile of flesh block. [DEFAULT: 4]")
                    .defineInRange("gib_merge_requirement", 4, 0, Integer.MAX_VALUE);
            this.gib_merge_radius = builder
                    .comment("The radius in blocks on how far away gibs will look for other gibs. Affects performance. [DEFAULT: 3]")
                    .defineInRange("gib_merge_radius", 3, 0, 1);
            builder.pop();

            builder.push("Vegetative mobs ");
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

            builder.push("Specific mob configuration ");
            builder.push("Vascular roller ");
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
        //Universal tethering system//
        public final ForgeConfigSpec.BooleanValue universal_tethering_enabled;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> universal_tethering_blacklist;

        //Mob cap system//
        public final ForgeConfigSpec.IntValue cap_max_bulbs;

        //Global warming system//
        
        public final ForgeConfigSpec.IntValue warming_phase_0_points;
        public final ForgeConfigSpec.IntValue warming_phase_1_points;
        public final ForgeConfigSpec.IntValue warming_phase_2_points;
        public final ForgeConfigSpec.IntValue warming_phase_3_points;
        public final ForgeConfigSpec.IntValue warming_phase_4_points;
        public final ForgeConfigSpec.IntValue warming_phase_5_points;
        public final ForgeConfigSpec.IntValue warming_phase_6_points;
        
        public final ForgeConfigSpec.BooleanValue warming_evaporate_water;
        public final ForgeConfigSpec.BooleanValue warming_use_fahrenheit;

        public final ForgeConfigSpec.ConfigValue<List<? extends String>> warming_dimension_blacklist;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> warming_dimension_start_config;

        public SystemsConfig(ForgeConfigSpec.Builder builder) {
            builder.push("Chemosynthesis Systems config");

            builder.push("Universal tethering system ");
            universal_tethering_enabled = builder
                    .comment("[EXPERIMENTAL!!!] Whether the universal tethering is enabled. What it does is basically allow any mob from any mod to be infectable by the siliconites [DEFAULT: false]")
                    .define("universal_tethering_enabled", false);
            this.universal_tethering_blacklist = builder.defineList("What mobs will never get tethered by the system [Use system names like modid:mob_name]",
                    Lists.newArrayList(), o -> o instanceof String);
            builder.pop();

            builder.push("Mob cap system ");
            this.cap_max_bulbs = builder
                    .comment("How many bulbs can at maximum exist in the loaded world. Affects performance [Default: 180]")
                    .defineInRange("cap_max_bulbs", 180, 0, Integer.MAX_VALUE);
            builder.pop();

            builder.push("Global warming system ");
            this.warming_use_fahrenheit = builder
                    .comment("Whether to use Fahrenheit instead of Celsius when displaying the temperature [DEFAULT: false]")
                    .define("warming_use_fahrenheit", false);
            builder.push("Phase set-up");
            this.warming_phase_0_points = builder
                    .comment("At how many points Phase 0 (Dormant) starts [Default: 0]")
                    .defineInRange("warming_phase_0_points", 0, 0, Integer.MAX_VALUE);
            this.warming_phase_1_points = builder
                    .comment("At how many points Phase 1 (Interphase) starts [Default: 200]")
                    .defineInRange("warming_phase_1_points", 200, 0, Integer.MAX_VALUE);
            this.warming_phase_2_points = builder
                    .comment("At how many points Phase 2 (Prophase) starts [Default: 1000]")
                    .defineInRange("warming_phase_2_points", 1000, 0, Integer.MAX_VALUE);
            this.warming_phase_3_points = builder
                    .comment("At how many points Phase 3 (Metaphase) starts [Default: 2500]")
                    .defineInRange("warming_phase_3_points", 2500, 0, Integer.MAX_VALUE);
            this.warming_phase_4_points = builder
                    .comment("At how many points Phase 4 (Anaphase) starts [Default: 10000]")
                    .defineInRange("warming_phase_4_points", 10000, 0, Integer.MAX_VALUE);
            this.warming_phase_5_points = builder
                    .comment("At how many points Phase 5 (Telophase) starts [Default: 25000]")
                    .defineInRange("warming_phase_5_points", 25000, 0, Integer.MAX_VALUE);
            this.warming_phase_6_points = builder
                    .comment("At how many points Phase 6 (Cytokinesis) starts [Default: 50000]")
                    .defineInRange("warming_phase_6_points", 50000, 0, Integer.MAX_VALUE);
            builder.pop();
            
            builder.push("Dimension Global warming config");
            this.warming_dimension_blacklist = builder
                    .comment("Dimensions that will never be affected by the Global Warming system. Use mod_id:* to exclude a whole mod. [Default: []]")
                    .defineListAllowEmpty("warming_dimension_blacklist", List.of(),
                            o -> o instanceof String s && ResourceLocation.tryParse(s.replace("*", "x")) != null);
            this.warming_dimension_start_config = builder
                    .comment("Determine the starting global warming points and temperature offset (In Celsius) for specific dimensions.",
                            "Format: mod_id:dimension;temperature_offset;starting_points",
                            "Any dimension not written here by default uses 0 offset and 0 extra points")
                    .defineListAllowEmpty("warming_dimension_start_config", List.of(
                            "minecraft:the_nether;500;20",
                            "minecraft:the_end;0;-10"
                    ), o -> o instanceof String s && GlobalWarmingData.parseDimensionConfig(s) != null);
            
            
            this.warming_evaporate_water = builder
                    .comment("Determines whether the latest phase of global warming turns off infinite water sources and evaporates water. Disable when using mods that change how fluids work [DEFAULT: true]")
                    .define("evaporate_water", true);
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
