package com.skd.cauldroncollection.data;

import com.google.gson.JsonObject;
import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.init.CauldronMaterial;
import com.skd.cauldroncollection.init.ModBlocks;
import com.skd.cauldroncollection.init.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Generates the block states and models for the 19 empty cauldrons and their 19 water cauldrons.
 */
public class ModBlockStateProvider extends ModelProvider
{
    public ModBlockStateProvider(PackOutput output)
    {
        super(output, CauldronCollection.MOD_ID);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks()
    {
        return ModBlocks.BLOCKS.getEntries().stream();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems()
    {
        return ModItems.ITEMS.getEntries().stream();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels)
    {
        new ModBlockModelGenerators(blockModels.blockStateOutput, blockModels.itemModelOutput, blockModels.modelOutput).run();
        new ModItemModelProvider(itemModels.itemModelOutput, itemModels.modelOutput).run();
    }

    private static final class ModBlockModelGenerators extends BlockModelGenerators
    {
        private ModBlockModelGenerators(Consumer<BlockModelDefinitionGenerator> blocks, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput)
        {
            super(blocks, itemModelOutput, modelOutput);
        }

        @Override
        public void run()
        {
            for (CauldronMaterial material : CauldronMaterial.values())
            {
                String name = material.getName();
                Material texture = new Material(Identifier.parse(DatagenHelper.texture(material)));
                boolean glass = material == CauldronMaterial.GLASS;

                Block emptyCauldron = ModBlocks.emptyCauldron(material).get();
                this.blockStateOutput.accept(createSimpleBlock(emptyCauldron,
                        plainVariant(createCauldronModel(emptyCauldron, "minecraft:block/cauldron", texture, null, glass))));

                Block waterCauldron = ModBlocks.waterCauldron(material).get();
                Identifier level1 = createCauldronModel(waterCauldron, "minecraft:block/template_cauldron_level1", texture, "_level1", glass);
                Identifier level2 = createCauldronModel(waterCauldron, "minecraft:block/template_cauldron_level2", texture, "_level2", glass);
                Identifier full = createCauldronModel(waterCauldron, "minecraft:block/template_cauldron_full", texture, "_full", glass);

                this.blockStateOutput.accept(MultiVariantGenerator.dispatch(waterCauldron)
                        .with(PropertyDispatch.initial(LayeredCauldronBlock.LEVEL)
                                .select(1, plainVariant(level1))
                                .select(2, plainVariant(level2))
                                .select(3, plainVariant(full))));
            }
        }

        private Identifier createCauldronModel(Block block, String parent, Material texture, String suffix, boolean glass)
        {
            Identifier id = suffix == null
                    ? ModelLocationUtils.getModelLocation(block)
                    : ModelLocationUtils.getModelLocation(block, suffix);

            this.modelOutput.accept(id, () ->
            {
                JsonObject model = new JsonObject();
                model.addProperty("parent", parent);

                JsonObject textures = new JsonObject();
                textures.addProperty("particle", texture.sprite().toString());
                textures.addProperty("top", texture.sprite().toString());
                textures.addProperty("bottom", texture.sprite().toString());
                textures.addProperty("side", texture.sprite().toString());
                textures.addProperty("inside", texture.sprite().toString());

                if (suffix != null)
                {
                    textures.addProperty("content", "minecraft:block/water_still");
                }

                model.add("textures", textures);

                if (glass)
                {
                    model.addProperty("render_type", "minecraft:cutout");
                }

                return model;
            });

            return id;
        }
    }
}
