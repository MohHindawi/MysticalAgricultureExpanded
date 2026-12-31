package com.mysticalagricultureexpanded.feature.accelerator;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The block state that makes an accelerator light up while it boosts a plant. Shared by Dense Growth Accelerators and
 * MA's own (added to them by {@code GrowthAcceleratorBlockMixin}), so both kinds render and update the same way.
 * <p>
 * The light never goes through the lighting engine: the glow is a separate full-bright model layer, and these blocks
 * give off no light either way, so switching it on or off costs one silent block update.
 */
public final class AcceleratorLight {
    /** Whether this block had a plant in range last cycle, fully grown or not. */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    /**
     * Which part of the light animation this block shows, from its height ({@code y mod 3}), so the light flows from
     * one block into the next instead of every block in a stack flashing at once.
     */
    public static final IntegerProperty LIGHT_PHASE = IntegerProperty.create("light_phase", 0, 2);

    /** Changes only these properties: no block updates, no shape updates, no {@code onPlace}. */
    private static final int SILENT_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE;

    private AcceleratorLight() { }

    /** {@code state}, turned off. */
    public static BlockState unlit(BlockState state) {
        return state.setValue(ACTIVE, false).setValue(LIGHT_PHASE, 0);
    }

    /**
     * Lights the accelerator at {@code pos} or turns it off. Also sets its {@link #LIGHT_PHASE} for its height, so
     * blocks placed by commands or moved by pistons are always right. Only writes if something changed.
     */
    public static void set(Level level, BlockPos pos, BlockState state, boolean lit) {
        var updated = state.setValue(ACTIVE, lit).setValue(LIGHT_PHASE, Mth.positiveModulo(pos.getY(), LIGHT_PHASE.getPossibleValues().size()));
        if (updated != state) {
            level.setBlock(pos, updated, SILENT_UPDATE);
        }
    }
}
