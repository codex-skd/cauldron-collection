package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.blocks.ModCauldronBlock;
import com.skd.cauldroncollection.blocks.ModLayeredCauldronBlock;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModBlocks
{
    private static final Map<CauldronMaterial, ModCauldronBlock> EMPTY_CAULDRONS = new EnumMap<>(CauldronMaterial.class);
    private static final Map<CauldronMaterial, ModLayeredCauldronBlock> WATER_CAULDRONS = new EnumMap<>(CauldronMaterial.class);

    private ModBlocks()
    {
    }

    private static ResourceKey<Block> blockKey(String name)
    {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, name));
    }

    public static void register()
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            ModCauldronBlock emptyCauldron = Registry.register(BuiltInRegistries.BLOCK,
                    Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_cauldron"),
                    new ModCauldronBlock(material.createProperties().setId(blockKey(material.getName() + "_cauldron")), material, CauldronInteractions.EMPTY, () -> WATER_CAULDRONS.get(material)));
            EMPTY_CAULDRONS.put(material, emptyCauldron);

            ModLayeredCauldronBlock waterCauldron = Registry.register(BuiltInRegistries.BLOCK,
                    Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_water_cauldron"),
                    new ModLayeredCauldronBlock(Biome.Precipitation.RAIN, material.createProperties().setId(blockKey(material.getName() + "_water_cauldron")), material, CauldronInteractions.WATER, () -> EMPTY_CAULDRONS.get(material)));
            WATER_CAULDRONS.put(material, waterCauldron);

            if (material.isFlammable())
            {
                FlammableBlockRegistry.getDefaultInstance().add(emptyCauldron, 10, 5);
                FlammableBlockRegistry.getDefaultInstance().add(waterCauldron, 10, 5);
            }
        }
    }

    public static Supplier<ModCauldronBlock> emptyCauldron(CauldronMaterial material)
    {
        return () -> EMPTY_CAULDRONS.get(material);
    }

    public static Supplier<ModLayeredCauldronBlock> waterCauldron(CauldronMaterial material)
    {
        return () -> WATER_CAULDRONS.get(material);
    }

    public static List<Block> allBlocks()
    {
        List<Block> blocks = new ArrayList<>(EMPTY_CAULDRONS.values());
        blocks.addAll(WATER_CAULDRONS.values());
        return blocks;
    }

    public static List<Block> waterCauldrons()
    {
        return new ArrayList<>(WATER_CAULDRONS.values());
    }
}
