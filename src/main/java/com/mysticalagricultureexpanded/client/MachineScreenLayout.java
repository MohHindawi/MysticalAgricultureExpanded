package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.HarvesterScreen;
import com.blakebr0.mysticalagriculture.client.screen.OreInfuserScreen;
import com.blakebr0.mysticalagriculture.client.screen.ReprocessorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SoulExtractorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.mixin.SlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The layout of MA's machine screens with {@code Machines.rearrangeScreens}: the energy bar and the fuel slot in a
 * column on the left, the title lowered to line up with the bar and the upgrade slot, and the machine's own slots
 * centred. The burn flame above MA's fuel slot goes; the empty fuel slot shows a coal outline instead, and the fuel left
 * from the item burning while the mouse is over it (with an item in the slot, the item's tooltip shows). The screens'
 * mixins ({@code MachineScreenMixin} and the ones next to it) ask this class what goes where.
 * <p>
 * MA's textures are reused: the machine half of the screen is painted over in its background colour, then the fuel
 * slot and the work area are copied back from the texture to their new places.
 *
 * @param work the parts of the texture that make up the machine's work area (slots, arrow, output box), moved as one
 */
public record MachineScreenLayout(List<Region> work) {
    /** A rectangle of the screen's texture, in texture pixels, which are also screen pixels. */
    public record Region(int x, int y, int width, int height) { }

    public static final int TITLE_Y = 8;
    /** Where the fuel slot's item goes; MA has it at (30, 56) below the flame. */
    public static final int FUEL_X = 8;
    public static final int FUEL_Y = 78;
    /** Mouse bounds of the fuel slot, as MA writes its flame's: exclusive on all sides, like a slot's. */
    public static final int FUEL_HOVER_LEFT = FUEL_X - 2;
    public static final int FUEL_HOVER_RIGHT = FUEL_X + 17;
    public static final int FUEL_HOVER_TOP = FUEL_Y - 2;
    public static final int FUEL_HOVER_BOTTOM = FUEL_Y + 17;

    private static final int SCREEN_WIDTH = 176;
    private static final int MA_FUEL_X = 30;
    private static final int MA_FUEL_Y = 56;
    private static final int MA_UPGRADE_X = 152;
    private static final int MA_UPGRADE_Y = 9;
    /** The fuel slot's frame in MA's textures. */
    private static final Region FUEL_FRAME = new Region(MA_FUEL_X - 1, MA_FUEL_Y - 1, 18, 18);
    private static final Region UPGRADE_FRAME = new Region(MA_UPGRADE_X - 1, MA_UPGRADE_Y - 1, 18, 18);
    /** The machine half of the screen, inside its border, down to the player inventory's label. */
    private static final Region MACHINE_AREA = new Region(4, 4, 168, 94);
    private static final int BACKGROUND_COLOR = 0xFFC6C6C6;

    /** The energy bar, centred over the fuel slot and running from the top of the upgrade slot to the fuel slot. */
    private static final int ENERGY_BAR_X = FUEL_X + 1;
    private static final int ENERGY_BAR_Y = UPGRADE_FRAME.y();
    private static final int ENERGY_BAR_HEIGHT = FUEL_Y - 3 - ENERGY_BAR_Y;

    /** The coal outline in the empty fuel slot, in the colour of the upgrade slot's arrow. */
    private static final Identifier FUEL_PLACEHOLDER = MysticalAgricultureExpanded.resource("textures/gui/fuel_slot_placeholder.png");

    /** The Essence Furnace's screen and the ones built the same way: input, arrow and output box. */
    private static final MachineScreenLayout SINGLE_INPUT = new MachineScreenLayout(List.of(
            new Region(73, 51, 18, 18), new Region(98, 51, 24, 16), new Region(129, 47, 26, 26)));
    private static final MachineScreenLayout ORE_INFUSER = new MachineScreenLayout(List.of(
            new Region(59, 51, 18, 18), new Region(79, 51, 18, 18), new Region(104, 51, 24, 16), new Region(135, 47, 26, 26)));
    private static final MachineScreenLayout HARVESTER = new MachineScreenLayout(List.of(new Region(79, 41, 90, 54)));

    private static final Map<Class<?>, MachineScreenLayout> BY_SCREEN = Map.of(
            EssenceFurnaceScreen.class, SINGLE_INPUT,
            ReprocessorScreen.class, SINGLE_INPUT,
            SoulExtractorScreen.class, SINGLE_INPUT,
            SouliumSpawnerScreen.class, SINGLE_INPUT,
            OreInfuserScreen.class, ORE_INFUSER,
            HarvesterScreen.class, HARVESTER
    );

    /** The layout for this screen, or {@code null} if it isn't one of MA's machine screens or the option is off. */
    public static @Nullable MachineScreenLayout of(Object screen) {
        return ofClass(screen.getClass());
    }

    /** The layout for screens of this class, or {@code null} as for {@link #of}. */
    public static @Nullable MachineScreenLayout ofClass(Class<?> screenClass) {
        return ModConfigs.machinesRearrangeScreens() ? BY_SCREEN.get(screenClass) : null;
    }

    /** How far this screen's work area moves to the right (negative: left), or 0 if it doesn't. */
    public static int workOffset(Object screen) {
        return workOffsetOf(screen.getClass());
    }

    /** {@link #workOffset} for screens of this class. */
    public static int workOffsetOf(Class<?> screenClass) {
        var layout = ofClass(screenClass);
        return layout != null ? layout.workOffset() : 0;
    }

    /** How far the work area moves to the right (negative: left) to be centred on the screen. */
    public int workOffset() {
        int left = this.work.stream().mapToInt(Region::x).min().orElseThrow();
        int right = this.work.stream().mapToInt(region -> region.x() + region.width()).max().orElseThrow();
        return Math.floorDiv(SCREEN_WIDTH - (right - left), 2) - left;
    }

    /**
     * Moves the screen's slots in this client's copy of the menu (the server doesn't use slot positions): the fuel
     * slot to the left column and the work slots with the work area. The upgrade slot and the player's stay.
     *
     * @return the fuel slot
     */
    public @Nullable Slot arrange(AbstractContainerMenu menu) {
        Slot fuel = null;
        int offset = this.workOffset();

        for (var slot : menu.slots) {
            if (slot.container instanceof Inventory || slot.x == MA_UPGRADE_X && slot.y == MA_UPGRADE_Y)
                continue;

            var accessor = (SlotAccessor) slot;

            if (slot.x == MA_FUEL_X && slot.y == MA_FUEL_Y) {
                fuel = slot;
                accessor.mysticalagricultureexpanded$setX(FUEL_X);
                accessor.mysticalagricultureexpanded$setY(FUEL_Y);
            } else {
                accessor.mysticalagricultureexpanded$setX(slot.x + offset);
            }
        }

        return fuel;
    }

    /** The energy bar in the left column, in place of MA's. */
    public static CompactEnergyBarWidget energyBar(int leftPos, int topPos, IntSupplier energy, IntSupplier capacity) {
        return new CompactEnergyBarWidget(leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, ENERGY_BAR_HEIGHT, energy, capacity);
    }

    /**
     * Redraws the machine half of the screen over MA's texture, already drawn: the background, the upgrade slot, the
     * fuel slot (with its placeholder when empty) and the work area. What MA draws over it afterwards is moved by the
     * mixins.
     */
    public void extractBackground(GuiGraphicsExtractor gfx, Identifier texture, int leftPos, int topPos, boolean fuelEmpty) {
        var area = MACHINE_AREA;
        gfx.fill(leftPos + area.x(), topPos + area.y(), leftPos + area.x() + area.width(), topPos + area.y() + area.height(), BACKGROUND_COLOR);

        copy(gfx, texture, leftPos, topPos, UPGRADE_FRAME, UPGRADE_FRAME.x(), UPGRADE_FRAME.y());
        copy(gfx, texture, leftPos, topPos, FUEL_FRAME, FUEL_X - 1, FUEL_Y - 1);

        int offset = this.workOffset();
        for (var region : this.work)
            copy(gfx, texture, leftPos, topPos, region, region.x() + offset, region.y());

        if (fuelEmpty)
            extractFuelPlaceholder(gfx, leftPos + FUEL_X, topPos + FUEL_Y);
    }

    /**
     * The coal outline, half a pixel up and left of where an item would go so it sits in the middle of the slot. Half
     * pixels only land on real pixels at an even GUI scale; at an odd one it goes where the item would.
     */
    private static void extractFuelPlaceholder(GuiGraphicsExtractor gfx, int x, int y) {
        var nudge = Minecraft.getInstance().getWindow().getGuiScale() % 2 == 0 ? 0.5F : 0F;

        gfx.pose().pushMatrix();
        gfx.pose().translate(x - nudge, y - nudge);
        gfx.blit(RenderPipelines.GUI_TEXTURED, FUEL_PLACEHOLDER, 0, 0, 0, 0, 16, 16, 16, 16);
        gfx.pose().popMatrix();
    }

    private static void copy(GuiGraphicsExtractor gfx, Identifier texture, int leftPos, int topPos, Region from, int toX, int toY) {
        gfx.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + toX, topPos + toY, from.x(), from.y(), from.width(), from.height(), 256, 256);
    }
}
