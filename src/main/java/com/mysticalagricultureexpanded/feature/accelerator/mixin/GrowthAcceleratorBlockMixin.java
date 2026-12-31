package com.mysticalagricultureexpanded.feature.accelerator.mixin;

import com.blakebr0.cucumber.block.BaseBlock;
import com.blakebr0.mysticalagriculture.block.GrowthAcceleratorBlock;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.accelerator.AcceleratorLight;
import com.mysticalagricultureexpanded.feature.accelerator.AcceleratorRun;
import com.mysticalagricultureexpanded.feature.accelerator.GrowthAccelerators;
import com.mysticalagricultureexpanded.feature.accelerator.NormalAcceleratorKind;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Changes to MA's own Growth Accelerators, all configurable in the {@code GrowthAccelerators} config section. Growth
 * is the same as in MA:
 * <ul>
 *     <li>an unbroken run of them is ticked as one unit by its top block (the head) with {@link AcceleratorRun}, which
 *     searches the column once per cycle instead of once per block. The blocks below the head only check in every
 *     {@code sleepCheckSeconds}, so they pick up again on their own if grouping is turned off or this mod is removed;</li>
 *     <li>fully grown plants stop getting random ticks;</li>
 *     <li>they light up while they have a plant in range ({@link AcceleratorLight});</li>
 *     <li>they skip plants a Dense Growth Accelerator is boosting (from the {@code DenseGrowthAccelerators} section).</li>
 * </ul>
 * With all of that off, MA's own tick runs unchanged. The light properties are always added, whatever the config, so
 * the block state IDs are the same on every side. If MA changes these methods, the injections fail loudly at startup
 * (defaultRequire = 1) instead of silently misbehaving.
 */
@Mixin(GrowthAcceleratorBlock.class)
public abstract class GrowthAcceleratorBlockMixin extends BaseBlock {
    private GrowthAcceleratorBlockMixin(Identifier id) {
        super(id, SoundType.STONE, 0, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AcceleratorLight.ACTIVE, AcceleratorLight.LIGHT_PHASE);
    }

    /** The game defaults to the first value of each property, which for booleans is true: start unlit instead. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mysticalagricultureexpanded$init(Identifier id, int range, ChatFormatting textColor, CallbackInfo ci) {
        this.registerDefaultState(AcceleratorLight.unlit(this.defaultBlockState()));
    }

    /** Placed below another accelerator: the top of the run is the head, so only check in now and then. */
    @Inject(method = "onPlace", at = @At("HEAD"), cancellable = true)
    private void mysticalagricultureexpanded$onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving, CallbackInfo ci) {
        if (ModConfigs.groupsAcceleratorRuns() && !NormalAcceleratorKind.INSTANCE.isHead(level, pos)) {
            level.scheduleTick(pos, this, ModConfigs.acceleratorSleepCheckTicks());
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void mysticalagricultureexpanded$tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        var grouped = ModConfigs.groupsAcceleratorRuns();

        if (!ModConfigs.growthAcceleratorChangesEnabled() && !ModConfigs.denseAcceleratorsOverrideNormal()) {
            // MA's own tick runs; turn off a light left on from before the changes were turned off
            if (state.getValue(AcceleratorLight.ACTIVE)) {
                AcceleratorLight.set(level, pos, state, false);
            }
            return;
        }

        ci.cancel();

        // another accelerator was placed on top since the last cycle: it's the head now
        if (grouped && !NormalAcceleratorKind.INSTANCE.isHead(level, pos)) {
            level.scheduleTick(pos, this, ModConfigs.acceleratorSleepCheckTicks());
            return;
        }

        AcceleratorRun.tick(level, pos, state, NormalAcceleratorKind.INSTANCE, grouped, random);
        level.scheduleTick(pos, this, GrowthAccelerators.getTickRate());
    }

    /**
     * Removed from the top of what's left of a run (or from its middle): the accelerator below is a new head. Its
     * check-in tick is replaced with an accelerator cycle tick, since the game ignores a second tick scheduled for the same
     * block.
     */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);

        var kind = NormalAcceleratorKind.INSTANCE;
        var below = pos.below();
        var belowState = level.getBlockState(below);

        if (ModConfigs.groupsAcceleratorRuns() && !kind.isMember(level.getBlockState(pos)) && kind.isMember(belowState)) {
            level.getBlockTicks().clearArea(new BoundingBox(below));
            level.scheduleTick(below, belowState.getBlock(), GrowthAccelerators.getTickRate());
        }
    }
}
