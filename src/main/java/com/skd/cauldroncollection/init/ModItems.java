package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, CauldronCollection.MOD_ID);
    public static final Map<CauldronMaterial, DeferredHolder<Item, BlockItem>> CAULDRON_ITEMS = new EnumMap<>(CauldronMaterial.class);

    static
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, material.getName() + "_cauldron"));

            DeferredHolder<Item, BlockItem> item = ITEMS.register(material.getName() + "_cauldron",
                    () -> new BlockItem(ModBlocks.emptyCauldron(material).get(), new Item.Properties().setId(key).useBlockDescriptionPrefix()));
            CAULDRON_ITEMS.put(material, item);
        }
    }

    private ModItems()
    {
    }

    public static DeferredHolder<Item, BlockItem> cauldron(CauldronMaterial material)
    {
        return CAULDRON_ITEMS.get(material);
    }

    public static List<Item> allItems()
    {
        List<Item> items = new ArrayList<>(CauldronMaterial.values().length);

        for (CauldronMaterial material : CauldronMaterial.values())
        {
            items.add(CAULDRON_ITEMS.get(material).get());
        }

        return items;
    }
}
