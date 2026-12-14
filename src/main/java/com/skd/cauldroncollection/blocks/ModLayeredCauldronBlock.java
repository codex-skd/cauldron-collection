package com.skd.cauldroncollection.blocks;

import com.mojang.serialization.MapCodec;
import com.skd.cauldroncollection.init.CauldronInteractions;
import com.skd.cauldroncollection.init.CauldronMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class ModLayeredCauldronBlock extends LayeredCauldronBlock implements MaterialCauldron
{
    public static final MapCodec<LayeredCauldronBlock> CODEC = simpleCodec(properties -> new ModLayeredCauldronBlock(properties));

    private final CauldronMaterial material;
    private final Supplier<Block> emptyCauldron;

    public ModLayeredCauldronBlock(BlockBehaviour.Properties properties)
    {
        this(Biome.Precipitation.RAIN, properties, null, CauldronInteractions.WATER, () -> null);
    }

    public ModLayeredCauldronBlock(Biome.Precipitation precipitation, BlockBehaviour.Properties properties, CauldronMaterial material, CauldronInteraction.Dispatcher interactions, Supplier<Block> emptyCauldron)
    {
        super(precipitation, interactions, properties);
        this.material = material;
        this.emptyCauldron = emptyCauldron;
    }

    @Override
    public MapCodec<LayeredCauldronBlock> codec()
    {
        return CODEC;
    }

    @Override
    public Block getEmptyCauldron()
    {
        return this.emptyCauldron.get();
    }

    @Override
    public Block getWaterCauldron()
    {
        return this;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData)
    {
        Block emptyCauldron = this.getEmptyCauldron();
        return emptyCauldron == null ? ItemStack.EMPTY : new ItemStack(emptyCauldron);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise)
    {
        if (level instanceof ServerLevel serverLevel)
        {
            BlockPos blockPos = pos.immutable();
            effectApplier.runBefore(InsideBlockEffectType.EXTINGUISH, insideEntity ->
            {
                if (insideEntity.isOnFire() && insideEntity.mayInteract(serverLevel, blockPos))
                {
                    ModCauldronHelper.lowerFillLevel(state, level, blockPos);
                }
            });
        }

        effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction)
    {
        return this.material != null && this.material.isFlammable() ? 10 : 0;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction)
    {
        return this.material != null && this.material.isFlammable() ? 5 : 0;
    }
}
