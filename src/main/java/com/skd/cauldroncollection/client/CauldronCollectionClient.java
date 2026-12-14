package com.skd.cauldroncollection.client;

import com.skd.cauldroncollection.init.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class CauldronCollectionClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        Block[] water = ModBlocks.waterCauldrons().toArray(new Block[0]);

        // Biome-tinted water, like the vanilla water cauldron.
        BlockColorRegistry.register(List.of(BlockTintSources.water()), water);
    }
}
