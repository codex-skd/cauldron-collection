package com.skd.cauldroncollection;

import com.mojang.logging.LogUtils;
import com.skd.cauldroncollection.init.CauldronInteractions;
import com.skd.cauldroncollection.init.ModBlocks;
import com.skd.cauldroncollection.init.ModCreativeTabs;
import com.skd.cauldroncollection.init.ModItems;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;

@Mod(CauldronCollection.MOD_ID)
public class CauldronCollection
{
    public static final String MOD_ID = "cauldron_collection";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CauldronCollection(IEventBus modEventBus)
    {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);

        LOGGER.info("Cauldron Collection loaded");
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            CauldronInteraction.bootStrap();
            CauldronInteractions.bootstrap();

            long blocks = BuiltInRegistries.BLOCK.keySet().stream().filter(key -> MOD_ID.equals(key.getNamespace())).count();
            long items = BuiltInRegistries.ITEM.keySet().stream().filter(key -> MOD_ID.equals(key.getNamespace())).count();
            LOGGER.info("Cauldron Collection registered {} blocks and {} items in namespace {}", blocks, items, MOD_ID);
        });
    }
}
