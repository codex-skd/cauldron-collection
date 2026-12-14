package com.skd.cauldroncollection.init;

import com.skd.cauldroncollection.CauldronCollection;
import com.skd.cauldroncollection.blocks.ModCauldronHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Map;

public final class CauldronInteractions
{
    public static final Map<Item, CauldronInteraction> EMPTY = CauldronInteraction.newInteractionMap();
    public static final Map<Item, CauldronInteraction> WATER = CauldronInteraction.newInteractionMap();

    private CauldronInteractions()
    {
    }

    /**
     * Must run after {@link CauldronInteraction#bootStrap()} so that the vanilla maps (and therefore the
     * complete list of dyeable items, banners and shulker boxes) are already populated.
     */
    public static void bootstrap()
    {
        Map<Item, CauldronInteraction> empty = EMPTY;
        empty.put(Items.WATER_BUCKET, CauldronInteractions::fillEmptyWithWaterBucket);
        empty.put(Items.POTION, CauldronInteractions::fillEmptyWithWaterBottle);

        Map<Item, CauldronInteraction> water = WATER;
        water.put(Items.WATER_BUCKET, CauldronInteractions::fillWaterWithWaterBucket);
        water.put(Items.BUCKET, CauldronInteractions::emptyWaterBucket);
        water.put(Items.GLASS_BOTTLE, CauldronInteractions::fillWaterBottle);
        water.put(Items.POTION, CauldronInteractions::addWaterBottle);

        CauldronInteraction.WATER.forEach((item, interaction) ->
        {
            if (interaction == CauldronInteraction.DYED_ITEM)
            {
                water.put(item, CauldronInteractions::washDyedItem);
            }
            else if (interaction == CauldronInteraction.BANNER)
            {
                water.put(item, CauldronInteractions::washBanner);
            }
            else if (interaction == CauldronInteraction.SHULKER_BOX)
            {
                water.put(item, CauldronInteractions::washShulkerBox);
            }
        });
    }

    private static InteractionResult fillEmptyWithWaterBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!level.isClientSide)
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, LayeredCauldronBlock.MAX_FILL_LEVEL);
            level.playSound((Entity) null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult fillEmptyWithWaterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (PotionUtils.getPotion(stack) != Potions.WATER)
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, LayeredCauldronBlock.MIN_FILL_LEVEL);
            level.playSound((Entity) null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult fillWaterWithWaterBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!level.isClientSide)
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, LayeredCauldronBlock.MAX_FILL_LEVEL);
            level.playSound((Entity) null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult emptyWaterBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (state.getValue(LayeredCauldronBlock.LEVEL) != LayeredCauldronBlock.MAX_FILL_LEVEL)
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.setFillLevel(state, level, pos, 0);
            level.playSound((Entity) null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult fillWaterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!level.isClientSide)
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ModCauldronHelper.lowerFillLevel(state, level, pos);
            level.playSound((Entity) null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult addWaterBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (state.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL)
        {
            return InteractionResult.PASS;
        }

        if (PotionUtils.getPotion(stack) != Potions.WATER)
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            Item usedItem = stack.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            level.setBlockAndUpdate(pos, state.cycle(LayeredCauldronBlock.LEVEL));
            level.playSound((Entity) null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult washDyedItem(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (!(stack.getItem() instanceof DyeableLeatherItem dyeable) || !dyeable.hasCustomColor(stack))
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            dyeable.clearColor(stack);
            player.awardStat(Stats.CLEAN_ARMOR);
            ModCauldronHelper.lowerFillLevel(state, level, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult washBanner(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        if (BannerBlockEntity.getPatternCount(stack) <= 0)
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            ItemStack result = stack.copyWithCount(1);
            BannerBlockEntity.removeLastPattern(result);

            if (!player.getAbilities().instabuild)
            {
                stack.shrink(1);
            }

            if (stack.isEmpty())
            {
                player.setItemInHand(hand, result);
            }
            else if (player.getInventory().add(result))
            {
                player.inventoryMenu.sendAllDataToRemote();
            }
            else
            {
                player.drop(result, false);
            }

            player.awardStat(Stats.CLEAN_BANNER);
            ModCauldronHelper.lowerFillLevel(state, level, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult washShulkerBox(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack)
    {
        Block block = Block.byItem(stack.getItem());

        if (!(block instanceof ShulkerBoxBlock))
        {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide)
        {
            ItemStack result = new ItemStack(Blocks.SHULKER_BOX);

            if (stack.hasTag())
            {
                result.setTag(stack.getTag().copy());
            }

            player.setItemInHand(hand, result);
            player.awardStat(Stats.CLEAN_SHULKER_BOX);
            ModCauldronHelper.lowerFillLevel(state, level, pos);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
