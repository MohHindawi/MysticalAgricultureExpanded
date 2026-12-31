package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.cucumber.container.BaseContainerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/** Finds the block entity behind a machine's screen. */
public final class MachineScreens {
    private MachineScreens() { }

    /** The block entity whose screen this is, or {@code null} if it isn't a block entity's Cucumber screen. */
    public static @Nullable BlockEntity machineOf(AbstractContainerScreen<?> screen) {
        if (!(screen.getMenu() instanceof BaseContainerMenu menu))
            return null;

        var level = Minecraft.getInstance().level;
        return level == null ? null : level.getBlockEntity(menu.getBlockPos());
    }

    /** The block entity whose screen is open, or {@code null} if none is. */
    public static @Nullable BlockEntity openMachine() {
        return Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen ? machineOf(screen) : null;
    }
}
