package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, CauldronCollection.MOD_ID);
    public static final Map<CauldronMaterial, DeferredHolder<Item, BlockItem>> CAULDRON_ITEMS = new EnumMap<>(CauldronMaterial.class);

    static
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            DeferredHolder<Item, BlockItem> item = ITEMS.register(material.getName() + "_cauldron",
                    () -> new BlockItem(ModBlocks.emptyCauldron(material).get(), new Item.Properties()));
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
}
