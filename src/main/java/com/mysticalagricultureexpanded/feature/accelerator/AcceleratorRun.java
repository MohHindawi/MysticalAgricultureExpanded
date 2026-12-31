package com.mysticalagricultureexpanded.feature.accelerator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * One accelerator cycle of an unbroken vertical run of accelerators of one {@link Kind}, run by its top block (the head).
 * <p>
 * Each block in the run still boosts the plant it would find on its own (the first plant from 2 to {@code range + 2}
 * blocks above it, see {@link GrowthAccelerators#findTarget}), but the column is only searched once for the whole run:
 * every block below the head sees the same first plant above the head, so only the head's own search can differ (when
 * a plant sits directly on top of it). The plant then gets the random ticks of every block that reaches it in one go,
 * and stops getting them as soon as it's fully grown. Blocks that reach a plant light up.
 * <p>
 * Growth is the same as if every block ran on its own, mixed tiers included.
 */
public final class AcceleratorRun {
    private AcceleratorRun() { }

    /** The rules that differ between Dense Growth Accelerators and MA's. */
    public interface Kind {
        /** Whether {@code state} is an accelerator of this kind, and so part of the same run. */
        boolean isMember(BlockState state);

        /** The range of this member, or 0 if it does nothing (e.g. its tier is disabled). */
        int range(BlockState member);

        /** The height of slot 0 under {@code plant}: the highest place a member can reach it from. */
        int firstSlotY(BlockGetter level, BlockPos plant);

        /** How many slots, from slot 0 down, a member with {@code range} reaches. */
        int slots(int range);

        /** Random ticks each member that reaches the plant gives it per cycle. */
        int randomTicksPerMember();

        /** Whether accelerators of this kind may boost {@code plant} at all. */
        boolean mayBoost(BlockGetter level, BlockPos plant);

        /** Whether members light up while they boost a plant. */
        boolean glows();

        /** Whether to stop giving random ticks to a plant once it's fully grown. */
        boolean skipsGrownPlants();
    }

    private record Member(BlockPos pos, BlockState state, int range) { }

    /** A plant some members reach, and the random ticks they give it this cycle. */
    private static final class Target {
        private final BlockPos plant;
        private final int firstSlotY;
        private final boolean mayBoost;
        private int randomTicks;

        private Target(BlockGetter level, BlockPos plant, Kind kind) {
            this.plant = plant;
            this.firstSlotY = kind.firstSlotY(level, plant);
            this.mayBoost = kind.mayBoost(level, plant);
        }

        private boolean isReachedBy(Member member, Kind kind) {
            return member.range() > 0 && this.firstSlotY - member.pos().getY() < kind.slots(member.range());
        }
    }

    /**
     * Runs one accelerator cycle for the run whose top block is at {@code head}. With {@code wholeRun} false only the head
     * itself is run, exactly like an accelerator on its own.
     */
    public static void tick(ServerLevel level, BlockPos head, BlockState headState, Kind kind, boolean wholeRun, RandomSource random) {
        var members = wholeRun ? collectMembers(level, head, headState, kind) : List.of(new Member(head, headState, kind.range(headState)));
        var runTarget = target(level, findPlantAboveRun(level, members), kind);
        var headTarget = runTarget;

        // The head doesn't look at the block directly on top of it: if the run's plant is there, the head's own plant
        // is the next one up. Only possible with members below the head, who do look there.
        if (runTarget != null && runTarget.plant.getY() == head.getY() + 1) {
            var headRange = members.getFirst().range();
            headTarget = headRange > 0 ? target(level, GrowthAccelerators.findTarget(level, head, headRange), kind) : null;
        }

        for (int i = 0; i < members.size(); i++) {
            var member = members.get(i);
            var target = i == 0 ? headTarget : runTarget;
            var boosts = target != null && target.mayBoost && target.isReachedBy(member, kind);

            if (boosts) {
                target.randomTicks += kind.randomTicksPerMember();
            }
            AcceleratorLight.set(level, member.pos(), member.state(), boosts && kind.glows());
        }

        boost(level, runTarget, kind, random);
        if (headTarget != runTarget) {
            boost(level, headTarget, kind, random);
        }
    }

    private static List<Member> collectMembers(BlockGetter level, BlockPos head, BlockState headState, Kind kind) {
        var members = new ArrayList<Member>();
        members.add(new Member(head, headState, kind.range(headState)));

        var cursor = head.below().mutable();
        BlockState state;
        while (kind.isMember(state = level.getBlockState(cursor))) {
            members.add(new Member(cursor.immutable(), state, kind.range(state)));
            cursor.move(Direction.DOWN);
        }

        return members;
    }

    /**
     * The first plant above the head, as the members below it see it, up to the highest place any member can reach.
     * The head alone starts 2 blocks up, like an accelerator on its own; with members below it, 1 block up, since
     * every member below sees the block on top of the head.
     */
    @Nullable
    private static BlockPos findPlantAboveRun(BlockGetter level, List<Member> members) {
        var head = members.getFirst().pos();
        var reach = 0;
        for (var member : members) {
            if (member.range() > 0) {
                reach = Math.max(reach, member.pos().getY() + member.range() + 2 - head.getY());
            }
        }

        return reach > 0 ? GrowthAccelerators.findPlant(level, head, members.size() > 1 ? 1 : 2, reach) : null;
    }

    @Nullable
    private static Target target(BlockGetter level, @Nullable BlockPos plant, Kind kind) {
        return plant == null ? null : new Target(level, plant, kind);
    }

    private static void boost(ServerLevel level, @Nullable Target target, Kind kind, RandomSource random) {
        if (target == null) return;

        for (int i = 0; i < target.randomTicks; i++) {
            var state = level.getBlockState(target.plant);

            // stop once it has turned into something else (e.g. a sapling became a tree), or is fully grown if asked:
            // the remaining ticks would do nothing
            if (kind.skipsGrownPlants() ? !GrowthAccelerators.isGrowing(state) : !GrowthAccelerators.isPlant(state)) return;

            state.randomTick(level, target.plant, random);
        }
    }
}
