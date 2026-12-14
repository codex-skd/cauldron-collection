package com.skd.cauldroncollection;

import com.mojang.logging.LogUtils;
import com.skd.cauldroncollection.init.CauldronInteractions;
import com.skd.cauldroncollection.init.ModBlocks;
import com.skd.cauldroncollection.init.ModCreativeTabs;
import com.skd.cauldroncollection.init.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;

public class CauldronCollection implements ModInitializer
{
    public static final String MOD_ID = "cauldron_collection";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize()
    {
        ModBlocks.register();
        ModItems.register();
        ModCreativeTabs.register();

        CauldronInteractions.bootstrap();

        long blocks = BuiltInRegistries.BLOCK.keySet().stream().filter(key -> MOD_ID.equals(key.getNamespace())).count();
        long items = BuiltInRegistries.ITEM.keySet().stream().filter(key -> MOD_ID.equals(key.getNamespace())).count();
        LOGGER.info("Cauldron Collection registered {} blocks and {} items in namespace {}", blocks, items, MOD_ID);
    }
}
