package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.HarvesterScreen;
import com.blakebr0.mysticalagriculture.client.screen.OreInfuserScreen;
import com.blakebr0.mysticalagriculture.client.screen.ReprocessorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SoulExtractorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.client.AutomationScreenLayouts;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.mixin.SlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The layout of the machine screens of MA and Mystical Automation with {@code Machines.rearrangeScreens}: the energy
 * bar and the fuel slot in a column on the left, the title lowered to line up with the bar and the upgrade slot, and
 * the machine's own slots centred and moved up under the title. The screen gets shorter by as many rows as the slots
 * move up, and everything below them (the player's inventory, and the buffer row of Automation's crafting machines)
 * moves up with them. The burn flame above the fuel slot goes; the empty fuel slot shows a coal outline instead, and
 * the fuel left from the item burning while the mouse is over it (with an item in the slot, the item's tooltip shows).
 * The screens' mixins ({@code BaseContainerScreenMixin} and the ones next to it) ask this class what goes where.
 * <p>
 * All these screens are built the same way: a machine half with the energy bar, the flame and the fuel slot on the
 * left and the upgrade slot in the top right corner, and below it, from {@link #LOWER_TOP} down, the rest. Their
 * textures are reused: the machine half is painted over in its background colour, the lower half is drawn again
 * higher up, then the fuel slot and the work area are copied back from the texture to their new places.
 *
 * @param width    the screen's width, as its mod has it
 * @param height   the screen's height, as its mod has it
 * @param upgradeX where the screen's upgrade slot is, left to right; it stays there
 * @param work     the parts of the texture that make up the machine's work area (slots, arrow, output box), moved as one
 * @param rise     how many rows the work area and everything below it move up, and so how much shorter the screen gets:
 *                 enough to centre the work area on the left column, as long as it stays a few rows under the title
 */
public record MachineScreenLayout(int width, int height, int upgradeX, List<Region> work, int rise) {
    /** A rectangle of the screen's texture, in texture pixels, which are also screen pixels. */
    public record Region(int x, int y, int width, int height) { }

    /** Where the mods draw their screens' titles, top to bottom. */
    private static final int MOD_TITLE_Y = 6;
    public static final int TITLE_Y = 8;
    /** Where the fuel slot's item goes, left to right; the mods have it at (30, 56) below the flame. */
    private static final int FUEL_X = 8;
    /** Mouse bounds of the fuel slot, left to right, as MA writes its flame's: exclusive on all sides, like a slot's. */
    public static final int FUEL_HOVER_LEFT = FUEL_X - 2;
    public static final int FUEL_HOVER_RIGHT = FUEL_X + 17;

    private static final int MA_FUEL_X = 30;
    private static final int MA_FUEL_Y = 56;
    /** The upgrade slot is usually this far from the screen's right edge. */
    private static final int MA_UPGRADE_RIGHT = 24;
    private static final int MA_UPGRADE_Y = 9;
    private static final int SLOT_FRAME = 18;
    /** The fuel slot's frame in the textures. */
    private static final Region FUEL_FRAME = new Region(MA_FUEL_X - 1, MA_FUEL_Y - 1, SLOT_FRAME, SLOT_FRAME);
    /** Where the screens' border ends and their machine half starts. */
    public static final int BORDER = 4;
    /** Where the machine half ends: the player inventory's label, or the buffer row above it on taller screens. */
    public static final int LOWER_TOP = 98;
    public static final int BACKGROUND_COLOR = 0xFFC6C6C6;
    /** Rows between the fuel slot's frame and {@link #LOWER_TOP}, as in the mods. */
    private static final int FUEL_FRAME_GAP = 3;

    /** The energy bar, centred over the fuel slot and running from the top of the upgrade slot to the fuel slot. */
    private static final int ENERGY_BAR_X = FUEL_X + 1;
    private static final int ENERGY_BAR_Y = MA_UPGRADE_Y - 1;

    /** The coal outline in the empty fuel slot, in the colour of the upgrade slot's arrow. */
    private static final Identifier FUEL_PLACEHOLDER = MysticalAgricultureExpanded.resource("textures/gui/fuel_slot_placeholder.png");

    /** The Essence Furnace's screen and the ones built the same way: input, arrow and output box. */
    private static final MachineScreenLayout SINGLE_INPUT = new MachineScreenLayout(176, 194, List.of(
            new Region(73, 51, 18, 18), new Region(98, 51, 24, 16), new Region(129, 47, 26, 26)), 16);
    private static final MachineScreenLayout ORE_INFUSER = new MachineScreenLayout(176, 194, List.of(
            new Region(59, 51, 18, 18), new Region(79, 51, 18, 18), new Region(104, 51, 24, 16), new Region(135, 47, 26, 26)), 16);
    /** Three rows of five slots, which start a few rows under the title instead of halfway down. */
    private static final MachineScreenLayout HARVESTER = new MachineScreenLayout(176, 194, List.of(new Region(79, 41, 90, 54)), 19);

    private static final Map<Class<?>, MachineScreenLayout> MYSTICAL_AGRICULTURE = Map.of(
            EssenceFurnaceScreen.class, SINGLE_INPUT,
            ReprocessorScreen.class, SINGLE_INPUT,
            SoulExtractorScreen.class, SINGLE_INPUT,
            SouliumSpawnerScreen.class, SINGLE_INPUT,
            OreInfuserScreen.class, ORE_INFUSER,
            HarvesterScreen.class, HARVESTER
    );

    /** A layout with the upgrade slot where the screens usually have it, {@link #MA_UPGRADE_RIGHT} from the right edge. */
    public MachineScreenLayout(int width, int height, List<Region> work, int rise) {
        this(width, height, width - MA_UPGRADE_RIGHT, work, rise);
    }

    /** The layout for this screen, or {@code null} if it isn't one of the machine screens or the option is off. */
    public static @Nullable MachineScreenLayout of(Object screen) {
        return ofClass(screen.getClass());
    }

    /** The layout for screens of this class, or {@code null} as for {@link #of}. */
    public static @Nullable MachineScreenLayout ofClass(Class<?> screenClass) {
        return ModConfigs.machinesRearrangeScreens() ? ByScreen.ALL.get(screenClass) : null;
    }

    /** Where this machine screen draws its title, top to bottom: lowered with a layout, where its mod has it without. */
    public static int titleY(Object screen) {
        return of(screen) != null ? TITLE_Y : MOD_TITLE_Y;
    }

    /**
     * Where the machine half of a machine screen this tall ends, rearranged or not: everything above the player
     * inventory's label, which the mods put 94 rows above the bottom as vanilla does.
     */
    public static int machineHalfBottom(int imageHeight) {
        return imageHeight - 96;
    }

    /** Where something drawn at this x in the work area of a screen of this class goes; unchanged without a layout. */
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
        return Math.floorDiv(this.width - (right - left), 2) - left;
    }

    /** The screen's height once rearranged. */
    public int shortHeight() {
        return this.height - this.rise;
    }

    /** How far right something at this point of the screen moves: with the work area in the machine half, not below. */
    public int moveX(int x, int y) {
        return y < LOWER_TOP ? x + this.workOffset() : x;
    }

    /** How far down (negative: up) something at this point of the screen moves. */
    public int moveY(int y) {
        return y - this.rise;
    }

    /** Where the fuel slot's item goes, top to bottom: its frame ends as far above the lower half as in the mods. */
    private int fuelY() {
        return LOWER_TOP - this.rise - FUEL_FRAME_GAP - SLOT_FRAME + 1;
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
     * slot to the left column, the machine's other slots with the work area and the ones below it up with the lower
     * half. The upgrade slot stays, and so do slots outside the screen, which aren't shown.
     *
     * @return the fuel slot
     */
    public @Nullable Slot arrange(AbstractContainerMenu menu) {
        Slot fuel = null;

        for (var slot : menu.slots) {
            var accessor = (SlotAccessor) slot;

            if (slot.x == MA_FUEL_X && slot.y == MA_FUEL_Y) {
                fuel = slot;
                accessor.mysticalagricultureexpanded$setX(FUEL_X);
                accessor.mysticalagricultureexpanded$setY(this.fuelY());
            } else if ((slot.x != this.upgradeX || slot.y != MA_UPGRADE_Y) && slot.x >= BORDER && slot.y >= BORDER) {
                accessor.mysticalagricultureexpanded$setX(this.moveX(slot.x, slot.y));
                accessor.mysticalagricultureexpanded$setY(this.moveY(slot.y));
            }
        }

        return fuel;
    }

    /** Moves a widget the screen put in its work area along with it. */
    public void moveWidget(AbstractWidget widget, int leftPos, int topPos) {
        int x = widget.getX() - leftPos;
        int y = widget.getY() - topPos;
        widget.setPosition(leftPos + this.moveX(x, y), topPos + this.moveY(y));
    }

    /** The energy bar in the left column, in place of the mod's. */
    public CompactEnergyBarWidget energyBar(int leftPos, int topPos, IntSupplier energy, IntSupplier capacity) {
        int height = this.fuelY() - 3 - ENERGY_BAR_Y;
        return new CompactEnergyBarWidget(leftPos + ENERGY_BAR_X, topPos + ENERGY_BAR_Y, height, energy, capacity);
    }

    /** The fuel left shown over the empty fuel slot, in place of a flame widget's. */
    public FuelTooltipWidget fuelTooltip(int leftPos, int topPos, @Nullable Slot fuel, IntSupplier fuelLeft) {
        return new FuelTooltipWidget(leftPos + FUEL_X - 1, topPos + this.fuelY() - 1, SLOT_FRAME, fuel, fuelLeft);
    }

    /** A part of the texture drawn again at another place of the screen. */
    public record Copy(Region from, int toX, int toY) { }

    /** The machine half, painted over in {@link #BACKGROUND_COLOR} before the {@link #copies} are drawn. */
    public Region machineHalf() {
        return new Region(BORDER, BORDER, this.width - 2 * BORDER, LOWER_TOP - this.rise - BORDER);
    }

    /**
     * What gets drawn again from the texture over the {@link #machineHalf}, in order: the lower half, the upgrade
     * slot, the fuel slot and the work area.
     */
    public List<Copy> copies() {
        var lower = new Region(0, LOWER_TOP, this.width, this.height - LOWER_TOP);
        var upgrade = new Region(this.upgradeX - 1, MA_UPGRADE_Y - 1, SLOT_FRAME, SLOT_FRAME);
        var copies = new ArrayList<Copy>();
        copies.add(new Copy(lower, lower.x(), this.moveY(lower.y())));
        copies.add(new Copy(upgrade, upgrade.x(), upgrade.y()));
        copies.add(new Copy(FUEL_FRAME, FUEL_X - 1, this.fuelY() - 1));

        int offset = this.workOffset();
        for (var region : this.work)
            copies.add(new Copy(region, region.x() + offset, this.moveY(region.y())));

        return List.copyOf(copies);
    }

    /**
     * Redraws the screen over its texture, already drawn down to the new height: the machine half's background, the
     * lower half higher up, the upgrade slot, the fuel slot (with its placeholder when empty) and the work area. What
     * the screen draws over it afterwards is moved by the mixins.
     */
    public void extractBackground(GuiGraphicsExtractor gfx, Identifier texture, int leftPos, int topPos, boolean fuelEmpty) {
        var half = this.machineHalf();
        gfx.fill(leftPos + half.x(), topPos + half.y(), leftPos + half.x() + half.width(), topPos + half.y() + half.height(), BACKGROUND_COLOR);

        for (var copy : this.copies()) {
            var from = copy.from();
            gfx.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + copy.toX(), topPos + copy.toY(), from.x(), from.y(), from.width(), from.height(), 256, 256);
        }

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

    /** Built on first use, after mod loading, so it can check whether Mystical Automation is installed. */
    private static final class ByScreen {
        private static final Map<Class<?>, MachineScreenLayout> ALL = all();

        private static Map<Class<?>, MachineScreenLayout> all() {
            if (!ModConfigs.isAutomationInstalled())
                return MYSTICAL_AGRICULTURE;

            var all = new HashMap<>(MYSTICAL_AGRICULTURE);
            all.putAll(AutomationScreenLayouts.LAYOUTS);
            return Map.copyOf(all);
        }
    }
}
