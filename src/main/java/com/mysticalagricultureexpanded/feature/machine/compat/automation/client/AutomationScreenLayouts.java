package com.mysticalagricultureexpanded.feature.machine.compat.automation.client;

import com.blakebr0.mysticalautomation.client.screen.AwakeningAltarnatorScreen;
import com.blakebr0.mysticalautomation.client.screen.CrafterScreen;
import com.blakebr0.mysticalautomation.client.screen.EnchanternatorScreen;
import com.blakebr0.mysticalautomation.client.screen.FarmerScreen;
import com.blakebr0.mysticalautomation.client.screen.FertilizerScreen;
import com.blakebr0.mysticalautomation.client.screen.InfuserScreen;
import com.blakebr0.mysticalautomation.client.screen.InfusionAltarnatorScreen;
import com.blakebr0.mysticalautomation.util.EssenceTier;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout.Region;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.mixin.SlotAccessor;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.List;
import java.util.Map;

/**
 * Mystical Automation's machine screens for {@link MachineScreenLayout}. Only loaded when Mystical Automation is
 * installed.
 */
public final class AutomationScreenLayouts {
    /** The Insanium slot in the Infuser's menu, after the upgrade, crystal and five MA essence slots. */
    public static final int INSANIUM_SLOT = 7;
    /** Far outside any window. */
    private static final int OUT_OF_SIGHT = -10_000;

    /** The ring of input slots, the centre slot inside it, the arrow and the output box. */
    private static final MachineScreenLayout ALTARNATOR = new MachineScreenLayout(196, 217, List.of(
            new Region(55, 19, 74, 75), new Region(133, 49, 24, 16), new Region(163, 44, 26, 26)), 0);

    public static final Map<Class<?>, MachineScreenLayout> LAYOUTS = Map.of(
            // Seed and soil slots, the stage bar, the arrow and three rows of output slots
            FarmerScreen.class, new MachineScreenLayout(176, 194, List.of(
                    new Region(59, 29, 18, 62), new Region(79, 30, 2, 16), new Region(85, 52, 24, 16),
                    new Region(115, 33, 54, 54)), 7),
            // Two rows of four slots
            FertilizerScreen.class, new MachineScreenLayout(176, 194, List.of(new Region(74, 38, 72, 36)), 8),
            // The crafting grid, the arrow and the output box; the buffer row below goes with the lower half
            CrafterScreen.class, new MachineScreenLayout(176, 217, List.of(
                    new Region(55, 29, 54, 54), new Region(114, 48, 24, 16), new Region(143, 43, 26, 26)), 7),
            InfuserScreen.class, infuser(),
            // Two rows of three slots with the plus between, the arrow, the output box and the level buttons
            EnchanternatorScreen.class, new MachineScreenLayout(206, 194, List.of(
                    new Region(55, 46, 18, 18), new Region(77, 46, 18, 18), new Region(117, 46, 18, 18),
                    new Region(100, 49, 12, 12), new Region(143, 47, 24, 16), new Region(173, 42, 26, 26),
                    new Region(55, 66, 18, 18), new Region(77, 66, 18, 18), new Region(117, 66, 18, 18),
                    new Region(150, 75, 49, 10)), 20),
            // Their ring starts a few rows under the title already, so they don't get shorter
            InfusionAltarnatorScreen.class, ALTARNATOR,
            AwakeningAltarnatorScreen.class, ALTARNATOR
    );

    /**
     * Whether the rearranged Infuser screen leaves out the Insanium slot, with its progress bar and selection button:
     * with {@code Machines.hideUnusableInsaniumSlot}, when the Infuser can't infuse Supremium essence into Insanium,
     * which needs Mystical Agradditions.
     */
    public static boolean hidesInsaniumSlot() {
        return ModConfigs.infuserHidesUnusableInsaniumSlot() && !infusesInsanium();
    }

    /**
     * Puts the Insanium slot of the Infuser's menu out of sight, where it can't be seen, hovered or clicked, if
     * {@link #hidesInsaniumSlot} says so. In the client's copy of the menu only, as the other slots are moved.
     */
    public static void hideInsaniumSlot(AbstractContainerMenu menu) {
        if (hidesInsaniumSlot()) {
            var slot = (SlotAccessor) menu.slots.get(INSANIUM_SLOT);
            slot.mysticalagricultureexpanded$setX(OUT_OF_SIGHT);
            slot.mysticalagricultureexpanded$setY(OUT_OF_SIGHT);
        }
    }

    private static boolean infusesInsanium() {
        var insanium = EssenceTier.SUPREMIUM.getNextTier();
        return insanium != null && insanium.getItem() != null;
    }

    /**
     * The crystal, the plus, the essence row with its progress bars and selection buttons, the arrow and the output
     * box. Its upgrade slot is a pixel further left than on the other screens.
     */
    private static MachineScreenLayout infuser() {
        int essences = hidesInsaniumSlot() ? 5 : 6;
        int row = essences * 18;
        return new MachineScreenLayout(217, 194, 192, List.of(
                new Region(61, 32, 18, 18), new Region(84, 35, 12, 12), new Region(101, 32, row, 18),
                new Region(103, 52, row - 4, 3), new Region(125, 57, row - 30, 7), new Region(131, 74, 18, 15),
                new Region(157, 69, 26, 26)), 10);
    }

    private AutomationScreenLayouts() { }
}
