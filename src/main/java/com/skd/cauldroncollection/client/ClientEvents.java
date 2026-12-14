package com.skd.cauldroncollection.client;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.init.ModBlocks;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

@EventBusSubscriber(modid = CauldronCollection.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents
{
    private ClientEvents()
    {
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event)
    {
        Block[] waterCauldrons = ModBlocks.WATER_CAULDRONS.values().stream()
                .map(DeferredHolder::get)
                .toArray(Block[]::new);

        event.register(List.of(BlockTintSources.water()), waterCauldrons);
    }
}
