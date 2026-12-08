package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import com.mateussdev.chemosyntehsis.Config;
import com.mateussdev.chemosyntehsis.Core.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class GlobalWarmingData extends SavedData {

    //TODO: Make the system chunk-based, having a heatmap of activity and local effects
    //Keep the global temperature too

    private static final String DATA_SAVE_NAME = "silicon_greenhousePoints";
    private float greenhousePoints = 0;

    //One degree is X amount of points
    public static final float POINT_TO_DEGREE_FACTOR = 500.0f;

    //Preconfigured dimension thingies
    public static final Map<ResourceLocation, DimensionConfig> DIM_CONFIGS = new HashMap<>();
    public static final DimensionConfig DEFAULT_DIM_CONFIG = new DimensionConfig(0, 0f);

    //Display config
    public static final boolean USE_FAHRENHEIT = Config.SYSTEMS.warming_use_fahrenheit.get();

    public DimensionConfig currentDimConfig;

    public static final PhaseDefinition[] PHASE_DEFINITIONS = {
            new PhaseDefinition(
                    "Dormant",
                    Config.SYSTEMS.warming_phase_0_points.get(),
                    "",
                    ChatFormatting.WHITE
            ),
            new PhaseDefinition(
                    "Interphase",
                    Config.SYSTEMS.warming_phase_1_points.get(),
                    "[CAUTION!] Significant increase in ambient temperature detected!",
                    ChatFormatting.DARK_GRAY
            ),
            new PhaseDefinition(
                    "Prophase",
                    Config.SYSTEMS.warming_phase_2_points.get(),
                    "[WARNING!] Ambient temperature is high enough to melt ice. Expect the ice caps and snow to gradually melt.",
                    ChatFormatting.YELLOW
            ),
            new PhaseDefinition(
                    "Metaphase",
                    Config.SYSTEMS.warming_phase_3_points.get(),
                    "[DANGER!] High temperatures cause droughts in farmland. Rainfall has been reduced to zero, ice melts faster.",
                    ChatFormatting.GOLD
            ),
            new PhaseDefinition(
                    "Anaphase",
                    Config.SYSTEMS.warming_phase_4_points.get(),
                    "[DANGER!] The ambient temperature is high enough to kill most plantlife near the surface All plantlife is expected to go extinct in the few coming days" +
                            "\n[!] Risk of heat stroke, wear protective gear or go underground to survive",
                    ChatFormatting.RED
            ),
            new PhaseDefinition(
                    "Telophase",
                    Config.SYSTEMS.warming_phase_5_points.get(),
                    "[EXTINCTION]: The high temperature compromised the ozone layer, scorching the blocks on the surface" +
                            "\n[!] Above-ground organisms are expected to go extinct from temperature burns" +
                            "\n[!] Wooden structures may rarely catch flames",
                    ChatFormatting.RED
            ),
            new PhaseDefinition(
                    "Cytokinesis",
                    Config.SYSTEMS.warming_phase_6_points.get(),
                    "[§kHOPELESS§r] §4Wooden structures burn, any living organism that managed to survive on the surface will burn. Water in the lakes, rivers and oceans started to boil and will soon evaporate" +
                            "\nGod save us now",
                    ChatFormatting.DARK_RED
            ),
    };

    public static class PhaseDefinition {
        public String phaseName;
        public int threshold;
        public String warning;
        public ChatFormatting warningFormatting;

        public PhaseDefinition(String phaseName, int threshold, String warning, ChatFormatting warningFormatting) {
            this.phaseName = phaseName;
            this.threshold = threshold;
            this.warningFormatting = warningFormatting;
            this.warning = warning;
        }
    }

    public static class DimensionConfig {
        public int startingPoints = 0;
        public float offsetTemperatureDegrees = 0;
        public DimensionConfig(int startingPoints, float offsetTemperatureDegrees) {
            this.startingPoints = startingPoints;
            this.offsetTemperatureDegrees = offsetTemperatureDegrees;
        }
    }

    public static DimensionConfig parseDimensionConfig(String dimensionConfig) {
        try {
            String[] split = dimensionConfig.split(";");
            ResourceLocation dimension = ResourceLocation.tryParse(split[0].trim());
            if(dimension == null) return null;
            int pointOffset = Integer.parseInt(split[1].trim());
            float offsetTemperature = Float.parseFloat(split[2].trim());
            return new DimensionConfig(pointOffset, offsetTemperature);
        } catch (Exception e) {
            return null;
        }
    }

    public static GlobalWarmingData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                GlobalWarmingData::load,
                () -> createFresh(level),
                DATA_SAVE_NAME
        );
    }

    public static GlobalWarmingData createFresh(ServerLevel level) {
        GlobalWarmingData data = new GlobalWarmingData();
        DimensionConfig dimensionConfig = DIM_CONFIGS.getOrDefault(level.dimension().location(), DEFAULT_DIM_CONFIG);
        data.setPoints(dimensionConfig.startingPoints);
        data.setDirty();
        data.currentDimConfig = dimensionConfig;
        return data;
    }

    public void addPoints(float amount) {
        greenhousePoints += amount;
        setDirty();
    }

    //This also makes messages
    public void addPointsFancy(float amount, ServerLevel level) {
        int oldPhase = getPhase();
        greenhousePoints += amount;
        setDirty();

        //Do messages
        if (oldPhase != getPhase()) {
            oldPhase = getPhase();
            for (ServerPlayer player : level.players()) {   // players of THIS dimension only
                player.playNotifySound(ModSounds.PHASE_CHANGE.get(), SoundSource.MASTER, 1f, 1f-(oldPhase/12f));
                player.sendSystemMessage(Component.literal(PHASE_DEFINITIONS[oldPhase].phaseName));
            }
        }
    }

    public float getPoints() {
        return greenhousePoints;
    }

    public void setPoints(float points) {
        greenhousePoints = points;
        setDirty();
    }

    public static GlobalWarmingData load(CompoundTag tag) {
        GlobalWarmingData data = new GlobalWarmingData();
        data.greenhousePoints = tag.getFloat("GreenhousePoints");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putFloat("GreenhousePoints", greenhousePoints);
        return tag;
    }

    public float getRelativeTemperature() {
        return greenhousePoints / POINT_TO_DEGREE_FACTOR;
    }

    public float getRelativeTemperatureFahrenheit() {
        return getRelativeTemperature() * (9f/5f) + 32f;
    }

    public float getAbsoluteTemperature(Level level, BlockPos pos) {
        Biome biome = level.getBiome(pos).value();
        float biomeBaseTemp = Math.min(biome.getBaseTemperature()*25, 45); //transform biome temperature into Celsius.

        long dayTime = level.getDayTime() % 24000L;
        double timeRatio = dayTime / 24000.0;
        double sunFactor = -Math.cos(timeRatio * 2 * Math.PI);
        float timeAdditionalTemp = (float)(sunFactor * 5.0f); //+-5C based on time of day
        float dimensionTempOffset = DIM_CONFIGS.getOrDefault(level.dimension().location(), DEFAULT_DIM_CONFIG).offsetTemperatureDegrees;
        float yFactor = Math.min(Math.max((level.getSeaLevel() - pos.getY()) / 10f, 0), 20f); //caves r cold

        return getRelativeTemperature() + biomeBaseTemp - timeAdditionalTemp - yFactor + dimensionTempOffset;
    }

    //I use celsius so if I wanna hook-up absolute temperature to thingz i will use C :P
    public float getAbsoluteTemperatureFahrenheit(Level level, BlockPos pos) {
        return getAbsoluteTemperature(level, pos) * (9f/5f) + 32f;
    }

    public int getPhase() {
        int phase = 0;
        for (int i = 0; i < PHASE_DEFINITIONS.length; i++) {
            if (greenhousePoints >= PHASE_DEFINITIONS[i].threshold) {
                phase = i;
            }
        }
        return phase;
    }


}
