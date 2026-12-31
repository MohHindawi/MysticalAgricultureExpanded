package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.tinkering.HighestAugmentWins;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.blakebr0.mysticalagriculture.handler.TinkerableHandler;
import net.neoforged.neoforge.common.NeoForge;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableMenu;
import com.mysticalagricultureexpanded.feature.tooltipfullstops.client.TrailingFullStops;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import com.mysticalagricultureexpanded.testing.DocCanvas;
import com.mysticalagricultureexpanded.testing.DocModels;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.joml.Matrix4f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static com.mysticalagricultureexpanded.testing.DocCanvas.SCALE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Draws the docs' pictures of the Augmenting Table into {@code docs/images}, from the screen's own layout and the
 * block's own model. Only run when asked, with {@code DOC_IMAGES=true ./gradlew test --tests '*AugmentingTableImages'
 * --rerun}, since the pictures are checked in.
 */
@EnabledIfEnvironmentVariable(named = "DOC_IMAGES", matches = "true")
class AugmentingTableImages {
    private static final int EQUIPMENT = AugmentingTableBlockEntity.EQUIPMENT;
    private static final int FIRST_AUGMENT = AugmentingTableBlockEntity.FIRST_AUGMENT;
    /** How far round the equipment has turned in the pictures, so it shows its depth. */
    private static final float ANGLE = 35;
    private static final int GAP = 16;

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @Test
    void theScreen() {
        var pickaxe = new ItemStack(ModItems.SUPREMIUM_PICKAXE.get());
        AugmentUtils.addAugment(pickaxe, ModAugments.MINING_AOE_III, 0);
        var menu = menu(pickaxe);
        var panel = DocCanvas.panel("Augmenting Table", "A Supremium Pickaxe with Mining AOE III on", AugmentingTableView.WIDTH, AugmentingTableView.HEIGHT);
        screen(panel.canvas(), menu, panel.x(), panel.y(), -1);
        panel.canvas().save(output("augmenting-table.png"));
    }

    @Test
    void theItem() {
        int big = 96;
        var name = List.<Component>of(Component.translatable("block.mysticalagricultureexpanded.augmenting_table"));
        var tooltip = DocCanvas.tooltipSize(name);
        int w = big + GAP + 18 + 12 + tooltip[0] + 4;
        var panel = DocCanvas.panel("Augmenting Table", null, w, big);
        var canvas = panel.canvas();
        // the block's model as the game turns it for the GUI: 30 degrees down, 45 round, at 0.625
        var view = new Matrix4f().rotateXYZ(rad(30), rad(45), 0).scale(0.625F);
        var item = new DocModels().block(MysticalAgricultureExpanded.resource("block/augmenting_table"), DocModels.centred());
        canvas.picture(item.render(big * SCALE, big * SCALE, view, big * SCALE, DocModels.Shading.GUI_BLOCK), panel.x(), panel.y());
        int slotX = panel.x() + big + GAP, slotY = panel.y() + big / 2 - 9;
        slot(canvas, slotX, slotY);
        int small = 16 * SCALE;
        canvas.picture(item.render(small, small, view, small, DocModels.Shading.GUI_BLOCK), slotX + 1, slotY + 1);
        canvas.tooltip(name, slotX + 9 + 12, slotY + 9 - 12 + 6);
        canvas.save(output("augmenting-table-item.png"));
    }

    @Test
    void thePlacedTable() {
        int size = 112;
        var panel = DocCanvas.panel("Augmenting Table", "Placed, with a Supremium Sword and Strength III", size, size);
        var sword = new ItemStack(ModItems.SUPREMIUM_SWORD.get());
        var strength = ModAugments.STRENGTH_III;
        var scene = new DocModels().block(MysticalAgricultureExpanded.resource("block/augmenting_table"), new Matrix4f().scale(1 / 16F));
        lay(scene, sword.getItem(), AugmentingTableTop.equipment(Direction.NORTH));
        lay(scene, strength.getItem(), AugmentingTableTop.augment(Direction.NORTH, 0));
        // seen from the south west and above, the player who placed it having faced north
        var view = new Matrix4f().rotateX(rad(30)).rotateY(rad(-45)).translate(-0.5F, -0.5F, -0.5F);
        var picture = scene.render(size * SCALE, size * SCALE, view, size * SCALE * 0.62F, DocModels.Shading.WORLD);
        panel.canvas().picture(picture, panel.x(), panel.y());
        panel.canvas().save(output("augmenting-table-placed.png"));
    }

