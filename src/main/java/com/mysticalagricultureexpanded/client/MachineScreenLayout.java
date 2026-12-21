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
 * centred and moved up under the title. The screen gets shorter by as many rows as the slots move up, and the player's
 * inventory moves up with them. The burn flame above MA's fuel slot goes; the empty fuel slot shows a coal outline
 * instead, and the fuel left from the item burning while the mouse is over it (with an item in the slot, the item's
 * tooltip shows). The screens' mixins ({@code MachineScreenMixin} and the ones next to it) ask this class what goes
 * where.
 * <p>
 * MA's textures are reused: the machine half of the screen is painted over in its background colour, the player
 * inventory half is drawn again higher up, then the fuel slot and the work area are copied back from the texture to
 * their new places.
 *
 * @param work the parts of the texture that make up the machine's work area (slots, arrow, output box), moved as one
 * @param rise how many rows the work area and everything below it move up, and so how much shorter the screen gets
 */
public record MachineScreenLayout(List<Region> work, int rise) {
    /** A rectangle of the screen's texture, in texture pixels, which are also screen pixels. */
    public record Region(int x, int y, int width, int height) { }

    public static final int TITLE_Y = 8;
    /** Where the fuel slot's item goes, left to right; MA has it at (30, 56) below the flame. */
    private static final int FUEL_X = 8;
    /** Mouse bounds of the fuel slot, left to right, as MA writes its flame's: exclusive on all sides, like a slot's. */
    public static final int FUEL_HOVER_LEFT = FUEL_X - 2;
    public static final int FUEL_HOVER_RIGHT = FUEL_X + 17;

    private static final int SCREEN_WIDTH = 176;
    private static final int SCREEN_HEIGHT = 194;
    private static final int MA_FUEL_X = 30;
    private static final int MA_FUEL_Y = 56;
    private static final int MA_UPGRADE_X = 152;
    private static final int MA_UPGRADE_Y = 9;
    /** The fuel slot's frame in MA's textures. */
    private static final Region FUEL_FRAME = new Region(MA_FUEL_X - 1, MA_FUEL_Y - 1, 18, 18);
    private static final Region UPGRADE_FRAME = new Region(MA_UPGRADE_X - 1, MA_UPGRADE_Y - 1, 18, 18);
    /** The machine half of the screen, inside its border, down to the player inventory's label. */
    private static final Region MACHINE_AREA = new Region(4, 4, 168, 94);
    /** The player inventory half, from its label to the bottom edge. */
    private static final Region INVENTORY_AREA = new Region(0, MACHINE_AREA.y() + MACHINE_AREA.height(), SCREEN_WIDTH,
            SCREEN_HEIGHT - MACHINE_AREA.y() - MACHINE_AREA.height());
    private static final int BACKGROUND_COLOR = 0xFFC6C6C6;
    /** Rows between the fuel slot's frame and the player inventory's label, as in MA. */
    private static final int FUEL_FRAME_GAP = 3;

    /** The energy bar, centred over the fuel slot and running from the top of the upgrade slot to the fuel slot. */
    private static final int ENERGY_BAR_X = FUEL_X + 1;
    private static final int ENERGY_BAR_Y = UPGRADE_FRAME.y();

    /** The coal outline in the empty fuel slot, in the colour of the upgrade slot's arrow. */
    private static final Identifier FUEL_PLACEHOLDER = MysticalAgricultureExpanded.resource("textures/gui/fuel_slot_placeholder.png");

    /** The Essence Furnace's screen and the ones built the same way: input, arrow and output box. */
    private static final MachineScreenLayout SINGLE_INPUT = new MachineScreenLayout(List.of(
            new Region(73, 51, 18, 18), new Region(98, 51, 24, 16), new Region(129, 47, 26, 26)), 16);
    private static final MachineScreenLayout ORE_INFUSER = new MachineScreenLayout(List.of(
            new Region(59, 51, 18, 18), new Region(79, 51, 18, 18), new Region(104, 51, 24, 16), new Region(135, 47, 26, 26)), 16);
    /** Three rows of five slots, which start a few rows under the title instead of halfway down. */
    private static final MachineScreenLayout HARVESTER = new MachineScreenLayout(List.of(new Region(79, 41, 90, 54)), 19);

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

