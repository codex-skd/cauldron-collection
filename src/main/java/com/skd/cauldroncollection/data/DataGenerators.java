package com.skd.cauldroncollection.data;

import com.skd.cauldroncollection.CauldronCollection;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = CauldronCollection.MOD_ID)
public final class DataGenerators
{
    private DataGenerators()
    {
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event)
    {
        // The 26.1.2 ModelProvider generates block states, models and the item model definitions.
        event.createProvider(ModBlockStateProvider::new);
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event)
    {
        event.createProvider(ModLootTableProvider::new);
        event.createProvider(ModRecipeProvider.Runner::new);
    }
}
