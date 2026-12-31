package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

/**
 * Draws the working areas the player turned on ({@link WorkingAreaTab}) in the world each frame: the area as a white
 * see-through box and the next block, for machines that have one, as a green one inside it. Drawn as vanilla's gizmos,
 * like the structure block's outline, so they can't be clicked or collided with. A machine whose chunk isn't loaded on
 * the client is left out. Game bus.
 */
public final class WorkingAreaRenderer {
    private static final GizmoStyle AREA = GizmoStyle.strokeAndFill(0xC0FFFFFF, 2.0F, 0x28FFFFFF);
    private static final GizmoStyle NEXT = GizmoStyle.strokeAndFill(0xFF3FD03F, 2.0F, 0x503FD03F);
    /** Both boxes stand a little off the blocks so their faces don't flicker against them or each other. */
    private static final double AREA_PADDING = 0.01;
    private static final float NEXT_PADDING = 0.005F;

    /** Runs while the frame's gizmos are being collected. */
    @SubscribeEvent
    public void onExtractLevelRenderState(ExtractLevelRenderStateEvent event) {
        var level = event.getLevel();

        WatchedWorkingAreas.forEach((pos, area) -> {
            if (level.getBlockEntity(pos) == null)
                return;

            Gizmos.cuboid(AABB.encapsulatingFullBlocks(area.from(), area.to()).inflate(AREA_PADDING), AREA);
            area.next().ifPresent(next -> Gizmos.cuboid(next, NEXT_PADDING, NEXT));
        });
    }
}
