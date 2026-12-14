package com.skd.cauldroncollection.data;

import com.skd.cauldroncollection.CauldronCollection;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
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
        // 26.3: loot tables, recipes and unlock advancements are reloadable registry objects.
        event.createReloadableRegistryObjects(new RegistrySetBuilder()
                .add(Registries.LOOT_TABLE, ModLootTableProvider.create())
                .add(ModRecipeProvider.create()));
    }
}
