package com.skd.cauldroncollection.client;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.init.ModBlocks;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber(modid = CauldronCollection.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents
{
    private ClientEvents()
    {
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event)
    {
        Block[] waterCauldrons = ModBlocks.WATER_CAULDRONS.values().stream()
                .map(DeferredHolder::get)
                .toArray(Block[]::new);

        event.register((state, level, pos, tintIndex) -> level != null && pos != null
                ? BiomeColors.getAverageWaterColor(level, pos)
                : -1, waterCauldrons);
    }
}
