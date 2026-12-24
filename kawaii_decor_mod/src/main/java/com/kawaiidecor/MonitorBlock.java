package com.kawaiidecor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A monitor that can share its block with a keyboard. */
public class MonitorBlock extends DecorBlock {
    public static final BooleanProperty KEYBOARD = BooleanProperty.of("keyboard");
    public static final BooleanProperty ON = BooleanProperty.of("on");
    public static final MapCodec<MonitorBlock> CODEC = createCodec(MonitorBlock::new);

    public MonitorBlock(Settings settings) {
        super(settings, 0, 0, 2, 16, 14, 14);
        setDefaultState(getDefaultState().with(KEYBOARD, false).with(ON, true));
    }

    @Override
    protected MapCodec<? extends MonitorBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(KEYBOARD, ON);
    }

    /** Hold a keyboard to add it. Empty hand: screen on/off. Sneak with an empty hand to take the keyboard back. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        boolean add = !state.get(KEYBOARD)
                && held.isOf(Registries.ITEM.get(new Identifier(KawaiiDecor.MOD_ID, "white_keyboard")));
        boolean take = state.get(KEYBOARD) && hand == Hand.MAIN_HAND && held.isEmpty() && player.isSneaking();
        if (!add && !take) {
            if (hand == Hand.MAIN_HAND && held.isEmpty() && !player.isSneaking()) {
                if (!world.isClient) {
                    world.setBlockState(pos, state.cycle(ON), Block.NOTIFY_ALL);
                    world.playSound(null, pos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.5f, 1.5f);
                }
                return ActionResult.success(world.isClient);
            }
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            world.setBlockState(pos, state.with(KEYBOARD, add), Block.NOTIFY_ALL);
            if (add && !player.getAbilities().creativeMode) {
                held.decrement(1);
            }
            if (take) {
                ItemStack stack = new ItemStack(Registries.ITEM.get(new Identifier(KawaiiDecor.MOD_ID, "white_keyboard")));
                if (!player.getInventory().insertStack(stack)) {
                    player.dropItem(stack, false);
                }
            }
            world.playSound(null, pos, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.6f, 1.5f);
        }
        return ActionResult.success(world.isClient);
    }

    /** Turned slightly; sneak-right-click with an empty hand (no keyboard attached) to swap which way it leans. */
    public static class Angled extends MonitorBlock {
        public static final BooleanProperty LEFT = BooleanProperty.of("left");
        public static final MapCodec<Angled> CODEC = createCodec(Angled::new);

        public Angled(Settings settings) {
            super(settings);
            setDefaultState(getDefaultState().with(LEFT, true));
        }

        @Override
        protected MapCodec<Angled> getCodec() {
            return CODEC;
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(LEFT);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                  Hand hand, BlockHitResult hit) {
            ActionResult result = super.onUse(state, world, pos, player, hand, hit);
            if (result != ActionResult.PASS || hand != Hand.MAIN_HAND
                    || !player.getMainHandStack().isEmpty() || !player.isSneaking()) {
                return result;
            }
            if (!world.isClient) {
                world.setBlockState(pos, state.cycle(LEFT), Block.NOTIFY_ALL);
            }
            return ActionResult.success(world.isClient);
        }
    }
}
