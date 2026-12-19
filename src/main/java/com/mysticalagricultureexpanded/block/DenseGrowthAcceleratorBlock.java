package com.mysticalagricultureexpanded.block;

import com.blakebr0.cucumber.block.BaseBlock;
import com.blakebr0.cucumber.iface.IHoverTextProvider;
import com.blakebr0.cucumber.util.FeatureFlag;
import com.mysticalagricultureexpanded.config.FeatureGated;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.config.ModFeatureFlags;
import com.mysticalagricultureexpanded.lib.DenseAcceleratorStack;
import com.mysticalagricultureexpanded.lib.DenseAcceleratorTier;
import com.mysticalagricultureexpanded.lib.GrowthAccelerators;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Nine Growth Accelerators of one tier in a single block: 1/9 of the range, 9 random ticks per growth cycle instead of 1
 * (both configurable, see {@link ModConfigs}).
 * <p>
 * Each block finds and boosts its plant on its own, the same way as MA's (see {@link DenseAcceleratorStack}), but
 * <b>an unbroken run of them is ticked as one unit.</b> Only the top block of the run (the head) has a scheduled tick:
 * once per cycle it goes down the run, and each block boosts its plant and lights up ({@link #ACTIVE}) if it has one in
 * range. The blocks below the head are fully dormant, with no scheduled tick, until the block above them changes. If the
 * head is removed, the next one down is notified through {@link #updateShape} and takes over. Runs separated by a gap
 * each have their own head.
 * <p>
 * Normal Growth Accelerators stop affecting any plant a dense accelerator is boosting, so the two can't be stacked on
 * the same plant (see {@code GrowthAcceleratorBlockMixin}).
 * <p>
 * When its tier is disabled in the config, a placed block stays in the world but does nothing and stays unlit.
 */
public class DenseGrowthAcceleratorBlock extends BaseBlock implements IHoverTextProvider, FeatureGated {
    /** Whether this block had a plant in range last cycle, fully grown or not. Drives the glowing vents. */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    /**
     * Which part of the vent light animation this block shows, from its height ({@code y mod 3}), so the light flows
     * from one block into the next instead of every block in a stack flashing at once.
     */
    public static final IntegerProperty LIGHT_PHASE = IntegerProperty.create("light_phase", 0, 2);

    /** Changes only our own properties: no block updates, no shape updates, no {@code onPlace}. */
    private static final int SILENT_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE;

    private final DenseAcceleratorTier tier;

    public DenseGrowthAcceleratorBlock(Identifier id, DenseAcceleratorTier tier) {
        // same strength/sound/tool requirement as MA's accelerators
        super(id, SoundType.STONE, 5.0F, 8.0F, true);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false).setValue(LIGHT_PHASE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE, LIGHT_PHASE);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        // placed under another dense accelerator: the top of the stack is the head, so stay dormant
        if (DenseAcceleratorStack.isHead(level, pos)) {
            level.scheduleTick(pos, this, GrowthAccelerators.getTickRate());
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        // the block above changed and is no longer part of the stack: this one is the new head. If it already was the
        // head it already has a tick scheduled, and the game ignores the duplicate.
        if (direction == Direction.UP && !(neighborState.getBlock() instanceof DenseGrowthAcceleratorBlock)) {
            ticks.scheduleTick(pos, this, GrowthAccelerators.getTickRate());
        }

        return state;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // another dense accelerator was placed on top since the last cycle: it's the head now, go dormant
        if (!DenseAcceleratorStack.isHead(level, pos)) return;

        // keeps ticking while disabled (findPlant returns null), so the run turns off its lights and picks up again
        // without being replaced if the tier is turned back on
        boostRun(level, pos, random);
        level.scheduleTick(pos, this, GrowthAccelerators.getTickRate());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        if (!this.isEnabled()) {
            builder.accept(Component.translatable("tooltip.mysticalagricultureexpanded.disabled").withStyle(ChatFormatting.RED));
            return;
        }

        var color = this.tier.getTextColor();
        var multiplier = Component.literal(ModConfigs.DENSE_ACCELERATOR_RANDOM_TICKS.get() + "x").withStyle(color);
        var rangeNumber = Component.literal(String.valueOf(this.getRange())).withStyle(color);

        builder.accept(Component.translatable("tooltip.mysticalagricultureexpanded.dense_growth_accelerator", multiplier).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.mysticalagricultureexpanded.dense_growth_accelerator_range", rangeNumber).withStyle(ChatFormatting.GRAY));
        if (ModConfigs.denseAcceleratorsOverrideNormal()) {
            builder.accept(Component.translatable("tooltip.mysticalagricultureexpanded.dense_growth_accelerator_override").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public FeatureFlag getFeatureFlag() {
        return ModFeatureFlags.denseAccelerator(this.tier);
    }

    public boolean isEnabled() {
        return ModConfigs.isDenseAcceleratorEnabled(this.tier);
    }

    /** This tier's range from the config. */
    public int getRange() {
        return ModConfigs.denseAccelerator(this.tier).range().get();
    }

    /** The plant this block at {@code pos} boosts, or null if it has none in range or its tier is disabled. */
    @Nullable
    public BlockPos findPlant(BlockGetter level, BlockPos pos) {
        return this.isEnabled() ? DenseAcceleratorStack.findPlant(level, pos, this.getRange()) : null;
    }

    /**
     * Goes down the unbroken run of dense accelerators from {@code head}. Each one boosts its plant and is lit if it has
     * one in range, even a fully grown one; otherwise it's turned off. Also sets each block's {@link #LIGHT_PHASE}
     * here, the only place a block gets lit, so blocks placed by commands or moved by pistons are always right.
     */
    private static void boostRun(ServerLevel level, BlockPos head, RandomSource random) {
        var randomTicks = ModConfigs.DENSE_ACCELERATOR_RANDOM_TICKS.get();
        var glow = ModConfigs.DENSE_ACCELERATOR_GLOW.get();
        var cursor = head.mutable();
        BlockState member;

        while ((member = level.getBlockState(cursor)).getBlock() instanceof DenseGrowthAcceleratorBlock block) {
            var plant = block.findPlant(level, cursor.immutable());
            if (plant != null) {
                applyRandomTicks(level, plant, randomTicks, random);
            }

            var updated = member.setValue(ACTIVE, glow && plant != null).setValue(LIGHT_PHASE, lightPhaseAt(cursor));
            if (updated != member) {
                level.setBlock(cursor, updated, SILENT_UPDATE);
            }

            cursor.move(Direction.DOWN);
        }
    }

    private static void applyRandomTicks(ServerLevel level, BlockPos plant, int randomTicks, RandomSource random) {
        for (int i = 0; i < randomTicks; i++) {
            var plantState = level.getBlockState(plant);

            // stop early once it's fully grown or has turned into something else (e.g. a sapling became a tree);
            // the remaining ticks would do nothing anyway
            if (!GrowthAccelerators.isGrowing(plantState)) return;

            plantState.randomTick(level, plant, random);
        }
    }

    private static int lightPhaseAt(BlockPos pos) {
        return Mth.positiveModulo(pos.getY(), LIGHT_PHASE.getPossibleValues().size());
    }
}
