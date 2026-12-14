package com.skd.cauldroncollection;

import com.mojang.logging.LogUtils;
import com.skd.cauldroncollection.init.CauldronInteractions;
import com.skd.cauldroncollection.init.ModBlocks;
import com.skd.cauldroncollection.init.ModCreativeTabs;
import com.skd.cauldroncollection.init.ModItems;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod(CauldronCollection.MOD_ID)
public class CauldronCollection
{
    public static final String MOD_ID = "cauldron_collection";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CauldronCollection(FMLJavaModLoadingContext context)
    {
        BusGroup modBusGroup = context.getModBusGroup();

        ModBlocks.BLOCKS.register(modBusGroup);
        ModItems.ITEMS.register(modBusGroup);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modBusGroup);

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::commonSetup);

        LOGGER.info("Cauldron Collection loaded");
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            CauldronInteractions.bootstrap();

            long blocks = ForgeRegistries.BLOCKS.getKeys().stream().filter(key -> MOD_ID.equals(key.getNamespace())).count();
            long items = ForgeRegistries.ITEMS.getKeys().stream().filter(key -> MOD_ID.equals(key.getNamespace())).count();
            LOGGER.info("Cauldron Collection registered {} blocks and {} items in namespace {}", blocks, items, MOD_ID);
        });
    }
}
