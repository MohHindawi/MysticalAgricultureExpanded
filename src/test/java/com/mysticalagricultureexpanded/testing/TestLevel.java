package com.mysticalagricultureexpanded.testing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * A level for the client of {@link TestClient} that only holds block entities, for code that looks up the machine
 * behind a screen. Nothing else of it works. The block entities aren't told they're in it.
 */
public final class TestLevel {
    private static final Map<BlockPos, BlockEntity> TILES = new HashMap<>();

    private TestLevel() { }

    /** Puts the client in a level holding these block entities, at their positions. */
    public static void enter(BlockEntity... tiles) {
        TestClient.install();
        TILES.clear();
        for (var tile : tiles)
            TILES.put(tile.getBlockPos(), tile);
        Minecraft.getInstance().level = TestClient.allocate(Level.class);
    }

    /** Takes the client out of any level. */
    public static void leave() {
        Minecraft.getInstance().level = null;
        TILES.clear();
    }

    private static final class Level extends ClientLevel {
        /** Never called: the level is made without running its constructors. */
        @SuppressWarnings("DataFlowIssue")
        private Level() {
            super(null, null, null, null, 0, 0, null, false, 0, 0);
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            return TILES.get(pos);
        }
    }
}
