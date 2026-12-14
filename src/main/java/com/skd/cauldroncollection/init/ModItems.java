package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModItems
{
    private static final Map<CauldronMaterial, BlockItem> CAULDRON_ITEMS = new EnumMap<>(CauldronMaterial.class);

    private ModItems()
    {
    }

    public static void register()
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            BlockItem item = Registry.register(BuiltInRegistries.ITEM,
                    Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_cauldron"),
                    new BlockItem(ModBlocks.emptyCauldron(material).get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_cauldron"))).useBlockDescriptionPrefix()));
            CAULDRON_ITEMS.put(material, item);
        }
    }

    public static Supplier<BlockItem> cauldron(CauldronMaterial material)
    {
        return () -> CAULDRON_ITEMS.get(material);
    }
}