    @Test
    void aSlotNoAugmentExistsFor() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOW.get()));
        var lines = AugmentingTableView.tooltip(menu, 0);
        assertFalse(lines.isEmpty(), "the bow's slots are red");
        var slot = menu.getSlot(FIRST_AUGMENT);
        var size = DocCanvas.tooltipSize(lines);
        int right = slot.x + 8 + 12 + size[0] + 4;
        var panel = DocCanvas.panel("Augmenting Table", "An Awakened Supremium Bow: no augment goes on a bow", Math.max(AugmentingTableView.WIDTH, right), AugmentingTableView.HEIGHT);
        screen(panel.canvas(), menu, panel.x(), panel.y(), FIRST_AUGMENT);
        panel.canvas().tooltip(lines, panel.x() + slot.x + 8 + 12, panel.y() + slot.y + 8 - 12);
        panel.canvas().save(output("augmenting-table-no-augment.png"));
    }

    @Test
    void theAugmentsThatFit() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.STRENGTH_II, 0);
        var menu = menu(sword);
        var lines = AugmentingTableView.applicableTooltip(menu, 1);
        assertEquals(List.of("Applicable Augments:", "  Attack AOE I, II, III", "  Strength III", "2 more fit but won't stack with equipped augments"),
                lines.stream().map(Component::getString).toList());
        var slot = menu.getSlot(FIRST_AUGMENT + 1);
        var size = DocCanvas.tooltipSize(lines);
        int right = slot.x + 8 + 12 + size[0] + 4;
        var panel = DocCanvas.panel("Augmenting Table", "Hovering an empty augment slot lists the augments applicable to the equipment",
                Math.max(AugmentingTableView.WIDTH, right), AugmentingTableView.HEIGHT);
        screen(panel.canvas(), menu, panel.x(), panel.y(), FIRST_AUGMENT + 1);
        panel.canvas().tooltip(lines, panel.x() + slot.x + 8 + 12, panel.y() + slot.y + 8 - 12);
        panel.canvas().save(output("augmenting-table-applicable.png"));
    }

    @Test
    void anAugmentThatDoesNothing() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.STRENGTH_I, 0);
        AugmentUtils.addAugment(sword, ModAugments.STRENGTH_III, 1);
        var menu = menu(sword);
        var slot = menu.getSlot(FIRST_AUGMENT);
        var lines = new ArrayList<>(itemTooltip(slot.getItem()));
        lines.addAll(AugmentingTableView.idleTooltip(menu, slot));
        assertEquals("Grants Strength I", lines.get(2).getString(), "MA's description, without its full stop");
        assertTrue(lines.stream().noneMatch(line -> line.getString().endsWith(".")), "no line ends in a full stop");
        var size = DocCanvas.tooltipSize(lines);
        int right = slot.x + 8 + 12 + size[0] + 4;
        var panel = DocCanvas.panel("Augmenting Table", "Strength I and III on an Awakened Supremium Sword: only the higher counts",
                Math.max(AugmentingTableView.WIDTH, right), AugmentingTableView.HEIGHT);
        screen(panel.canvas(), menu, panel.x(), panel.y(), FIRST_AUGMENT);
        panel.canvas().tooltip(lines, panel.x() + slot.x + 8 + 12, panel.y() + slot.y + 8 - 12);
        panel.canvas().save(output("augmenting-table-non-stacking.png"));
    }

    @Test
    void theStackingTooltips() {
        var augments = List.of(ModAugments.HEALTH_BOOST_V, ModAugments.STRENGTH_III, ModAugments.SPEED_III);
        var tooltips = augments.stream().map(augment -> itemTooltip(new ItemStack(augment.getItem()))).toList();
        for (int i = 0; i < augments.size(); i++) {
            assertEquals(AugmentStackingTooltips.line(augments.get(i)), tooltips.get(i).getLast(), "the stacking line last");
            assertTrue(tooltips.get(i).stream().noneMatch(line -> line.getString().endsWith(".")), "no line ends in a full stop");
        }
        int w = 0, h = 0;
        for (var lines : tooltips) {
            var size = DocCanvas.tooltipSize(lines);
            w = Math.max(w, 18 + 12 + size[0] + 4);
            h += Math.max(18, size[1] + 8) + GAP;
        }
        h -= GAP;
        var panel = DocCanvas.panel("Augment tooltips", "Whether more than one of a kind does anything", w, h);
        var canvas = panel.canvas();
        int y = panel.y();
        for (int i = 0; i < augments.size(); i++) {
            var lines = tooltips.get(i);
            var size = DocCanvas.tooltipSize(lines);
            slot(canvas, panel.x(), y + 4);
            item(canvas, augments.get(i).getItem(), panel.x() + 1, y + 5);
            canvas.tooltip(lines, panel.x() + 18 + 12, y + 4);
            y += Math.max(18, size[1] + 8) + GAP;
        }
        canvas.save(output("augment-stacking.png"));
    }

    @Test
    void theHigherAugmentWorks() {
        var listeners = List.of(new TinkerableHandler(), new HighestAugmentWins());
        listeners.forEach(NeoForge.EVENT_BUS::register);
        try {
            var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
            AugmentUtils.addAugment(sword, ModAugments.STRENGTH_I, 0);
            AugmentUtils.addAugment(sword, ModAugments.STRENGTH_III, 1);
            var before = new ArrayList<List<Component>>();
            TestConfig.with(ModConfigs.AUGMENT_HIGHEST_WINS, false, () -> before.add(weaponTooltip(sword)));
            var after = weaponTooltip(sword);
            assertEquals("+5 Attack Damage", before.getFirst().get(before.getFirst().size() - 2).getString(), "Strength I's damage in MA");
            assertEquals("+20 Attack Damage", after.get(after.size() - 2).getString(), "Strength III's damage");
            // the sword's own: 3 + Awakened Supremium's 25 + the player's 1, and -2.4 + the player's 4
            for (var lines : List.of(before.getFirst(), after)) {
                var text = lines.stream().map(Component::getString).toList();
                assertTrue(text.contains(" 29 Attack Damage"), "the sword's own damage, in " + text);
                assertTrue(text.contains(" 1.6 Attack Speed"), "the sword's speed, in " + text);
            }
            higherAugmentPicture(sword, before.getFirst(), after);
        } finally {
            listeners.forEach(NeoForge.EVENT_BUS::unregister);
        }
    }

    /** A weapon's tooltip as a player sees it, its attack damage and speed counting the player's own. */
    private static List<Component> weaponTooltip(ItemStack stack) {
        return stack.getTooltipLines(Item.TooltipContext.EMPTY, TestClient.player(), TooltipFlag.NORMAL);
    }

    /** Side by side, the sword's tooltip in Mystical Agriculture and in this mod. */
    private static void higherAugmentPicture(ItemStack sword, List<Component> before, List<Component> after) {
        var tooltips = List.of(before, after);
        int w = 0, h = 0;
        for (var lines : tooltips) {
            var size = DocCanvas.tooltipSize(lines);
            w = Math.max(w, 18 + 12 + size[0] + 4);
            h = Math.max(h, Math.max(18, size[1] + 8));
        }
        var picture = DocCanvas.comparison("Strength I and III", "On an Awakened Supremium Sword",
                new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture", "Only the first one works: 34 a hit"),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded", "The higher one works: 49 a hit"), w, h);
        var canvas = picture.canvas();
        for (int i = 0; i < 2; i++) {
            int x = picture.x(i), y = picture.y();
            slot(canvas, x, y + 4);
            item(canvas, sword.getItem(), x + 1, y + 5);
            canvas.tooltip(tooltips.get(i), x + 18 + 12, y + 4);
        }
        canvas.save(output("higher-augment-wins.png"));
    }

    // --- drawing -------------------------------------------------------------------------------------------------------

    /** The screen as the game draws it, its top left at {@code (x, y)}, the slot {@code hovered} highlighted. */
    private static void screen(DocCanvas canvas, AugmentingTableMenu menu, int x, int y, int hovered) {
        var background = TestGui.draw(gfx -> AugmentingTableView.extractBackground(gfx, 0, 0, menu, 0));
        canvas.drawn(background, x, y);
        for (var turning : background.pictures()) {
            if (turning instanceof SpinningItemRenderState spinning) {
                int size = (spinning.x1() - spinning.x0()) * SCALE;
                var scene = new DocModels().item(spinning.stack().getItem(), new Matrix4f().rotateY(rad(ANGLE)).mul(DocModels.centred()));
                canvas.picture(scene.render(size, size, new Matrix4f(), spinning.scale() * SCALE, DocModels.Shading.GUI_ITEM), x + spinning.x0(), y + spinning.y0());
            }
        }
        for (var slot : menu.slots)
            if (slot.hasItem() && slot.isActive())
                item(canvas, slot.getItem().getItem(), x + slot.x, y + slot.y);
        if (hovered >= 0) {
            var slot = menu.getSlot(hovered);
            canvas.fill(x + slot.x, y + slot.y, 16, 16, 0x80FFFFFF);
        }
        var font = Minecraft.getInstance().font;
        var labels = TestGui.draw(gfx -> AugmentingTableView.extractLabels(gfx, font, Component.translatable("container.mysticalagricultureexpanded.augmenting_table"),
                Component.translatable("container.inventory"), menu));
        canvas.drawn(labels, x, y);
    }

    /** An item as the GUI draws it flat in a slot, its top left at {@code (x, y)}. */
    private static void item(DocCanvas canvas, Item item, int x, int y) {
        canvas.blit(DocModels.sprite(item), x, y, 16, 16);
    }

    /** A slot's frame, 18 by 18, as in the game's inventory. */
    private static void slot(DocCanvas canvas, int x, int y) {
        canvas.fill(x, y, 18, 18, 0xFF8B8B8B);
        canvas.fill(x, y, 17, 1, 0xFF373737);
        canvas.fill(x, y, 1, 17, 0xFF373737);
        canvas.fill(x + 1, y + 17, 17, 1, 0xFFFFFFFF);
        canvas.fill(x + 17, y + 1, 1, 17, 0xFFFFFFFF);
    }

    /** An item lying flat on the table's top, as {@link AugmentingTableRenderer} lays it, as the game draws a fixed item. */
    private static void lay(DocModels scene, Item item, AugmentingTableTop.Placement placement) {
        var transform = new Matrix4f().translate((float) placement.x(), (float) placement.y(), (float) placement.z())
                .rotateY(rad(placement.yRotation())).rotateX(rad(90)).scale(placement.scale())
                .rotateY(rad(180)) // the fixed display of an item's model
                .mul(DocModels.centred());
        scene.item(item, transform);
    }

    // --- helpers -------------------------------------------------------------------------------------------------------

    private static AugmentingTableMenu menu(ItemStack equipment) {
        var menu = TestClient.menu(AugmentingTableMenu.class);
        menu.getSlot(EQUIPMENT).set(equipment);
        return menu;
    }

    /** The item's tooltip as the game shows it, with this mod's stacking line and without full stops at the line ends. */
    private static List<Component> itemTooltip(ItemStack stack) {
        var bus = BusBuilder.builder().build();
        AugmentStackingTooltips.register(bus);
        TrailingFullStops.register(bus);
        var lines = new ArrayList<>(stack.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL));
        bus.post(new ItemTooltipEvent(stack, null, lines, TooltipFlag.NORMAL, Item.TooltipContext.EMPTY));
        return lines;
    }

    private static float rad(float degrees) {
        return (float) Math.toRadians(degrees);
    }

    /** A file in the project's {@code docs/images}, found from wherever the tests run. */
    private static File output(String name) {
        var dir = new File("").getAbsoluteFile();
        while (dir != null && !new File(dir, "settings.gradle").exists())
            dir = dir.getParentFile();
        if (dir == null)
            throw new IllegalStateException("no project folder above " + new File("").getAbsolutePath());
        return new File(dir, "docs/images/" + name);
    }
}
