package com.skd.cauldroncollection.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.skd.cauldroncollection.init.CauldronMaterial;
import com.skd.cauldroncollection.init.ModItems;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

/**
 * Generates the item models (26.1.2 item model definitions live in {@code assets/<ns>/items/}).
 * The flat inventory icon is used in the GUI, on the ground, in item frames and on shelves, while
 * the held variants use the real 3D cauldron block model.
 */
public class ModItemModelProvider extends ItemModelGenerators
{
    public ModItemModelProvider(ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput)
    {
        super(itemModelOutput, modelOutput);
    }

    @Override
    public void run()
    {
        for (CauldronMaterial material : CauldronMaterial.values())
        {
            Item item = ModItems.cauldron(material).get();
            String name = material.getName();

            Identifier icon = ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item),
                    TextureMapping.layer0(item), this.modelOutput);

            Identifier held = ModelLocationUtils.getModelLocation(item, "_held");
            this.modelOutput.accept(held, () -> createHeldModel(name));

            ItemModel.Unbaked flatModel = ItemModelUtils.plainModel(icon);
            ItemModel.Unbaked inHandModel = ItemModelUtils.plainModel(held);
            this.itemModelOutput.accept(item, createFlatModelDispatch(flatModel, inHandModel));
        }
    }

    private static JsonObject createHeldModel(String name)
    {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "cauldron_collection:block/" + name + "_cauldron");

        JsonObject display = new JsonObject();
        display.add("thirdperson_righthand", transform(75.0F, 45.0F, 0.0F, 0.0F, 2.5F, 0.0F, 0.375F));
        display.add("thirdperson_lefthand", transform(75.0F, 45.0F, 0.0F, 0.0F, 2.5F, 0.0F, 0.375F));
        display.add("firstperson_righthand", transform(0.0F, 45.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        display.add("firstperson_lefthand", transform(0.0F, 225.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        model.add("display", display);

        return model;
    }

    private static JsonObject transform(float rotationX, float rotationY, float rotationZ, float translationX, float translationY, float translationZ, float scale)
    {
        JsonObject transform = new JsonObject();
        transform.add("rotation", array(rotationX, rotationY, rotationZ));
        transform.add("translation", array(translationX, translationY, translationZ));
        transform.add("scale", array(scale, scale, scale));
        return transform;
    }

    private static JsonArray array(float... values)
    {
        JsonArray array = new JsonArray(values.length);

        for (float value : values)
        {
            array.add(value);
        }

        return array;
    }
}