    /** Where something MA draws at this x in the work area of a screen of this class goes; unchanged without a layout. */
    public static int workX(Class<?> screenClass, int x) {
        var layout = ofClass(screenClass);
        return layout != null ? x + layout.workOffset() : x;
    }

    /** As {@link #workX}, for y. */
    public static int workY(Class<?> screenClass, int y) {
        var layout = ofClass(screenClass);
        return layout != null ? y - layout.rise : y;
    }

    /** How far the work area moves to the right (negative: left) to be centred on the screen. */
    public int workOffset() {
        int left = this.work.stream().mapToInt(Region::x).min().orElseThrow();
        int right = this.work.stream().mapToInt(region -> region.x() + region.width()).max().orElseThrow();
        return Math.floorDiv(SCREEN_WIDTH - (right - left), 2) - left;
    }

    /** The screen's height, in place of MA's 194. */
    public int height() {
        return SCREEN_HEIGHT - this.rise;
    }

    /** Where the fuel slot's item goes, top to bottom: its frame ends as far above the inventory's label as in MA. */
    private int fuelY() {
        return MACHINE_AREA.y() + MACHINE_AREA.height() - this.rise - FUEL_FRAME_GAP - FUEL_FRAME.height() + 1;
    }

    /** Mouse bounds of the fuel slot, top to bottom, as {@link #FUEL_HOVER_LEFT}. */
    public int fuelHoverTop() {
        return this.fuelY() - 2;
    }

    public int fuelHoverBottom() {
        return this.fuelY() + 17;
    }

    /**
     * Moves the screen's slots in this client's copy of the menu (the server doesn't use slot positions): the fuel
     * slot to the left column, the work slots with the work area and the player's up with the screen's bottom half.
     * The upgrade slot stays.
     *
     * @return the fuel slot
     */
    public @Nullable Slot arrange(AbstractContainerMenu menu) {
        Slot fuel = null;
        int offset = this.workOffset();

        for (var slot : menu.slots) {
            var accessor = (SlotAccessor) slot;

            if (slot.container instanceof Inventory) {
                accessor.mysticalagricultureexpanded$setY(slot.y - this.rise);
            } else if (slot.x == MA_FUEL_X && slot.y == MA_FUEL_Y) {
                fuel = slot;
                accessor.mysticalagricultureexpanded$setX(FUEL_X);
                accessor.mysticalagricultureexpanded$setY(this.fuelY());
            } else if (slot.x != MA_UPGRADE_X || slot.y != MA_UPGRADE_Y) {
                accessor.mysticalagricultureexpanded$setX(slot.x + offset);
                accessor.mysticalagricultureexpanded$setY(slot.y - this.rise);
            }
        }

        return fuel;
    }

    /** The energy bar in the left column, in place of MA's. */
    public CompactEnergyBarWidget energyBar(int leftPos, int topPos, IntSupplier energy, IntSupplier capacity) {
        int height = this.fuelY() - 3 - ENERGY_BAR_Y;
        return new CompactEnergyBarWidget(leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, height, energy, capacity);
    }

    /**
     * Redraws the screen over MA's texture, already drawn down to the new height: the machine half's background, the
     * player inventory half higher up, the upgrade slot, the fuel slot (with its placeholder when empty) and the work
     * area. What MA draws over it afterwards is moved by the mixins.
     */
    public void extractBackground(GuiGraphicsExtractor gfx, Identifier texture, int leftPos, int topPos, boolean fuelEmpty) {
        var area = MACHINE_AREA;
        int areaBottom = area.y() + area.height() - this.rise;
        gfx.fill(leftPos + area.x(), topPos + area.y(), leftPos + area.x() + area.width(), topPos + areaBottom, BACKGROUND_COLOR);

        copy(gfx, texture, leftPos, topPos, INVENTORY_AREA, INVENTORY_AREA.x(), INVENTORY_AREA.y() - this.rise);
        copy(gfx, texture, leftPos, topPos, UPGRADE_FRAME, UPGRADE_FRAME.x(), UPGRADE_FRAME.y());
        copy(gfx, texture, leftPos, topPos, FUEL_FRAME, FUEL_X - 1, this.fuelY() - 1);

        int offset = this.workOffset();
        for (var region : this.work)
            copy(gfx, texture, leftPos, topPos, region, region.x() + offset, region.y() - this.rise);

        if (fuelEmpty)
            extractFuelPlaceholder(gfx, leftPos + FUEL_X, topPos + this.fuelY());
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
