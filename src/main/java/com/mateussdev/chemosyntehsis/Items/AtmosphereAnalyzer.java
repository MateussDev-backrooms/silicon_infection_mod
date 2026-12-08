package com.mateussdev.chemosyntehsis.Items;

import com.mateussdev.chemosyntehsis.Core.ModSounds;
import com.mateussdev.chemosyntehsis.Systems.GlobalWarming.GlobalWarmingData;
import com.mateussdev.chemosyntehsis.Util.StaticSiliconiteMethods;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class AtmosphereAnalyzer extends Item {
    public AtmosphereAnalyzer(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        displayDiagnostics(pContext.getLevel(), pContext.getPlayer());

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {

        displayDiagnostics(pLevel, pPlayer);

        return InteractionResultHolder.success(pPlayer.getItemInHand(pUsedHand));
    }

    private void displayDiagnostics(Level pLevel, Player pPlayer) {
        if(pLevel instanceof ServerLevel slvl) {
            GlobalWarmingData globalWarmingData = GlobalWarmingData.get(slvl);

            boolean useFahrenheit = GlobalWarmingData.USE_FAHRENHEIT;
            String unitDisplay = useFahrenheit ? "°F" : "°C";

            float points = globalWarmingData.getPoints();
            float relativeDegrees = useFahrenheit ? globalWarmingData.getRelativeTemperatureFahrenheit() : globalWarmingData.getRelativeTemperature();
            float absoluteDegrees = useFahrenheit ?
                    globalWarmingData.getAbsoluteTemperatureFahrenheit(pLevel, pPlayer.blockPosition())
                    : globalWarmingData.getAbsoluteTemperature(pLevel, pPlayer.blockPosition());

            if(points >= 10000) pPlayer.playSound(ModSounds.ANALYZER_DANGER.get(), 1f, 1f);
            else if(points >= 1000) pPlayer.playSound(ModSounds.ANALYZER_WARNING.get(), 1f, 1f);
            else pPlayer.playSound(ModSounds.ANALYZER_USE.get(), 1f, 1f);
            GlobalWarmingData.PhaseDefinition phaseDefinition = GlobalWarmingData.PHASE_DEFINITIONS[globalWarmingData.getPhase()];



            pPlayer.sendSystemMessage(Component.literal(
                    "[======= ATMOSPHERE ANALYZER =======]"
            ).withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD));

            pPlayer.sendSystemMessage(Component.literal(phaseDefinition.warning).withStyle(phaseDefinition.warningFormatting, ChatFormatting.BOLD));

            pPlayer.sendSystemMessage(Component.literal(
                    "| Volatile greenhouse gas particles per cubic meter: " + points +
                            "\n| Local Surface Temperature: " + String.format("%.2f", absoluteDegrees) + unitDisplay
            ).withStyle(ChatFormatting.GRAY));
            pPlayer.sendSystemMessage(Component.literal(
                    "| Relative Increase: " + String.format("%.2f", relativeDegrees) + unitDisplay
            ).withStyle(phaseDefinition.warningFormatting));
        }
    }
}
