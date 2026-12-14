package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs
{
    private ModCreativeTabs()
    {
    }

    public static void register()
    {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(CauldronCollection.MOD_ID, "cauldrons"), FabricCreativeModeTab.builder()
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
