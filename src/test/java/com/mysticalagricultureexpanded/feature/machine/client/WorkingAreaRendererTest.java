package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingArea;
import com.mysticalagricultureexpanded.testing.TestLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkingAreaRendererTest {
    private static final GizmoStyle AREA = GizmoStyle.strokeAndFill(0xC0FFFFFF, 2.0F, 0x28FFFFFF);
    private static final GizmoStyle NEXT = GizmoStyle.strokeAndFill(0xFF3FD03F, 2.0F, 0x503FD03F);
    private static final BlockPos MACHINE = new BlockPos(10, 64, 10);

    @AfterEach
    void tearDown() {
        WatchedWorkingAreas.clear();
        TestLevel.leave();
    }

    @Test
    void drawsTheAreaAndTheNextBlockInsideIt() {
        TestLevel.enter(machine(MACHINE));
        show(MACHINE, new WorkingArea(new BlockPos(5, 64, 5), new BlockPos(7, 64, 7), Optional.of(new BlockPos(6, 64, 5))));

        assertEquals(List.of(
                new CuboidGizmo(new AABB(5, 64, 5, 8, 65, 8).inflate(0.01), AREA, false),
                new CuboidGizmo(new AABB(6, 64, 5, 7, 65, 6).inflate(0.005F), NEXT, false)
        ), draw());
    }

    @Test
    void areaWithoutANextBlockIsJustTheArea() {
        TestLevel.enter(machine(MACHINE));
        show(MACHINE, new WorkingArea(MACHINE.below(), MACHINE.below(), Optional.empty()));

        assertEquals(List.of(new CuboidGizmo(new AABB(MACHINE.below()).inflate(0.01), AREA, false)), draw());
    }

    @Test
    void machineTheClientHasNotLoadedIsLeftOut() {
        var far = MACHINE.east(1000);
        TestLevel.enter(machine(MACHINE));
        show(far, new WorkingArea(far, far, Optional.empty()));
        WatchedWorkingAreas.start(MACHINE);

        assertEquals(List.of(), draw(), "an unloaded machine, and one whose area hasn't come yet");
    }

    private static FurnaceBlockEntity machine(BlockPos pos) {
        return new FurnaceBlockEntity(pos, Blocks.FURNACE.defaultBlockState());
    }

    private static void show(BlockPos pos, WorkingArea area) {
        WatchedWorkingAreas.start(pos);
        WatchedWorkingAreas.update(pos, Optional.of(area));
    }

    private static List<?> draw() {
        var event = new ExtractLevelRenderStateEvent(null, null, Minecraft.getInstance().level, null, null, null, 0);
        var collector = new SimpleGizmoCollector();
        try (var _ = Gizmos.withCollector(collector)) {
            new WorkingAreaRenderer().onExtractLevelRenderState(event);
        }
        return collector.getGizmos().stream().map(SimpleGizmoCollector.GizmoInstance::gizmo).toList();
    }
}
