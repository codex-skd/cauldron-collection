package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.blocks.ModCauldronBlock;
import com.skd.cauldroncollection.blocks.ModLayeredCauldronBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, CauldronCollection.MOD_ID);
    public static final Map<CauldronMaterial, DeferredHolder<Block, ModCauldronBlock>> EMPTY_CAULDRONS = new EnumMap<>(CauldronMaterial.class);
    public static final Map<CauldronMaterial, DeferredHolder<Block, ModLayeredCauldronBlock>> WATER_CAULDRONS = new EnumMap<>(CauldronMaterial.class);

    static
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            ResourceKey<Block> emptyKey = blockKey(material.getName() + "_cauldron");
            ResourceKey<Block> waterKey = blockKey(material.getName() + "_water_cauldron");

            DeferredHolder<Block, ModCauldronBlock> emptyCauldron = BLOCKS.register(material.getName() + "_cauldron",
                    () -> new ModCauldronBlock(material.createProperties().setId(emptyKey), material, CauldronInteractions.EMPTY,
                            () -> WATER_CAULDRONS.get(material).get()));
            EMPTY_CAULDRONS.put(material, emptyCauldron);

            DeferredHolder<Block, ModLayeredCauldronBlock> waterCauldron = BLOCKS.register(material.getName() + "_water_cauldron",
                    () -> new ModLayeredCauldronBlock(Biome.Precipitation.RAIN, material.createProperties().setId(waterKey), material, CauldronInteractions.WATER,
                            () -> EMPTY_CAULDRONS.get(material).get()));
            WATER_CAULDRONS.put(material, waterCauldron);
        }
    }

    private ModBlocks()
    {
    }

    public static DeferredHolder<Block, ModCauldronBlock> emptyCauldron(CauldronMaterial material)
    {
        return EMPTY_CAULDRONS.get(material);
    }

    public static DeferredHolder<Block, ModLayeredCauldronBlock> waterCauldron(CauldronMaterial material)
    {
        return WATER_CAULDRONS.get(material);
    }

    public static List<Block> allBlocks()
    {
        List<Block> blocks = new ArrayList<>(CauldronMaterial.values().length * 2);

        for (CauldronMaterial material : CauldronMaterial.values())
        {
            blocks.add(EMPTY_CAULDRONS.get(material).get());
            blocks.add(WATER_CAULDRONS.get(material).get());
        }

        return blocks;
    }

    private static ResourceKey<Block> blockKey(String path)
    {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, path));
    }
}
