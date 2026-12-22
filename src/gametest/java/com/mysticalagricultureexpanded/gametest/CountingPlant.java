package com.mysticalagricultureexpanded.gametest;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A plant for tests that counts the random ticks it gets. Unlike a real crop it grows a stage on every random tick, with
 * no light or chance involved, and like a real crop it stops ticking once fully grown.
 */
public final class CountingPlant extends Block implements BonemealableBlock {
    public static final Identifier ID = MysticalAgricultureExpanded.resource("counting_plant");
    public static final int MAX_AGE = 63;
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);

    /** Random ticks per plant, by absolute position, grown or not. */
    private static final Map<BlockPos, Integer> TICKS = new ConcurrentHashMap<>();

    private static CountingPlant instance;

    CountingPlant() {
        super(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ID)).randomTicks().noCollision());
        this.registerDefaultState(this.defaultBlockState().setValue(AGE, 0));
        instance = this;
    }

    /** Places a plant at {@code age} and starts counting its random ticks from 0. */
    public static void place(GameTestHelper helper, BlockPos pos, int age) {
        TICKS.remove(helper.absolutePos(pos));
        helper.setBlock(pos, instance.defaultBlockState().setValue(AGE, age));
    }

    /** The random ticks the plant at {@code pos} got since it was placed. */
    public static int ticks(GameTestHelper helper, BlockPos pos) {
        return TICKS.getOrDefault(helper.absolutePos(pos), 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        TICKS.merge(pos.immutable(), 1, Integer::sum);
        if (state.getValue(AGE) < MAX_AGE)
            level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, MAX_AGE), Block.UPDATE_CLIENTS);
    }
}
