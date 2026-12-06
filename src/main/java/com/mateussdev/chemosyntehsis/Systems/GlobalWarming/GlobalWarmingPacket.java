package com.mateussdev.chemosyntehsis.Systems.GlobalWarming;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record GlobalWarmingPacket(ResourceKey<Level> dimension, float points) {
    public static void encode(GlobalWarmingPacket p, FriendlyByteBuf buf) {
        buf.writeResourceKey(p.dimension);
        buf.writeFloat(p.points);
    }
    public static GlobalWarmingPacket decode(FriendlyByteBuf buf) {
        return new GlobalWarmingPacket(buf.readResourceKey(Registries.DIMENSION), buf.readFloat());
    }
    public static void handle(GlobalWarmingPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> GlobalWarmingClientState.setTarget(p.dimension, p.points));
        ctx.get().setPacketHandled(true);
    }
}
