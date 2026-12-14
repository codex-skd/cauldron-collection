package com.skd.cauldroncollection.data;

import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;

/**
 * Loot tables are a registry bootstrap in 26.3: {@link #create()} is added to the reloadable layer in {@link DataGenerators}.
 */
public final class ModLootTableProvider
{
    private ModLootTableProvider()
    {
    }

    public static SingleRegistryBootstrap<LootTable> create()
    {
        return new LootTableProvider(Set.of(), List.of(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK)));
    }
}
