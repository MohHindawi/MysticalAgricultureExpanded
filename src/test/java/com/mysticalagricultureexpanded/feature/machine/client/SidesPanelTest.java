package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSides;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideConfig;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import com.mysticalagricultureexpanded.feature.machine.sides.SidedMachines;
import com.mysticalagricultureexpanded.feature.machine.network.SetSideConfigPayload;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConnection;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Opens the side configuration panel on machine screens as the game does: the screen is built and initialised, the
 * panel's events run on the game bus, and its clicks go out as packets to a server that isn't there.
 */
class SidesPanelTest {
    private EssenceFurnaceTileEntity tile;

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestConnection.connect();
        TestScreens.listen();
    }

    @BeforeEach
    void newMachine() {
        allow(true);
        this.tile = SideSquareTest.furnace(Direction.NORTH);
        TestConnection.sent();
    }

    @AfterEach
    void closeScreen() {
        TestScreens.close();
        ServerMachineSettings.clear();
    }

    static Stream<Class<? extends BaseContainerScreen<?>>> screens() {
        return MachineScreenLayoutTest.screens();
    }

    @ParameterizedTest
    @MethodSource("screens")
    void fitsInTheMachineHalfWithTheSwitches(Class<? extends BaseContainerScreen<?>> screenClass) {
        this.checkLayout(this.open(screenClass), 9);
    }

    @ParameterizedTest
    @MethodSource("screens")
    void fitsInTheMachineHalfWithoutTheSwitches(Class<? extends BaseContainerScreen<?>> screenClass) {
        allow(false);
        this.checkLayout(this.open(screenClass), 7);
    }

    /** The panel's widgets, and all they draw, keep inside the machine half and clear of each other. */
    private void checkLayout(AbstractContainerScreen<?> screen, int count) {
        var panel = panelWidgets(screen);
        assertEquals(count, panel.size(), "six sides, the switches if allowed, and Reset");

        var half = machineHalf(screen);
        var problems = new ArrayList<String>();
        for (var widget : panel) {
            if (!half.encompasses(widget.getRectangle()))
                problems.add(describe(widget) + " is outside the machine half " + half);
            for (var drawn : TestGui.draw(widget, 0, 0).outside(widget.getRectangle()))
                problems.add(describe(widget) + " draws outside itself: " + drawn);
        }
        for (int i = 0; i < panel.size(); i++)
            for (int j = i + 1; j < panel.size(); j++)
                if (panel.get(i).getRectangle().intersects(panel.get(j).getRectangle()))
                    problems.add(describe(panel.get(i)) + " overlaps " + describe(panel.get(j)));
        if (!problems.isEmpty())
            fail(screen.getClass().getSimpleName() + ":\n  " + String.join("\n  ", problems));
    }

    @Test
    void laysTheSidesOutAroundTheFront() {
        var squares = squares(this.open(EssenceFurnaceScreen.class));
        var front = squares.get(RelativeSide.FRONT.ordinal()).getRectangle();

        assertEquals(position(front, 0, -20), squares.get(RelativeSide.TOP.ordinal()).getRectangle().position());
        assertEquals(position(front, 0, 20), squares.get(RelativeSide.BOTTOM.ordinal()).getRectangle().position());
        assertEquals(position(front, -20, 0), squares.get(RelativeSide.LEFT.ordinal()).getRectangle().position());
        assertEquals(position(front, 20, 0), squares.get(RelativeSide.RIGHT.ordinal()).getRectangle().position());
        assertEquals(position(front, 20, 20), squares.get(RelativeSide.BACK.ordinal()).getRectangle().position());
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void centersTheGridAndButtonsAcrossAndTheButtonsDownTheGrid(boolean switches) {
        allow(switches);
        var screen = this.open(EssenceFurnaceScreen.class);
        var panel = panelWidgets(screen);
        int left = panel.stream().mapToInt(AbstractWidget::getX).min().orElseThrow();
        int right = panel.stream().mapToInt(AbstractWidget::getRight).max().orElseThrow();
        int screenLeft = screen.getLeftPos();
        int screenRight = screenLeft + screen.getImageWidth();
        assertTrue(Math.abs((left - screenLeft) - (screenRight - right)) <= 1, "across: " + (left - screenLeft) + " and " + (screenRight - right));

        var squares = squares(screen);
        int gridTop = squares.get(RelativeSide.TOP.ordinal()).getY();
        int gridBottom = squares.get(RelativeSide.BOTTOM.ordinal()).getBottom();
        var buttons = panel.stream().filter(widget -> !(widget instanceof SideSquare)).toList();
        int buttonsTop = buttons.stream().mapToInt(AbstractWidget::getY).min().orElseThrow();
        int buttonsBottom = buttons.stream().mapToInt(AbstractWidget::getBottom).max().orElseThrow();
        assertTrue(Math.abs((buttonsTop - gridTop) - (gridBottom - buttonsBottom)) <= 1,
                "down: " + (buttonsTop - gridTop) + " and " + (gridBottom - buttonsBottom));
    }

    @Test
    void makesResetAsWideAsTheSwitches() {
        var panel = panelWidgets(this.open(EssenceFurnaceScreen.class));
        var switches = panel.stream().filter(AutoTransferSwitch.class::isInstance).toList();
        var reset = reset(panel);

        assertEquals(switches.getFirst().getX(), reset.getX());
        assertEquals(switches.getLast().getRight(), reset.getRight());
    }

    @Test
    void fitsResetToItsLabelWithoutTheSwitches() {
        allow(false);
        var reset = reset(panelWidgets(this.open(EssenceFurnaceScreen.class)));
        assertEquals(Minecraft.getInstance().font.width("Reset") + 12, reset.getWidth());
    }

    @Test
    void hidesTheMachinesWidgetsButNotItsTabs() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var hidden = new ArrayList<String>();
        var shown = new ArrayList<String>();
        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget && !panelWidgets(screen).contains(widget))
                (widget.visible ? shown : hidden).add(widget.getClass().getSimpleName());
        }

        assertEquals(List.of("EnergyBarWidget"), hidden);
        assertEquals(List.of("RedstoneModeTab", "SidesTab"), shown, "the furnace has no working area");
    }

    @Test
    void closesAgainAndShowsTheMachinesWidgets() {
        var screen = this.open(EssenceFurnaceScreen.class);
        SidesPanel.toggleNow(screen, this.tile, SidedMachines.slotsOf(this.tile));

        assertFalse(SidesPanel.isOpenOn(screen));
        assertEquals(List.of(), panelWidgets(screen));
        assertTrue(screen.children().stream().allMatch(child -> !(child instanceof AbstractWidget widget) || widget.visible));
    }

    @Test
    void closesWithTheScreen() {
        var screen = this.open(EssenceFurnaceScreen.class);
        NeoForge.EVENT_BUS.post(new ScreenEvent.Closing(screen));
        assertFalse(SidesPanel.isOpenOn(screen));
    }

    @Test
    void staysOpenWhenAnotherScreenCloses() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var other = TestScreens.build(EssenceFurnaceScreen.class);
        NeoForge.EVENT_BUS.post(new ScreenEvent.Closing(other));
        NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(other, new ArrayList<>(), _ -> fail("added to another screen"), _ -> { }));

        assertTrue(SidesPanel.isOpenOn(screen));
        assertTrue(other.children().stream().allMatch(child -> !(child instanceof AbstractWidget widget) || widget.visible), "another screen's widgets are hidden");
    }

    @Test
    void isOnlyOpenOnItsOwnScreen() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var other = TestScreens.build(EssenceFurnaceScreen.class);
        assertTrue(SidesPanel.isOpenOn(screen));
        assertFalse(SidesPanel.isOpenOn(other));
        assertFalse(SidesPanel.covers(other, screen.getLeftPos() + 10, screen.getTopPos() + 30));
    }

    @Test
    void hidesTheMachinesSlotsButNotThePlayers() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var menu = screen.getMenu();
        assertTrue(menu.slots.stream().filter(slot -> !(slot.container instanceof Inventory)).allMatch(slot -> SidesPanel.hides(screen, slot)));
        assertTrue(menu.slots.stream().filter(slot -> slot.container instanceof Inventory).noneMatch(slot -> SidesPanel.hides(screen, slot)));

        SidesPanel.toggleNow(screen, this.tile, SidedMachines.slotsOf(this.tile));
        assertTrue(menu.slots.stream().noneMatch(slot -> SidesPanel.hides(screen, slot)), "closed, it hides nothing");
    }

    @Test
    void coversTheMachineHalfOnly() {
        var screen = this.open(EssenceFurnaceScreen.class);
        int left = screen.getLeftPos();
        int top = screen.getTopPos();
        int bottom = top + MachineScreenLayout.machineHalfBottom(screen.getImageHeight());

        assertTrue(SidesPanel.covers(screen, left, top));
        assertTrue(SidesPanel.covers(screen, left + screen.getImageWidth() - 1, bottom - 1));
        assertFalse(SidesPanel.covers(screen, left, bottom), "the player's inventory");
        assertFalse(SidesPanel.covers(screen, left - 1, top));
        assertFalse(SidesPanel.covers(screen, left + screen.getImageWidth(), top));
        assertFalse(SidesPanel.covers(screen, left, top - 1), "the tabs");
    }

    @Test
    void paintsOverTheMachineHalfAndTitlesIt() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var state = new GuiRenderState();
        var gfx = new GuiGraphicsExtractor(Minecraft.getInstance(), state, 0, 0);
        NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Background(screen, gfx, 0, 0, 0));
        NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Foreground(screen, gfx, 0, 0, 0));
        var drawn = new TestGui.Drawn(state, gfx);

        var paint = drawn.fills().getFirst().bounds();
        int border = MachineScreenLayout.BORDER;
        assertEquals(new ScreenRectangle(screen.getLeftPos() + border, screen.getTopPos() + border,
                screen.getImageWidth() - border * 2, MachineScreenLayout.machineHalfBottom(screen.getImageHeight()) - border), paint);
        assertEquals(List.of("Sides"), drawn.strings());
        var title = drawn.texts().getFirst().bounds();
        int screenLeft = screen.getLeftPos();
        int screenRight = screenLeft + screen.getImageWidth();
        assertTrue(Math.abs((title.left() - screenLeft) - (screenRight - title.right())) <= 1, "the title is centered");
        assertTrue(squares(screen).stream().allMatch(square -> square.getY() > title.bottom()), "the title is above the grid");

        var titleArea = drawn.fills().get(1).bounds();
        assertTrue(titleArea.encompasses(title), "the machine's title is painted over: " + titleArea + " and " + title);
        assertEquals(paint.left(), titleArea.left());
        assertEquals(paint.right(), titleArea.right());
        assertTrue(squares(screen).stream().allMatch(square -> square.getY() >= titleArea.bottom()), "the paint stops above the grid");
    }

    @Test
    void drawsNothingOnOtherScreens() {
        this.open(EssenceFurnaceScreen.class);
        var other = TestScreens.build(EssenceFurnaceScreen.class);
        var state = new GuiRenderState();
        var gfx = new GuiGraphicsExtractor(Minecraft.getInstance(), state, 0, 0);
        NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Background(other, gfx, 0, 0, 0));
        NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Foreground(other, gfx, 0, 0, 0));
        assertEquals(List.of(), new TestGui.Drawn(state, gfx).elements());
    }

    @Test
    void cyclesASideAndShowsTheNewModeBeforeTheServerAnswers() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var top = squares(screen).get(RelativeSide.TOP.ordinal());

        TestGui.click(top, 0);

        var expected = SideConfig.DEFAULT.withMode(RelativeSide.TOP, SideMode.INPUT);
        assertEquals(List.of(new SetSideConfigPayload(this.tile.getBlockPos(), expected)), TestConnection.sent());
        assertEquals("Top: Input", TestGui.narration(top).get(NarratedElementType.TITLE));

        TestGui.click(top, 1);
        TestGui.click(top, 1);
        var back = SideConfig.DEFAULT.withMode(RelativeSide.TOP, SideMode.NONE);
        assertEquals(new SetSideConfigPayload(this.tile.getBlockPos(), back), TestConnection.sent().getLast(),
                "right-clicking goes back from the change not yet answered");
    }

    @Test
    void showsTheServersConfigurationOnceItCatchesUp() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var front = squares(screen).get(RelativeSide.FRONT.ordinal());
        TestGui.click(front, 0);

        MachineSides.setConfig(this.tile, SideConfig.DEFAULT.withMode(RelativeSide.FRONT, SideMode.INPUT));
        assertEquals("Front (North): Input", TestGui.narration(front).get(NarratedElementType.TITLE));
        MachineSides.setConfig(this.tile, SideConfig.DEFAULT.withMode(RelativeSide.FRONT, SideMode.OUTPUT));
        assertEquals("Front (North): Output", TestGui.narration(front).get(NarratedElementType.TITLE),
                "the server's copy once it has the change");
    }

    @Test
    void showsTheServersConfigurationIfItNeverAnswers() throws InterruptedException {
        var screen = this.open(EssenceFurnaceScreen.class);
        var top = squares(screen).get(RelativeSide.TOP.ordinal());
        var before = TestGui.narration(top).get(NarratedElementType.TITLE);
        TestGui.click(top, 0);
        assertEquals("Top: Input", TestGui.narration(top).get(NarratedElementType.TITLE));

        Thread.sleep(1_100);

        assertEquals(before, TestGui.narration(top).get(NarratedElementType.TITLE), "a second later, with the server still on the old one");
    }

    @Test
    void resetsTheSidesButKeepsTheSwitches() {
        MachineSides.setConfig(this.tile, SideConfig.DEFAULT.withMode(RelativeSide.BACK, SideMode.OUTPUT)
                .withMode(RelativeSide.TOP, SideMode.NONE).withAutoInput(true));
        var screen = this.open(EssenceFurnaceScreen.class);

        TestGui.click(reset(panelWidgets(screen)), 0);

        assertEquals(List.of(new SetSideConfigPayload(this.tile.getBlockPos(), SideConfig.DEFAULT.withAutoInput(true))), TestConnection.sent());
    }

    @Test
    void switchesAutoInputAndAutoOutput() {
        var screen = this.open(EssenceFurnaceScreen.class);
        var switches = panelWidgets(screen).stream().filter(AutoTransferSwitch.class::isInstance).toList();

        TestGui.click(switches.get(0), 0);
        TestGui.click(switches.get(1), 0);

        var pos = this.tile.getBlockPos();
        assertEquals(List.of(new SetSideConfigPayload(pos, SideConfig.DEFAULT.withAutoInput(true)),
                new SetSideConfigPayload(pos, SideConfig.DEFAULT.withAutoInput(true).withAutoOutput(true))), TestConnection.sent());
    }

    @Test
    void explainsResetOnHover() {
        var reset = reset(panelWidgets(this.open(EssenceFurnaceScreen.class)));
        var tooltip = TestGui.drawResting(reset, reset.getX() + 2, reset.getY() + 2).tooltip();
        assertEquals("Puts every side back to how the machine normally works.", String.join(" ", tooltip));
    }

    /** Shows the screen and opens the panel on it. */
    private AbstractContainerScreen<?> open(Class<? extends BaseContainerScreen<?>> screenClass) {
        var screen = TestScreens.show(screenClass);
        SidesPanel.toggleNow(screen, this.tile, SidedMachines.slotsOf(this.tile));
        assertTrue(SidesPanel.isOpenOn(screen));
        return screen;
    }

    private static void allow(boolean autoTransfer) {
        ServerMachineSettings.set(true, RedstoneMode.PAUSE_WHEN_POWERED, true, true, autoTransfer);
    }

    /** The room the panel has: inside the border, under the title, above the player's inventory. */
    private static ScreenRectangle machineHalf(AbstractContainerScreen<?> screen) {
        int border = MachineScreenLayout.BORDER;
        int top = screen.getTopPos() + MachineScreenLayout.titleY(screen) + Minecraft.getInstance().font.lineHeight;
        int bottom = screen.getTopPos() + MachineScreenLayout.machineHalfBottom(screen.getImageHeight());
        return new ScreenRectangle(screen.getLeftPos() + border, top, screen.getImageWidth() - border * 2, bottom - top);
    }

    private static List<AbstractWidget> panelWidgets(AbstractContainerScreen<?> screen) {
        return screen.children().stream()
                .filter(child -> child instanceof SideSquare || child instanceof AutoTransferSwitch || child instanceof Button button && button.visible)
                .map(AbstractWidget.class::cast)
                .toList();
    }

    /** The side squares, in the order of {@link RelativeSide}. */
    private static List<SideSquare> squares(AbstractContainerScreen<?> screen) {
        var squares = screen.children().stream().filter(SideSquare.class::isInstance).map(SideSquare.class::cast).toList();
        assertEquals(6, squares.size());
        return Stream.of(RelativeSide.values())
                .map(side -> squares.stream().filter(square -> square.getMessage().getString().startsWith(side.displayName(Direction.NORTH).getString())).findFirst().orElseThrow())
                .toList();
    }

    private static Button reset(List<AbstractWidget> panel) {
        return panel.stream().filter(Button.class::isInstance).map(Button.class::cast).findFirst().orElseThrow();
    }

    private static net.minecraft.client.gui.navigation.ScreenPosition position(ScreenRectangle from, int dx, int dy) {
        return new net.minecraft.client.gui.navigation.ScreenPosition(from.left() + dx, from.top() + dy);
    }

    private static String describe(AbstractWidget widget) {
        return widget.getClass().getSimpleName() + " \"" + widget.getMessage().getString() + "\" at " + widget.getRectangle();
    }
}
