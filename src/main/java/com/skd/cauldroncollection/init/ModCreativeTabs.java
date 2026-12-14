package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs
{
    private ModCreativeTabs()
    {
    }

    public static void register()
    {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(CauldronCollection.MOD_ID, "cauldrons"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.cauldron_collection.cauldron"))
                .icon(() -> new ItemStack(ModItems.cauldron(CauldronMaterial.OAK).get()))
                .displayItems((parameters, output) ->
                {
                    for (CauldronMaterial material : CauldronMaterial.values())
                    {
                        output.accept(ModItems.cauldron(material).get());
                    }
                })
                .build());
    }
}
