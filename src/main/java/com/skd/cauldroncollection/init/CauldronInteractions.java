package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.blocks.ModCauldronHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class CauldronInteractions
{
    public static final CauldronInteraction.Dispatcher EMPTY = new CauldronInteraction.Dispatcher();
    public static final CauldronInteraction.Dispatcher WATER = new CauldronInteraction.Dispatcher();

    private CauldronInteractions()
    {
    }

    /**
     * Populates our own interaction maps. We deliberately do not reuse the vanilla
     * {@code CauldronInteractions.EMPTY/WATER} dispatchers so that vanilla cauldrons keep their
     * own behaviour and our cauldrons never turn into a vanilla cauldron.
     */
    public static void bootstrap()
    {
        EMPTY.put(Items.WATER_BUCKET, CauldronInteractions::fillEmptyWithWaterBucket);
        EMPTY.put(Items.POTION, CauldronInteractions::fillEmptyWithWaterBottle);

        WATER.put(Items.WATER_BUCKET, CauldronInteractions::fillWaterWithWaterBucket);
        WATER.put(Items.BUCKET, CauldronInteractions::emptyWaterBucket);
        WATER.put(Items.GLASS_BOTTLE, CauldronInteractions::fillWaterBottle);
        WATER.put(Items.POTION, CauldronInteractions::addWaterBottle);

        WATER.put(ItemTags.CAULDRON_CAN_REMOVE_DYE, CauldronInteractions::washDyedItem);
        WATER.put(ItemTags.BANNERS, CauldronInteractions::washBanner);
        WATER.put(ItemTags.SHULKER_BOXES, CauldronInteractions::washShulkerBox);
    }

    private static InteractionResult fillEmptyWithWaterBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!level.isClientSide())
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, LayeredCauldronBlock.MAX_FILL_LEVEL);
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult fillEmptyWithWaterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);

        if (contents == null || !contents.is(Potions.WATER))
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide())
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, LayeredCauldronBlock.MIN_FILL_LEVEL);
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult fillWaterWithWaterBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!level.isClientSide())
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, LayeredCauldronBlock.MAX_FILL_LEVEL);
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult emptyWaterBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (state.getValue(LayeredCauldronBlock.LEVEL) != LayeredCauldronBlock.MAX_FILL_LEVEL)
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide())
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, 0);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult fillWaterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!level.isClientSide())
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult addWaterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (state.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL)
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);

        if (contents == null || !contents.is(Potions.WATER))
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide())
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            level.setBlockAndUpdate(pos, state.cycle(LayeredCauldronBlock.LEVEL));
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult washDyedItem(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!stack.has(DataComponents.DYED_COLOR))
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide())
        {
            stack.remove(DataComponents.DYED_COLOR);
            player.awardStat(Stats.CLEAN_ARMOR);
            ModCauldronHelper.lowerFillLevel(state, level, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult washBanner(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        BannerPatternLayers layers = stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);

        if (layers.layers().isEmpty())
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide())
        {
            ItemStack result = stack.copyWithCount(1);
            result.set(DataComponents.BANNER_PATTERNS, layers.removeLast());
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result, false));
            player.awardStat(Stats.CLEAN_BANNER);
            ModCauldronHelper.lowerFillLevel(state, level, pos);
        }

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult washShulkerBox(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        Block block = Block.byItem(stack.getItem());

        if (!(block instanceof ShulkerBoxBlock))
        {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide())
        {
            ItemStack result = stack.transmuteCopy(Blocks.SHULKER_BOX, 1);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result, false));
            player.awardStat(Stats.CLEAN_SHULKER_BOX);
            ModCauldronHelper.lowerFillLevel(state, level, pos);
        }

        return InteractionResult.SUCCESS;
    }
}
