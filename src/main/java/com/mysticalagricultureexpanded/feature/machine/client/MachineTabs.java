package com.mysticalagricultureexpanded.feature.machine.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The tabs on top of machine screens: the {@link RedstoneModeTab}, the {@link WorkingAreaTab} and the
 * {@link SidesTab}, right-aligned in that order like the creative inventory's last tabs, each only on the machines it
 * applies to. The screen moves down to make room for them when the window has the room.
 */
public final class MachineTabs {
    private interface Factory {
        MachineTab create(int x, int y, BlockEntity tile);
    }

    private record Kind(Predicate<BlockEntity> appliesTo, Factory factory) { }

    private static final List<Kind> KINDS = List.of(
            new Kind(RedstoneModeTab::appliesTo, RedstoneModeTab::new),
            new Kind(WorkingAreaTab::appliesTo, WorkingAreaTab::new),
            new Kind(SidesTab::appliesTo, SidesTab::new)
    );
    /** From one tab to the next, leaving a pixel between them as in the creative inventory. */
    private static final int SPACING = MachineTab.WIDTH + 1;

    private MachineTabs() { }

    /** Whether this screen gets any tab. */
    public static boolean appliesTo(AbstractContainerScreen<?> screen) {
        var tile = MachineScreens.machineOf(screen);
        return tile != null && KINDS.stream().anyMatch(kind -> kind.appliesTo().test(tile));
    }

    /**
     * Where the top of a screen with tabs goes: the tabs and the screen centred together, as far as the window lets the
     * screen move down without going past its bottom.
     *
     * @param windowHeight the window's height, in GUI pixels
     * @param imageHeight  the screen's height
     * @param topPos       where vanilla puts it, centred on its own
     */
    public static int topPosWithRoom(int windowHeight, int imageHeight, int topPos) {
        int room = windowHeight - imageHeight;
        return room > 0 ? Math.max(topPos, Math.min((room + MachineTab.HEIGHT) / 2, room)) : topPos;
    }

    /** The tabs for this screen, none if it isn't a machine's. */
    public static List<MachineTab> forScreen(AbstractContainerScreen<?> screen) {
        var tile = MachineScreens.machineOf(screen);
        return tile == null ? List.of() : create(screen.getLeftPos(), screen.getTopPos(), screen.getImageWidth(), tile);
    }

    /** The tabs of this machine for a screen at {@code left}, {@code top} and this wide. */
    static List<MachineTab> create(int left, int top, int width, BlockEntity tile) {
        // The buttons end at the screen, so clicks on the screen still go to it
        var right = left + width - MachineTab.WIDTH;
        var y = top - MachineTab.HEIGHT;
        var tabs = new ArrayList<MachineTab>();

        for (var kind : KINDS) {
            if (kind.appliesTo().test(tile))
                tabs.add(kind.factory().create(right - tabs.size() * SPACING, y, tile));
        }

        return tabs;
    }
}
