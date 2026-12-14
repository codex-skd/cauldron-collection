package com.skd.cauldroncollection.data;

import com.skd.cauldroncollection.CauldronCollection;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.RegistryDataBuilder;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = CauldronCollection.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DataGenerators
{
    private DataGenerators()
    {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event)
    {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        // The 26.1.2 ModelProvider generates block states, models and the item model definitions.
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output));

        // 26.3: recipes + unlock advancements are a reloadable registry layer, written by a registries datapack generator.
        var dataLayers = RegistryDataBuilder.of()
                .modid(CauldronCollection.MOD_ID)
                .reloadable(set -> set
                        .add(Registries.LOOT_TABLE, ModLootTableProvider.create())
                        .add(ModRecipeProvider.create()));
        generator.addProvider(event.includeServer(), dataLayers.reloadableGenerator(output));
    }
}
