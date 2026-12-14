package com.skd.cauldroncollection.client;

import com.skd.cauldroncollection.init.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

public class CauldronCollectionClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        Block[] all = ModBlocks.allBlocks().toArray(new Block[0]);
        Block[] water = ModBlocks.waterCauldrons().toArray(new Block[0]);

        // Cauldron models have cut-out pixels (and the glass one is see-through).
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), all);

        // Biome-tinted water, like the vanilla water cauldron.
        ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) ->
                level != null && pos != null ? BiomeColors.getAverageWaterColor(level, pos) : -1, water);
    }
}
