package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableMenu;
import com.mysticalagricultureexpanded.testing.DetailedArmorOn;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry;
import com.mysticalagricultureexpanded.feature.armor.client.ChainmailChestplate;
import com.mysticalagricultureexpanded.feature.armor.client.HelmetHorns;
import com.mysticalagricultureexpanded.feature.armor.client.PlatedLeggings;
import com.mysticalagricultureexpanded.feature.armor.client.RingedBoots;
import com.mysticalagricultureexpanded.feature.armor.client.RingedHelmet;
import com.mysticalagricultureexpanded.feature.armor.client.ShoulderPlates;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Augmenting Table's screen: its slots, frames, labels and big equipment, empty, with equipment of one and two
 * augment slots, with augments on, and emptied again. Each picture is saved to {@code build/test-screens}: the
 * texture and fills as drawn, items as their sprites, and text as a bar of its colour.
 */
@ExtendWith(DetailedArmorOn.class)
class AugmentingTableViewTest {
    private static final int LEFT = 0;
    private static final int TOP = 0;
    private static final int EQUIPMENT = AugmentingTableBlockEntity.EQUIPMENT;
    private static final int FIRST_AUGMENT = AugmentingTableBlockEntity.FIRST_AUGMENT;

    private static BufferedImage texture;

    @BeforeAll
    static void setUp() throws IOException {
        TestGui.install();
        texture = image("assets/mysticalagricultureexpanded/textures/gui/augmenting_table.png");
        assertNotNull(texture, "no texture");
    }

    @Test
    void theSlotsAreInAColumnRightOfTheShowcaseAndTheInventoryIsUnderThem() {
        var menu = menu(null);

        assertEquals(List.of(77, 20), position(menu, EQUIPMENT));
        assertEquals(List.of(List.of(77, 47), List.of(77, 73)), List.of(position(menu, FIRST_AUGMENT), position(menu, FIRST_AUGMENT + 1)));
        assertEquals(List.of(8, 111), position(menu, AugmentingTableBlockEntity.SIZE));
        assertEquals(List.of(8, 169), position(menu, AugmentingTableBlockEntity.SIZE + 27));
        assertEquals(AugmentingTableBlockEntity.SIZE + 36, menu.slots.size());
    }

    @Test
    void anEmptyTableShowsAGreyGhostPickaxeAndPadlocksItsAugmentSlots() {
        var menu = menu(null);
        var background = background(menu, 0);
        var labels = labels(menu);
        picture(menu, "augmenting_table_empty");

        assertFrames(background, menu, true, false, false);
        assertEquals(List.of(), items(background), "no item, so no tier colour");
        assertEquals(List.of(), background.pictures(), "nothing spins");
        var addOne = AugmentingTableView.wrap(font(), "Add tool or armor", AugmentingTableView.labelX(menu.getSlot(EQUIPMENT)));
        assertEquals(List.of("Add tool or armor"), addOne.lines(), "on one line");
        assertEquals(AugmentingTableView.LABEL_SCALE, addOne.scale());
        assertEquals(java.util.Set.of(new ScreenRectangle(menu.getSlot(EQUIPMENT).x, menu.getSlot(EQUIPMENT).y, 16, 16),
                new ScreenRectangle(AugmentingTableView.SHOWCASE_X, AugmentingTableView.SHOWCASE_Y, AugmentingTableView.SHOWCASE_SIZE, AugmentingTableView.SHOWCASE_SIZE)), java.util.Set.copyOf(ghosts(background)));
        assertCovered(background, menu.getSlot(EQUIPMENT).x, menu.getSlot(EQUIPMENT).y, 16, AugmentingTableView.GHOST_COVER);
        assertCovered(background, AugmentingTableView.SHOWCASE_X, AugmentingTableView.SHOWCASE_Y, AugmentingTableView.SHOWCASE_SIZE, AugmentingTableView.BIG_GHOST_COVER);
        assertEquals(List.of(), shadow(background));
        assertLabels(labels, List.of(
                List.of("Augmenting Table", AugmentingTableView.LABEL_COLOR), List.of("Inventory", AugmentingTableView.LABEL_COLOR),
                List.of("Equipment", AugmentingTableView.LABEL_COLOR), List.of("Add tool or armor", AugmentingTableView.SUB_COLOR),
                List.of("Augment I", AugmentingTableView.LOCKED_COLOR), List.of("Locked", AugmentingTableView.LOCKED_COLOR),
                List.of("Augment II", AugmentingTableView.LOCKED_COLOR), List.of("Locked", AugmentingTableView.LOCKED_COLOR)));
    }

    @Test
    void aHelmetOpensItsAugmentSlotAndIsWornOverAShadowInItsTiersColour() {
        var menu = menu(new ItemStack(ModItems.INFERIUM_HELMET.get()));
        var background = background(menu, 0);
        var labels = labels(menu);
        picture(menu, "augmenting_table_one_augment");

        assertFrames(background, menu, true, true, false);
        assertEquals(List.of(), items(background), "not as a flat item");
        assertEquals(ModItems.INFERIUM_HELMET.get(), worn(background).stack().getItem());
        var shadow = shadow(background);
        assertEquals(AugmentingTableView.SHADOW_ROWS.length, shadow.size());
        assertTrue(shadow.stream().allMatch(row -> row.col1() == ARGB.color(AugmentingTableView.SHADOW_ALPHA, AugmentingTableView.tierColor(1))));
        assertEquals(AugmentingTableView.SHOWCASE_X + 24, (shadow.get(3).bounds().left() + shadow.get(3).bounds().right()) / 2, "centred under the item");
        assertLabels(labels.subList(2, labels.size()), List.of(
                List.of("Equipment", AugmentingTableView.LABEL_COLOR), List.of("Tier 1", AugmentingTableView.tierColor(1)),
                List.of("Augment I", AugmentingTableView.LABEL_COLOR), List.of("Empty", AugmentingTableView.SUB_COLOR),
                List.of("Augment II", AugmentingTableView.LOCKED_COLOR), List.of("Locked", AugmentingTableView.LOCKED_COLOR)));
    }

    @Test
    void anAwakenedSupremiumSwordOpensBothAugmentSlots() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        var background = background(menu, 0);
        var spinning = spinning(background);
        assertEquals(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), spinning.stack().getItem(), "a tool spins as an item");
        assertEquals(new ScreenRectangle(AugmentingTableView.SHOWCASE_X, AugmentingTableView.SHOWCASE_Y, 48, 48), spinning.bounds());
        assertEquals(48, spinning.scale(), "a block is as wide as the square");
        assertEquals(AugmentingTableView.SHADOW_Y, shadow(background).getFirst().bounds().top());
        picture(menu, "augmenting_table_two_augments");

        assertFrames(background, menu, true, true, true);
        assertEquals("Tier 5", TestGui.Drawn.string(labels(menu).get(3)));
    }

    @Test
    void anAugmentOnTheEquipmentIsInItsSlotAndNamedInItsTiersColour() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.ATTACK_AOE_I, 1);
        var menu = menu(sword);
        var labels = labels(menu);
        picture(menu, "augmenting_table_augment");

        assertTrue(menu.getSlot(FIRST_AUGMENT).getItem().isEmpty());
        assertEquals(ModAugments.ATTACK_AOE_I.getItem(), menu.getSlot(FIRST_AUGMENT + 1).getItem().getItem());
        assertLabels(labels.subList(4, labels.size()), List.of(
                List.of("Augment I", AugmentingTableView.LABEL_COLOR), List.of("Empty", AugmentingTableView.SUB_COLOR),
                List.of("Augment II", AugmentingTableView.LABEL_COLOR), List.of(name(ModAugments.ATTACK_AOE_I), AugmentingTableView.tierColor(3))));
    }

    @Test
    void eachTierHasItsEssenceColourDarkenedOnlyAsFarAsItTakesToReadWell() {
        var colors = new ArrayList<Integer>();
        for (int tier = 0; tier <= 5; tier++) {
            int color = AugmentingTableView.tierColor(tier);
            colors.add(color);
            assertTrue(AugmentingTableView.contrast(color, AugmentingTableView.BACKGROUND) >= AugmentingTableView.MIN_CONTRAST, "tier " + tier);
            int lighter = ARGB.opaque(ARGB.scaleRGB(color, 1.03F));
            assertTrue(AugmentingTableView.contrast(lighter, AugmentingTableView.BACKGROUND) < AugmentingTableView.MIN_CONTRAST, "no darker than it needs: tier " + tier);
        }
        assertEquals(6, colors.stream().distinct().count());
        for (var tier : List.of(CropTier.ONE, CropTier.TWO, CropTier.THREE, CropTier.FOUR, CropTier.FIVE)) {
            int essence = tier.getColor(), color = AugmentingTableView.tierColor(tier.getValue());
            double darker = maxChannel(color) / (double) maxChannel(essence);
            for (int shift : new int[] { 16, 8, 0 })
                assertEquals((essence >> shift & 0xFF) * darker, color >> shift & 0xFF, 2, "MA's essence colour, darker: tier " + tier.getValue() + " " + Integer.toHexString(color));
        }
    }

    private static int maxChannel(int color) {
        return Math.max(ARGB.red(color), Math.max(ARGB.green(color), ARGB.blue(color)));
    }

    @Test
    void theScreensTextReadsWellExceptWhatsLocked() {
        for (int color : new int[] { AugmentingTableView.LABEL_COLOR, AugmentingTableView.SUB_COLOR, AugmentingTableView.UNFILLABLE_COLOR })
            assertTrue(AugmentingTableView.contrast(color, AugmentingTableView.BACKGROUND) >= AugmentingTableView.MIN_CONTRAST, Integer.toHexString(color));
        assertTrue(AugmentingTableView.contrast(AugmentingTableView.LOCKED_COLOR, AugmentingTableView.BACKGROUND) < 3, "locked is faint on purpose");
        assertEquals(21, AugmentingTableView.contrast(0xFF000000, 0xFFFFFFFF), 1e-6);
        assertEquals(1, AugmentingTableView.contrast(0xFF808080, 0xFF808080), 1e-6);
        assertEquals(AugmentingTableView.contrast(0xFF000000, 0xFFC6C6C6), AugmentingTableView.contrast(0xFFC6C6C6, 0xFF000000), 1e-6);
        assertFalse(labels(menu(null)).stream().anyMatch(text -> TestGui.Drawn.string(text).isEmpty()));
    }

    @Test
    void everyAugmentNameFitsOnTwoLinesAtLabelSizeAndIsNeverCut() {
        var font = font();
        int x = AugmentingTableView.labelX(menu(null).getSlot(FIRST_AUGMENT));
        for (var augment : MysticalAgricultureAPI.getAugmentRegistry().getAugments()) {
            var wrapped = AugmentingTableView.wrap(font, name(augment), x);
            assertEquals(AugmentingTableView.LABEL_SCALE, wrapped.scale(), name(augment));
            assertTrue(wrapped.lines().size() <= AugmentingTableView.SUB_LINES, name(augment));
            assertEquals(name(augment), String.join(" ", wrapped.lines()));
            for (var line : wrapped.lines())
                assertTrue(x + font.width(line) * wrapped.scale() <= AugmentingTableView.LABEL_RIGHT, line);
            assertFalse(wrapped.lines().size() > 1 && wrapped.lines().getLast().matches("[IVX]+"), "a numeral alone on a line: " + wrapped.lines());
        }
        assertEquals(List.of("Health Boost I"), AugmentingTableView.wrap(font, name(ModAugments.HEALTH_BOOST_I), x).lines());
        assertEquals(List.of("Mining Fatigue", "Resistance"), AugmentingTableView.wrap(font, name(ModAugments.MINING_FATIGUE_RESISTANCE), x).lines());
        assertEquals(List.of("Empty"), AugmentingTableView.wrap(font, "Empty", x).lines());
    }

    @Test
    void aNameTooLongForTwoLinesIsMadeSmallerNotCut() {
        var font = font();
        int x = AugmentingTableView.labelX(menu(null).getSlot(FIRST_AUGMENT));
        var name = "Extraordinarily Long Augment Name From Another Mod";
        var wrapped = AugmentingTableView.wrap(font, name, x);

        assertTrue(wrapped.scale() < AugmentingTableView.LABEL_SCALE);
        assertEquals(AugmentingTableView.SUB_LINES, wrapped.lines().size());
        assertEquals(name, String.join(" ", wrapped.lines()));
        for (var line : wrapped.lines())
            assertTrue(x + font.width(line) * wrapped.scale() <= AugmentingTableView.LABEL_RIGHT, line);
    }

    @Test
    void aLongAugmentNameWrapsUnderItsHeadingInItsTiersColour() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.MINING_FATIGUE_RESISTANCE, 0);
        var menu = menu(sword);
        var labels = labels(menu);
        picture(menu, "augmenting_table_long_name");

        int color = AugmentingTableView.tierColor(ModAugments.MINING_FATIGUE_RESISTANCE.getTier());
        assertLabels(labels.subList(4, 7), List.of(List.of("Augment I", AugmentingTableView.LABEL_COLOR),
                List.of("Mining Fatigue", color), List.of("Resistance", color)));
        var slot = menu.getSlot(FIRST_AUGMENT);
        int top = slot.y - 3; // heading and two lines, 8 + 2 * 6.75 tall, centred on the 16 px slot
        assertEquals(top, labels.get(4).bounds().top());
        assertEquals(top + AugmentingTableView.SUB_DOWN, labels.get(5).bounds().top());
        assertEquals((int) (top + AugmentingTableView.SUB_DOWN + font().lineHeight * AugmentingTableView.LABEL_SCALE), labels.get(6).bounds().top());
        var oneLine = labels(menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get())));
        assertEquals(slot.y + 1, oneLine.get(4).bounds().top(), "a heading and one line, 14.75 tall, centred too");
        assertEquals(AugmentingTableView.labelX(slot), labels.get(6).bounds().left());
        for (var label : labels.subList(4, 7))
            assertEquals(font().width(TestGui.Drawn.string(label)) * AugmentingTableView.LABEL_SCALE, label.bounds().width(), 1, "drawn a step smaller: " + TestGui.Drawn.string(label));
    }

    @Test
    void takingTheEquipmentOutPadlocksItsSlotsAndBringsTheGhostBack() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.ATTACK_AOE_I, 0);
        var menu = menu(sword);
        menu.getSlot(EQUIPMENT).set(ItemStack.EMPTY);
        var background = background(menu, 0);
        picture(menu, "augmenting_table_emptied");

        assertTrue(menu.getSlot(FIRST_AUGMENT).getItem().isEmpty(), "the augment went with the sword");
        assertFrames(background, menu, true, false, false);
        assertEquals(List.of(), items(background));
        assertEquals(List.of(), background.pictures());
        assertEquals(2, ghosts(background).size());
    }

    @Test
    void armorTurnsAsItLooksWornInTheShowcaseOverItsShadowAndAnythingElseSpinsAsAnItem() {
        var pieces = java.util.Map.of(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), net.minecraft.world.entity.EquipmentSlot.HEAD,
                ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get(), net.minecraft.world.entity.EquipmentSlot.CHEST,
                ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get(), net.minecraft.world.entity.EquipmentSlot.LEGS,
                ModItems.INFERIUM_BOOTS.get(), net.minecraft.world.entity.EquipmentSlot.FEET);
        long quarter = AugmentingTableView.SPIN_PERIOD / 4;
        pieces.forEach((item, slot) -> {
            var background = background(menu(new ItemStack(item)), quarter);
            var worn = worn(background);
            assertEquals(item, worn.stack().getItem());
            assertEquals(slot, worn.slot(), item.toString());
            assertEquals(90, worn.angle(), 1e-4, "it turns as the items do");
            assertEquals(new ScreenRectangle(LEFT + AugmentingTableView.SHOWCASE_X, TOP + AugmentingTableView.SHOWCASE_Y,
                    AugmentingTableView.SHOWCASE_SIZE, AugmentingTableView.SHOWCASE_SIZE), worn.bounds(), "in the showcase, where tools spin");
            var framing = AugmentingTableView.framing(worn.stack(), slot);
            assertEquals(framing.scale(), worn.scale());
            assertEquals(framing.focus(), worn.focus());
            assertEquals(List.of(), items(background));
            var shadow = shadow(background);
            assertEquals(AugmentingTableView.SHADOW_ROWS.length, shadow.size());
            assertEquals(TOP + AugmentingTableView.SHADOW_Y, shadow.getFirst().bounds().top(), "the same shadow as a tool's");
        });
        for (var item : List.of(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModItems.AWAKENED_SUPREMIUM_PICKAXE.get(), ModItems.AWAKENED_SUPREMIUM_BOW.get()))
            assertNull(AugmentingTableView.wornSlot(new ItemStack(item)), item.toString());
        assertNull(AugmentingTableView.wornSlot(new ItemStack(net.minecraft.world.item.Items.CARVED_PUMPKIN)), "worn, but with nothing to draw on a body");
        assertEquals(net.minecraft.world.entity.EquipmentSlot.HEAD, AugmentingTableView.wornSlot(new ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET)), "another mod's armor too");
        assertNull(AugmentingTableView.wornSlot(ItemStack.EMPTY));
    }

    @Test
    void eachArmorPieceIsCentredInTheShowcaseAndStaysInsideItAsItTurns() {
        // the reshaped Awakened Supremium helmet and chestplate with the horns and shoulder plates, leggings and boots, measured off their models
        var pieces = List.of(
                new Extent(net.minecraft.world.item.Items.DIAMOND_HELMET, net.minecraft.world.entity.EquipmentSlot.HEAD, (float) Math.hypot(5, 5) / 16, 23 / 16F, 33 / 16F),
                reach(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), net.minecraft.world.entity.EquipmentSlot.HEAD, helmetFaces(true)),
                reach(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get(), net.minecraft.world.entity.EquipmentSlot.CHEST, chestplateFaces(true)),
                reach(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get(), net.minecraft.world.entity.EquipmentSlot.LEGS, leggingsFaces()),
                reach(ModItems.AWAKENED_SUPREMIUM_BOOTS.get(), net.minecraft.world.entity.EquipmentSlot.FEET, bootsFaces()));
        // and the reshaped helmet without its horns, and chestplate without its shoulder plates
        TestConfig.with(ModConfigs.DETAILED_ARMOR_HORNS, false, () -> assertFits(reach(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), net.minecraft.world.entity.EquipmentSlot.HEAD, helmetFaces(false))));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_SHOULDER_PLATES, false, () -> assertFits(reach(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get(), net.minecraft.world.entity.EquipmentSlot.CHEST, chestplateFaces(false))));
        // and MA's helmet with the horns, which reach 14.25 px above the head's pivot and 7.84 px from its axis
        TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_HELMET, false, () -> assertFits(new Extent(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), net.minecraft.world.entity.EquipmentSlot.HEAD, 7.84F / 16, 23 / 16F, (24 + 14.25F) / 16)));
        // and MA's chestplate, its arms reaching 9 px out and 3 px forward
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertFits(new Extent(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get(), net.minecraft.world.entity.EquipmentSlot.CHEST, (float) Math.hypot(9, 3) / 16, 11 / 16F, 25 / 16F)));
        // and MA's leggings, their legs reaching 4.5 px out and 2.5 px forward, from 0.5 px below the feet to the waist
        TestConfig.with(ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS, false, () -> assertFits(new Extent(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get(), net.minecraft.world.entity.EquipmentSlot.LEGS, (float) Math.hypot(4.5, 2.5) / 16, -0.5F / 16, 16 / 16F)));
        // and MA's boots, their legs reaching 5 px out and 3 px forward, from 1 px below the feet
        TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_BOOTS, false, () -> assertFits(new Extent(ModItems.AWAKENED_SUPREMIUM_BOOTS.get(), net.minecraft.world.entity.EquipmentSlot.FEET, (float) Math.hypot(5, 3) / 16, -1 / 16F, 7 / 16F)));
        pieces.forEach(AugmentingTableViewTest::assertFits);
    }

    /** A piece's extent as worn, in blocks: how far it reaches from the upright axis it turns about, and its bottom and top. */
    private record Extent(Item item, net.minecraft.world.entity.EquipmentSlot slot, float radius, float bottom, float top) { }

    private static void assertFits(Extent extent) {
        float half = AugmentingTableView.SHOWCASE_SIZE / 2.0F;
        var piece = extent.item();
        var framing = AugmentingTableView.framing(new ItemStack(extent.item()), extent.slot());
        assertTrue(extent.radius() * framing.scale() <= half, piece + " fits across as it turns");
        assertTrue((framing.focus() - extent.bottom()) * framing.scale() <= half, piece + " fits below");
        assertTrue((extent.top() - framing.focus()) * framing.scale() <= half, piece + " fits above");
        assertEquals((extent.bottom() + extent.top()) / 2, framing.focus(), 0.07F, piece + " is centred");
        assertTrue((extent.top() - extent.bottom()) * framing.scale() >= half, piece + " fills at least half the showcase");
    }

    /** The extent of these faces, in the body's model space (pixels, +y down, the neck 24 px above the feet). */
    private static Extent reach(Item item, net.minecraft.world.entity.EquipmentSlot slot, List<org.joml.Vector3f[]> faces) {
        float radius = 0, bottom = Float.MAX_VALUE, top = -Float.MAX_VALUE;
        for (var face : faces)
            for (var v : face) {
                radius = Math.max(radius, (float) Math.hypot(v.x, v.z));
                bottom = Math.min(bottom, 24 - v.y);
                top = Math.max(top, 24 - v.y);
            }
        return new Extent(item, slot, radius / 16, bottom / 16, top / 16);
    }

    /** The reshaped helmet, with its horns or without, on the head standing upright. */
    private static List<org.joml.Vector3f[]> helmetFaces(boolean horns) {
        var faces = new ArrayList<>(ArmorPieceGeometry.faces(RingedHelmet.createLayer().bakeRoot()));
        if (horns)
            faces.addAll(ArmorPieceGeometry.faces(HelmetHorns.createLayer().bakeRoot()));
        return faces;
    }

    /** The reshaped chestplate, with the shoulder plates or without, on a body standing upright, its arms' joints at x -5 and 5, y 2. */
    private static List<org.joml.Vector3f[]> chestplateFaces(boolean plates) {
        var chestplate = ChainmailChestplate.createLayer().bakeRoot();
        var faces = new ArrayList<>(ArmorPieceGeometry.faces(chestplate.getChild(ChainmailChestplate.BODY)));
        faces.addAll(ArmorPieceGeometry.faces(chestplate.getChild(ChainmailChestplate.RIGHT_ARM), -5, 2, 0));
        faces.addAll(ArmorPieceGeometry.faces(chestplate.getChild(ChainmailChestplate.LEFT_ARM), 5, 2, 0));
        if (plates) {
            var shoulders = ShoulderPlates.createLayer().bakeRoot();
            faces.addAll(ArmorPieceGeometry.faces(shoulders.getChild(ShoulderPlates.RIGHT), -5, 2, 0));
            faces.addAll(ArmorPieceGeometry.faces(shoulders.getChild(ShoulderPlates.LEFT), 5, 2, 0));
        }
        return faces;
    }

    /** The reshaped leggings, with their waist, on a body standing upright, its legs' joints at x -1.9 and 1.9, y 12. */
    private static List<org.joml.Vector3f[]> leggingsFaces() {
        var leggings = PlatedLeggings.createLayer().bakeRoot();
        var faces = new ArrayList<>(ArmorPieceGeometry.faces(leggings.getChild(PlatedLeggings.WAIST)));
        faces.addAll(ArmorPieceGeometry.faces(leggings.getChild(PlatedLeggings.RIGHT_LEG), -1.9F, 12, 0));
        faces.addAll(ArmorPieceGeometry.faces(leggings.getChild(PlatedLeggings.LEFT_LEG), 1.9F, 12, 0));
        return faces;
    }

    /** The reshaped boots, on a body standing upright, its legs' joints at x -1.9 and 1.9, y 12. */
    private static List<org.joml.Vector3f[]> bootsFaces() {
        var boots = RingedBoots.createLayer().bakeRoot();
        var faces = new ArrayList<>(ArmorPieceGeometry.faces(boots.getChild(RingedBoots.RIGHT_BOOT), -1.9F, 12, 0));
        faces.addAll(ArmorPieceGeometry.faces(boots.getChild(RingedBoots.LEFT_BOOT), 1.9F, 12, 0));
        return faces;
    }

    @Test
    void theAwakenedSupremiumHelmetIsFramedForItsHornsAndReshapeOnlyWhenTheyShow() {
        var helmet = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        var plain = AugmentingTableView.framing(new ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET), net.minecraft.world.entity.EquipmentSlot.HEAD);
        var horned = AugmentingTableView.framing(helmet, net.minecraft.world.entity.EquipmentSlot.HEAD);
        assertNotEquals(plain, horned);
        TestConfig.with(ModConfigs.DETAILED_ARMOR_HORNS, false, () -> {
            var reshaped = AugmentingTableView.framing(helmet, net.minecraft.world.entity.EquipmentSlot.HEAD);
            assertNotEquals(plain, reshaped, "the reshaped helmet without horns");
            assertNotEquals(horned, reshaped);
        });
        TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_HELMET, false, () ->
                assertEquals(horned, AugmentingTableView.framing(helmet, net.minecraft.world.entity.EquipmentSlot.HEAD), "MA's helmet with horns"));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () ->
                assertEquals(plain, AugmentingTableView.framing(helmet, net.minecraft.world.entity.EquipmentSlot.HEAD), "as any helmet"));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_HORNS, false, () -> TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_HELMET, false, () ->
                assertEquals(plain, AugmentingTableView.framing(helmet, net.minecraft.world.entity.EquipmentSlot.HEAD), "as any helmet")));
        assertEquals(plain, AugmentingTableView.framing(new ItemStack(ModItems.SUPREMIUM_HELMET.get()), net.minecraft.world.entity.EquipmentSlot.HEAD));
    }

    @Test
    void theAwakenedSupremiumLeggingsAreFramedLargerOnlyWhenReshaped() {
        var leggings = new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
        var legs = net.minecraft.world.entity.EquipmentSlot.LEGS;
        var plain = AugmentingTableView.framing(new ItemStack(net.minecraft.world.item.Items.DIAMOND_LEGGINGS), legs);
        assertTrue(AugmentingTableView.framing(leggings, legs).scale() > plain.scale(), "they stop above the feet");
        TestConfig.with(ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS, false, () -> assertEquals(plain, AugmentingTableView.framing(leggings, legs), "MA's leggings"));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertEquals(plain, AugmentingTableView.framing(leggings, legs), "MA's leggings"));
        assertEquals(plain, AugmentingTableView.framing(new ItemStack(ModItems.SUPREMIUM_LEGGINGS.get()), legs));
    }

    @Test
    void theAwakenedSupremiumBootsAreFramedForTheirReshapeOnlyWhenReshaped() {
        var boots = new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOOTS.get());
        var feet = net.minecraft.world.entity.EquipmentSlot.FEET;
        var plain = AugmentingTableView.framing(new ItemStack(net.minecraft.world.item.Items.DIAMOND_BOOTS), feet);
        assertNotEquals(plain, AugmentingTableView.framing(boots, feet));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_BOOTS, false, () -> assertEquals(plain, AugmentingTableView.framing(boots, feet), "MA's boots"));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertEquals(plain, AugmentingTableView.framing(boots, feet), "MA's boots"));
        assertEquals(plain, AugmentingTableView.framing(new ItemStack(ModItems.SUPREMIUM_BOOTS.get()), feet));
    }

    @Test
    void theEquipmentTurnsOnceEverySpinPeriodAndOnlyWhenThere() {
        assertEquals(0, AugmentingTableView.spin(0), 1e-4);
        assertEquals(90, AugmentingTableView.spin(AugmentingTableView.SPIN_PERIOD / 4), 1e-4);
        assertEquals(270, AugmentingTableView.spin(AugmentingTableView.SPIN_PERIOD * 3 / 4), 1e-4);
        assertEquals(0, AugmentingTableView.spin(AugmentingTableView.SPIN_PERIOD), 1e-4);

        long quarter = AugmentingTableView.SPIN_PERIOD / 4;
        var sword = menu(new ItemStack(ModItems.INFERIUM_SWORD.get()));
        var spinning = spinning(background(sword, quarter));
        assertEquals(90, spinning.angle(), 1e-4);
        assertEquals(new ScreenRectangle(AugmentingTableView.SHOWCASE_X, AugmentingTableView.SHOWCASE_Y, 48, 48), spinning.bounds(), "it turns in place");
        var empty = menu(null);
        assertEquals(List.of(), background(empty, quarter).pictures());
        assertTrue(ghosts(background(empty, quarter)).stream().anyMatch(ghost -> ghost.top() == AugmentingTableView.SHOWCASE_Y && ghost.width() == AugmentingTableView.SHOWCASE_SIZE), "the ghost stays still");
    }

    @Test
    void labelsFramesAndTheShowcaseStayClearOfEachOtherAndInsideThePanel() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.MINING_FATIGUE_RESISTANCE, 0);
        AugmentUtils.addAugment(sword, ModAugments.BLINDNESS_RESISTANCE, 1);
        var menu = menu(sword);
        var boxes = new ArrayList<ScreenRectangle>();
        for (var text : labels(menu))
            boxes.add(text.bounds());
        for (int i = 0; i < AugmentingTableBlockEntity.SIZE; i++)
            boxes.add(new ScreenRectangle(menu.getSlot(i).x - 1, menu.getSlot(i).y - 1, 18, 18));
        boxes.add(new ScreenRectangle(AugmentingTableView.SHOWCASE_X, AugmentingTableView.SHOWCASE_Y, 48, 48));
        boxes.add(new ScreenRectangle(AugmentingTableView.SHOWCASE_X + 4, AugmentingTableView.SHADOW_Y, 40, AugmentingTableView.SHADOW_ROWS.length));
        var inventoryTop = new ScreenRectangle(7, AugmentingTableMenu.INVENTORY_Y - 1, 162, 1);

        var panel = new ScreenRectangle(4, 4, 168, AugmentingTableMenu.INVENTORY_Y - 5);
        for (var box : boxes)
            assertTrue(box.left() >= panel.left() && box.top() >= panel.top() && box.right() <= panel.right() && box.bottom() <= panel.bottom(), box + " outside the panel");
        boxes.add(inventoryTop);
        for (int i = 0; i < boxes.size(); i++)
            for (int j = i + 1; j < boxes.size(); j++)
                assertNull(boxes.get(i).intersection(boxes.get(j)), boxes.get(i) + " overlaps " + boxes.get(j));
    }

    @Test
    void theTableTakesEquipmentWithAugmentSlotsAndAugmentsOnly() {
        assertTrue(AugmentingTableBlockEntity.takesEquipment(ModItems.INFERIUM_PICKAXE.get()));
        assertTrue(AugmentingTableBlockEntity.takesEquipment(ModItems.INFERIUM_CHESTPLATE.get()));
        assertTrue(AugmentingTableBlockEntity.takesAugment(ModAugments.ATTACK_AOE_I.getItem()));
        assertTrue(!AugmentingTableBlockEntity.takesEquipment(net.minecraft.world.item.Items.DIAMOND_PICKAXE));
        assertTrue(!AugmentingTableBlockEntity.takesEquipment(ModAugments.ATTACK_AOE_I.getItem()));
        assertTrue(!AugmentingTableBlockEntity.takesAugment(com.blakebr0.mysticalagriculture.lib.ModCrops.FIRE.getEssenceItem()));
        assertTrue(!AugmentingTableBlockEntity.takesAugment(ModItems.INFERIUM_SWORD.get()));
    }

    @Test
    void aSlotNoAugmentCanUsefullyFillIsRedAndSaysWhyOnHover() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get()));
        var background = background(menu, 0);
        var labels = labels(menu);
        picture(menu, "augmenting_table_unfillable");

        assertFrames(background, menu, Frame.OPEN, Frame.OPEN, Frame.UNFILLABLE);
        assertLabels(labels.subList(4, labels.size()), List.of(
                List.of("Augment I", AugmentingTableView.LABEL_COLOR), List.of("Empty", AugmentingTableView.SUB_COLOR),
                List.of("Augment II", AugmentingTableView.LABEL_COLOR), List.of("None exist", AugmentingTableView.UNFILLABLE_COLOR)));
        assertEquals(List.of("No augment exists for this slot", "Its augments don't stack with each other,", "so only one does anything. It takes:",
                "  " + name(ModAugments.MINING_AOE_I), "  " + name(ModAugments.MINING_AOE_II), "  " + name(ModAugments.MINING_AOE_III),
                "  " + name(ModAugments.MINING_AOE_IV)), tooltip(menu, FIRST_AUGMENT + 1));
        assertEquals(List.of("Augments that can go here:", "  Mining AOE I, II, III, IV"), tooltip(menu, FIRST_AUGMENT), "a slot that can be filled lists what goes in");
        assertEquals(List.of(), tooltip(menu, EQUIPMENT));
        assertEquals(List.of(), TestGui.draw(gfx -> AugmentingTableView.extractTooltip(gfx, font(), menu, null, 0, 0)).tooltip());
    }

    @Test
    void anAugmentPutInMovesTheWarningToTheOtherSlotAndNamesWhatItClashesWith() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.MINING_AOE_III.getItem()));
        var background = background(menu, 0);
        picture(menu, "augmenting_table_unfillable_clash");

        assertFrames(background, menu, Frame.OPEN, Frame.UNFILLABLE, Frame.OPEN);
        assertEquals(List.of("No augment exists for this slot", "Its other augments don't stack with:", "  " + name(ModAugments.MINING_AOE_III)),
                tooltip(menu, FIRST_AUGMENT));
        assertEquals(List.of(), tooltip(menu, FIRST_AUGMENT + 1), "a filled slot");

        menu.getSlot(FIRST_AUGMENT + 1).set(ItemStack.EMPTY);
        assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.UNFILLABLE);
        menu.getSlot(EQUIPMENT).set(ItemStack.EMPTY);
        assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.LOCKED, Frame.LOCKED);
    }

    @Test
    void equipmentNoAugmentGoesOnOrAtTooLowATierIsRedInEverySlot() {
        var bow = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOW.get()));
        assertFrames(background(bow, 0), bow, Frame.OPEN, Frame.UNFILLABLE, Frame.UNFILLABLE);
        assertEquals(List.of("No augment exists for this slot", "No augment goes on this item."), tooltip(bow, FIRST_AUGMENT + 1));

        var sword = menu(new ItemStack(ModItems.INFERIUM_SWORD.get()));
        assertFrames(background(sword, 0), sword, Frame.OPEN, Frame.UNFILLABLE, Frame.LOCKED);
        assertEquals(List.of("No augment exists for this slot", "Its augments start at tier 3."), tooltip(sword, FIRST_AUGMENT));
    }

    @Test
    void theWarningCountsAugmentsTurnedOffInThePack() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get()));
        try {
            ModAugments.MINING_AOE_I.setEnabled(false);
            assertEquals("1 more is turned off in this pack.", tooltip(menu, FIRST_AUGMENT + 1).getLast());
            ModAugments.MINING_AOE_II.setEnabled(false);
            assertEquals("2 more are turned off in this pack.", tooltip(menu, FIRST_AUGMENT + 1).getLast());
        } finally {
            ModAugments.MINING_AOE_I.setEnabled(true);
            ModAugments.MINING_AOE_II.setEnabled(true);
        }
    }

    @Test
    void withTheWarningOrTheTableTurnedOffEverySlotIsPlain() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get()));
        for (var option : List.of(ModConfigs.AUGMENTING_TABLE_WARN_UNFILLABLE, ModConfigs.AUGMENTING_TABLE_ENABLED)) {
            TestConfig.with(option, false, () -> {
                assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.OPEN);
                assertEquals("Empty", TestGui.Drawn.string(labels(menu).getLast()));
                assertFalse(tooltip(menu, FIRST_AUGMENT + 1).contains("No augment exists for this slot"));
            });
        }
    }

    @Test
    void anAugmentThatDoesNothingSinceItDoesntStackIsAmberAndSaysWhyOnHover() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        picture(menu, "augmenting_table_non_stacking");

        assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.IDLE);
        var labels = labels(menu);
        assertLabels(labels.subList(4, labels.size()), List.of(
                List.of("Augment I", AugmentingTableView.LABEL_COLOR), List.of("Health Boost V", AugmentingTableView.augmentColor(ModAugments.HEALTH_BOOST_V)),
                List.of("Augment II", AugmentingTableView.NON_STACKING_COLOR), List.of("Health Boost V", AugmentingTableView.augmentColor(ModAugments.HEALTH_BOOST_V))));
        assertEquals(List.of("Doesn't stack with " + name(ModAugments.HEALTH_BOOST_V) + " in Augment I"),
                idleTooltip(menu, FIRST_AUGMENT + 1));
        assertEquals(List.of(), idleTooltip(menu, FIRST_AUGMENT), "the one that counts");
        assertEquals(List.of(), idleTooltip(menu, EQUIPMENT));
        assertEquals(List.of(), AugmentingTableView.idleTooltip(menu, (net.minecraft.world.inventory.Slot) null));
        assertTrue(AugmentingTableView.contrast(AugmentingTableView.NON_STACKING_COLOR, AugmentingTableView.BACKGROUND) >= AugmentingTableView.MIN_CONTRAST);
    }

    @Test
    void theLowerOfTwoIsTheOneThatDoesNothingWhereverItIs() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.HEALTH_BOOST_III.getItem()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));

        assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.IDLE, Frame.OPEN);
        assertEquals(List.of("Doesn't stack with " + name(ModAugments.HEALTH_BOOST_V) + " in Augment II", "Only the higher tier augment applies."),
                idleTooltip(menu, FIRST_AUGMENT));
        assertEquals(List.of(), idleTooltip(menu, FIRST_AUGMENT + 1));
    }

    @Test
    void aLowerStrengthDoesNothingWhicheverSlotItIsIn() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.STRENGTH_I.getItem()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.STRENGTH_III.getItem()));
        picture(menu, "augmenting_table_non_stacking_strength");

        assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.IDLE, Frame.OPEN);
        assertEquals(List.of("Doesn't stack with " + name(ModAugments.STRENGTH_III) + " in Augment II", "Only the higher tier augment applies."),
                idleTooltip(menu, FIRST_AUGMENT));
        assertEquals(List.of(), idleTooltip(menu, FIRST_AUGMENT + 1));
    }

    @Test
    void withoutHighestWinsAHigherStrengthInTheSecondSlotDoesNothingAndSaysToSwapThem() {
        TestConfig.with(ModConfigs.AUGMENT_HIGHEST_WINS, false, () -> {
            var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
            menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.STRENGTH_I.getItem()));
            menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.STRENGTH_III.getItem()));

            assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.IDLE);
            assertEquals(List.of("Doesn't stack with " + name(ModAugments.STRENGTH_I) + " in Augment I",
                    "Only the one in Augment I does anything, even if lower.", "Swap them to use this one."), idleTooltip(menu, FIRST_AUGMENT + 1));
        });
    }

    @Test
    void augmentsThatAddUpOrAreOfDifferentKindsAreNotWarnedAbout() {
        var leggings = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get()));
        leggings.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.SPEED_III.getItem()));
        leggings.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.SPEED_I.getItem()));
        assertFrames(background(leggings, 0), leggings, Frame.OPEN, Frame.OPEN, Frame.OPEN);

        var sword = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        sword.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.STRENGTH_III.getItem()));
        sword.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.ATTACK_AOE_III.getItem()));
        assertFrames(background(sword, 0), sword, Frame.OPEN, Frame.OPEN, Frame.OPEN);
        assertEquals(List.of(), idleTooltip(sword, FIRST_AUGMENT + 1));
    }

    @Test
    void takingOneOfThePairOutClearsTheWarning() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        menu.getSlot(FIRST_AUGMENT).set(ItemStack.EMPTY);

        assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.OPEN);
        assertEquals(List.of(), idleTooltip(menu, FIRST_AUGMENT + 1));
        assertEquals(AugmentingTableView.LABEL_COLOR, labels(menu).get(6).color);
    }

    @Test
    void withTheNonStackingWarningOrTheTableTurnedOffBothSlotsArePlain() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        for (var option : List.of(ModConfigs.AUGMENTING_TABLE_WARN_NON_STACKING, ModConfigs.AUGMENTING_TABLE_ENABLED)) {
            TestConfig.with(option, false, () -> {
                assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.OPEN);
                assertTrue(labels(menu).stream().noneMatch(text -> text.color == AugmentingTableView.NON_STACKING_COLOR));
                assertEquals(List.of(), idleTooltip(menu, FIRST_AUGMENT + 1));
            });
        }
        TestConfig.with(ModConfigs.AUGMENTING_TABLE_WARN_UNFILLABLE, false,
                () -> assertFrames(background(menu, 0), menu, Frame.OPEN, Frame.OPEN, Frame.IDLE));
    }

    @Test
    void hoveringAnEmptySlotListsWhatCanGoInItOneLinePerKind() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));

        var expected = List.of("Augments that can go here:", "  Strength I, II, III", "  Attack AOE I, II, III");
        assertEquals(expected, tooltip(menu, FIRST_AUGMENT));
        assertEquals(expected, tooltip(menu, FIRST_AUGMENT + 1));
        assertEquals(List.of("Strength I", "Strength II", "Strength III"), List.of(name(ModAugments.STRENGTH_I), name(ModAugments.STRENGTH_II), name(ModAugments.STRENGTH_III)), "MA's own names");
    }

    @Test
    void nextToAnAugmentOnlyThoseThatWouldDoSomethingAreListedAndTheRestCounted() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.STRENGTH_II.getItem()));

        assertEquals(List.of("Augments that can go here:", "  Attack AOE I, II, III", "  Strength III", "2 more fit but don't stack with those on."),
                tooltip(menu, FIRST_AUGMENT + 1));
        assertEquals(List.of(), tooltip(menu, FIRST_AUGMENT), "a filled slot shows the augment's own tooltip");

        var helmet = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
        helmet.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.NIGHT_VISION.getItem()));
        assertEquals("1 more fits but doesn't stack with those on.", tooltip(helmet, FIRST_AUGMENT + 1).getLast());
        assertFalse(tooltip(helmet, FIRST_AUGMENT + 1).contains("  " + name(ModAugments.NIGHT_VISION)));
    }

    @Test
    void withListAugmentsThatDoNothingOnTheyreListedUnderTheOthers() {
        TestConfig.with(ModConfigs.AUGMENTING_TABLE_LIST_IDLE_AUGMENTS, true, () -> {
            var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
            menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.STRENGTH_II.getItem()));
            assertEquals(List.of("Augments that can go here:", "  Attack AOE I, II, III", "  Strength III", "These fit but would do nothing:", "  Strength I, II"),
                    tooltip(menu, FIRST_AUGMENT + 1));

            var empty = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
            assertEquals(3, tooltip(empty, FIRST_AUGMENT).size(), "nothing to add when every one would work");
        });
    }

    @Test
    void theListCountsAugmentsTurnedOffInThePack() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        try {
            ModAugments.ATTACK_AOE_II.setEnabled(false);
            assertEquals(List.of("Augments that can go here:", "  Strength I, II, III", "  Attack AOE I, III", "1 more is turned off in this pack."), tooltip(menu, FIRST_AUGMENT));
            ModAugments.ATTACK_AOE_I.setEnabled(false);
            ModAugments.ATTACK_AOE_III.setEnabled(false);
            assertEquals(List.of("Augments that can go here:", "  Strength I, II, III", "3 more are turned off in this pack."), tooltip(menu, FIRST_AUGMENT));
        } finally {
            List.of(ModAugments.ATTACK_AOE_I, ModAugments.ATTACK_AOE_II, ModAugments.ATTACK_AOE_III).forEach(augment -> augment.setEnabled(true));
        }
    }

    @Test
    void aRedSlotKeepsItsWarningAndWithTheWarningOffSaysNoneWouldDoAnything() {
        var bow = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOW.get()));
        assertEquals("No augment exists for this slot", tooltip(bow, FIRST_AUGMENT).getFirst());
        TestConfig.with(ModConfigs.AUGMENTING_TABLE_WARN_UNFILLABLE, false,
                () -> assertEquals(List.of("Augments that can go here:", "  None that would do anything"), tooltip(bow, FIRST_AUGMENT)));

        var axe = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get()));
        axe.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.MINING_AOE_IV.getItem()));
        TestConfig.with(ModConfigs.AUGMENTING_TABLE_WARN_UNFILLABLE, false,
                () -> assertEquals(List.of("Augments that can go here:", "  None that would do anything", "4 more fit but don't stack with those on."), tooltip(axe, FIRST_AUGMENT + 1)));
    }

    @Test
    void theListIsOnlyForAnEmptySlotTheEquipmentHasWhileNothingIsCarried() {
        assertEquals(List.of(), tooltip(menu(null), FIRST_AUGMENT), "no equipment");

        var pickaxe = menu(new ItemStack(ModItems.SUPREMIUM_PICKAXE.get()));
        assertEquals(List.of("Augments that can go here:", "  Mining AOE I, II, III, IV"), tooltip(pickaxe, FIRST_AUGMENT));
        assertEquals(List.of(), tooltip(pickaxe, FIRST_AUGMENT + 1), "the padlocked slot");
        assertEquals(List.of(), AugmentingTableView.applicableTooltip(pickaxe, 1));
        assertEquals(List.of(), tooltip(pickaxe, EQUIPMENT));

        pickaxe.setCarried(new ItemStack(ModAugments.MINING_AOE_II.getItem()));
        assertEquals(List.of(), tooltip(pickaxe, FIRST_AUGMENT), "carrying an augment");
        pickaxe.setCarried(ItemStack.EMPTY);
        pickaxe.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.MINING_AOE_II.getItem()));
        assertEquals(List.of(), tooltip(pickaxe, FIRST_AUGMENT), "a filled slot");
        pickaxe.getSlot(FIRST_AUGMENT).set(ItemStack.EMPTY);
        assertEquals(2, tooltip(pickaxe, FIRST_AUGMENT).size(), "emptied again");
        pickaxe.getSlot(EQUIPMENT).set(ItemStack.EMPTY);
        assertEquals(List.of(), tooltip(pickaxe, FIRST_AUGMENT), "the equipment taken out");
    }

    @Test
    void withTheListOrTheTableTurnedOffAnEmptySlotHasNoTooltip() {
        var menu = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        for (var option : List.of(ModConfigs.AUGMENTING_TABLE_LIST_AUGMENTS, ModConfigs.AUGMENTING_TABLE_ENABLED))
            TestConfig.with(option, false, () -> assertEquals(List.of(), tooltip(menu, FIRST_AUGMENT)));
        TestConfig.with(ModConfigs.AUGMENTING_TABLE_LIST_AUGMENTS, false, () -> TestConfig.with(ModConfigs.AUGMENTING_TABLE_LIST_IDLE_AUGMENTS, true, () -> {
            assertFalse(ModConfigs.augmentingTableListsIdleAugments(), "needs listAugments");
            assertEquals(List.of(), tooltip(menu, FIRST_AUGMENT));
        }));
        var axe = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get()));
        TestConfig.with(ModConfigs.AUGMENTING_TABLE_LIST_AUGMENTS, false,
                () -> assertEquals("No augment exists for this slot", tooltip(axe, FIRST_AUGMENT + 1).getFirst(), "the red warning stays"));
    }

    @Test
    void onlyWholeWordsAllTheNamesStartWithAreShared() {
        assertEquals("Mining AOE ", AugmentingTableView.sharedWords(List.of("Mining AOE I", "Mining AOE II", "Mining AOE IV")));
        assertEquals("Health Boost ", AugmentingTableView.sharedWords(List.of("Health Boost I", "Health Boost II")));
        assertEquals("", AugmentingTableView.sharedWords(List.of("Absorption", "Absorption II")), "a name would be left with nothing");
        assertEquals("", AugmentingTableView.sharedWords(List.of("Strength I", "Swiftness I")), "no whole word");
        assertEquals("", AugmentingTableView.sharedWords(List.of("Flight")));
    }

    @Test
    void anAugmentAloneOfItsKindIsNamedInFull() {
        var lines = AugmentingTableView.byKind(List.of(ModAugments.NIGHT_VISION, ModAugments.FLIGHT, ModAugments.HEALTH_BOOST_V));
        assertEquals(List.of("  " + name(ModAugments.NIGHT_VISION), "  " + name(ModAugments.FLIGHT), "  " + name(ModAugments.HEALTH_BOOST_V)),
                lines.stream().map(Component::getString).toList());
    }

    @Test
    void tooltipsNameAugmentsInTheLinesOwnColour() {
        var sword = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        assertEquals(List.of(List.of("  Strength I, II, III", "none")), colours(AugmentingTableView.applicableTooltip(sword, 0).get(1)), "the list of what can go here");

        var pickaxe = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_PICKAXE.get()));
        var unfillable = AugmentingTableView.tooltip(pickaxe, 1);
        assertEquals(List.of(List.of("  ", "none"), List.of(name(ModAugments.MINING_AOE_I), "none")), colours(unfillable.get(unfillable.size() - 4)), "the red slot's list");
        assertEquals(List.of(List.of("  ", "none"), List.of(name(ModAugments.MINING_AOE_IV), "none")), colours(unfillable.getLast()));

        var helmet = menu(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
        helmet.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        helmet.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.HEALTH_BOOST_V.getItem()));
        var idle = colours(AugmentingTableView.idleTooltip(helmet, 1).getFirst());
        assertTrue(idle.contains(List.of(name(ModAugments.HEALTH_BOOST_V), ChatFormatting.GOLD.getColor())), "the amber slot's: " + idle);
        assertTrue(idle.stream().allMatch(part -> part.get(1).equals(ChatFormatting.GOLD.getColor())), "one colour: " + idle);
    }

    /** Each piece of a tooltip line, with its colour, or "none". */
    private static List<List<Object>> colours(Component line) {
        var parts = new ArrayList<List<Object>>();
        line.visit((style, text) -> {
            if (!text.isEmpty())
                parts.add(List.of(text, style.getColor() == null ? "none" : (Object) (style.getColor().getValue() & 0xFFFFFF)));
            return java.util.Optional.empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        return parts;
    }

    // --- helpers ---------------------------------------------------------------------------------------------------

    private static AugmentingTableMenu menu(@Nullable ItemStack equipment) {
        var menu = TestClient.menu(AugmentingTableMenu.class);
        if (equipment != null)
            menu.getSlot(EQUIPMENT).set(equipment);
        return menu;
    }

    private static List<String> tooltip(AugmentingTableMenu menu, int slot) {
        return TestGui.draw(gfx -> AugmentingTableView.extractTooltip(gfx, font(), menu, menu.getSlot(slot), 0, 0)).tooltip();
    }

    private static List<String> idleTooltip(AugmentingTableMenu menu, int slot) {
        return AugmentingTableView.idleTooltip(menu, menu.getSlot(slot)).stream().map(Component::getString).toList();
    }

    private static TestGui.Drawn background(AugmentingTableMenu menu, long millis) {
        return TestGui.draw(gfx -> AugmentingTableView.extractBackground(gfx, LEFT, TOP, menu, millis));
    }

    private static List<GuiTextRenderState> labels(AugmentingTableMenu menu) {
        return TestGui.draw(gfx -> AugmentingTableView.extractLabels(gfx, font(), Component.literal("Augmenting Table"),
                Component.literal("Inventory"), menu)).texts();
    }

    private static List<Integer> position(AugmentingTableMenu menu, int index) {
        return List.of(menu.getSlot(index).x, menu.getSlot(index).y);
    }

    private enum Frame { OPEN, LOCKED, UNFILLABLE, IDLE }

    /** Each table slot has the open or padlocked frame, in that order. */
    private static void assertFrames(TestGui.Drawn drawn, AugmentingTableMenu menu, boolean... open) {
        var frames = new Frame[open.length];
        for (int i = 0; i < open.length; i++)
            frames[i] = open[i] ? Frame.OPEN : Frame.LOCKED;
        assertFrames(drawn, menu, frames);
    }

    /** Each table slot has the given frame, in that order, and no other. */
    private static void assertFrames(TestGui.Drawn drawn, AugmentingTableMenu menu, Frame... frames) {
        var blits = drawn.blits();
        for (int i = 0; i < frames.length; i++) {
            var slot = menu.getSlot(i);
            for (var frame : Frame.values()) {
                int u = switch (frame) { case OPEN -> AugmentingTableView.OPEN_FRAME_U; case LOCKED -> AugmentingTableView.LOCKED_FRAME_U; case UNFILLABLE -> AugmentingTableView.UNFILLABLE_FRAME_U; case IDLE -> AugmentingTableView.NON_STACKING_FRAME_U; };
                int v = switch (frame) { case OPEN -> AugmentingTableView.OPEN_FRAME_V; case LOCKED -> AugmentingTableView.LOCKED_FRAME_V; case UNFILLABLE -> AugmentingTableView.UNFILLABLE_FRAME_V; case IDLE -> AugmentingTableView.NON_STACKING_FRAME_V; };
                boolean drawnHere = blits.stream().anyMatch(blit -> blit.x0() == slot.x - 1 && blit.y0() == slot.y - 1
                        && Math.round(blit.u0() * 256) == u && Math.round(blit.v0() * 256) == v);
                assertEquals(frame == frames[i], drawnHere, "slot " + i + " " + frame);
            }
        }
    }

    private static void assertCovered(TestGui.Drawn drawn, int x, int y, int size, int color) {
        assertTrue(drawn.fills().stream().anyMatch(fill -> fill.bounds().equals(new ScreenRectangle(LEFT + x, TOP + y, size, size)) && fill.col1() == color), "a cover at " + x + ", " + y);
    }

    private static void assertLabels(List<GuiTextRenderState> texts, List<List<Object>> expected) {
        assertEquals(expected.stream().map(List::getFirst).toList(), texts.stream().map(TestGui.Drawn::string).toList());
        for (int i = 0; i < expected.size(); i++)
            assertEquals(expected.get(i).get(1), texts.get(i).color, "the colour of " + expected.get(i).getFirst());
    }

    private static WornArmorRenderState worn(TestGui.Drawn drawn) {
        var pictures = drawn.pictures();
        assertEquals(1, pictures.size(), "one armor piece turns");
        return (WornArmorRenderState) pictures.getFirst();
    }

    private static SpinningItemRenderState spinning(TestGui.Drawn drawn) {
        var pictures = drawn.pictures();
        assertEquals(1, pictures.size(), "one item spins");
        return (SpinningItemRenderState) pictures.getFirst();
    }

    /** Where the grey ghost pickaxe is drawn, from the texture. */
    private static List<ScreenRectangle> ghosts(TestGui.Drawn drawn) {
        return drawn.blits().stream().filter(blit -> Math.round(blit.u0() * 256) == AugmentingTableView.GHOST_U && Math.round(blit.v0() * 256) == AugmentingTableView.GHOST_V)
                .map(BlitRenderState::bounds).toList();
    }

    private static List<Item> items(TestGui.Drawn drawn) {
        return drawn.items().stream().map(TestGui.Drawn::item).toList();
    }

    private static List<ColoredRectangleRenderState> shadow(TestGui.Drawn drawn) {
        return drawn.fills().stream().filter(fill -> fill.bounds().top() >= TOP + AugmentingTableView.SHADOW_Y && fill.bounds().height() == 1
                && fill.bounds().width() < 48).toList();
    }

    private static String name(Augment augment) {
        return augment.getDisplayName().getString();
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    // --- pictures --------------------------------------------------------------------------------------------------

    private static void picture(AugmentingTableMenu menu, String name) {
        var picture = new BufferedImage(AugmentingTableView.WIDTH, AugmentingTableView.HEIGHT, BufferedImage.TYPE_INT_ARGB);
        var drawn = background(menu, 0);
        var labels = labels(menu);
        for (var element : drawn.elements()) {
            if (element instanceof BlitRenderState blit && TestGui.Drawn.texture(blit).equals(AugmentingTableView.TEXTURE)) {
                var box = blit.bounds();
                int scale = box.width() / Math.round((blit.u1() - blit.u0()) * 256);
                copy(texture, Math.round(blit.u0() * 256), Math.round(blit.v0() * 256), box.width(), box.height(), picture, box.left(), box.top(), scale);
            } else if (element instanceof ColoredRectangleRenderState fill) {
                var box = fill.bounds();
                for (int x = box.left(); x < box.right(); x++)
                    for (int y = box.top(); y < box.bottom(); y++)
                        picture.setRGB(x, y, blend(picture.getRGB(x, y), fill.col1()));
            }
        }
        // the items are drawn before what covers them, so put each under the covers it's in again
        for (var item : drawn.items())
            sprite(picture, TestGui.Drawn.item(item), item.bounds(), drawn.fills());
        for (var turning : drawn.pictures()) {
            if (turning instanceof SpinningItemRenderState spinning)
                sprite(picture, spinning.stack().getItem(), spinning.bounds(), drawn.fills());
            else if (turning instanceof WornArmorRenderState worn)
                sprite(picture, worn.stack().getItem(), worn.bounds(), drawn.fills());
        }
        for (var text : labels) {
            var box = text.bounds();
            for (int x = box.left(); x < box.right(); x++)
                for (int y = box.top() + 2; y < box.bottom() - 2; y++)
                    picture.setRGB(x, y, text.color);
        }
        try {
            var folder = new File("build/test-screens");
            folder.mkdirs();
            ImageIO.write(picture, "png", new File(folder, name + ".png"));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void sprite(BufferedImage picture, Item item, ScreenRectangle box, List<ColoredRectangleRenderState> fills) {
        var id = BuiltInRegistries.ITEM.getKey(item);
        BufferedImage sprite = null;
        for (var folder : List.of("item/", "item/gear/", "item/augment/"))
            if (sprite == null)
                sprite = image("assets/" + id.getNamespace() + "/textures/" + folder + id.getPath() + ".png");
        if (sprite == null)
            return;
        int scale = box.width() / 16;
        for (int x = 0; x < box.width(); x++) {
            for (int y = 0; y < box.height(); y++) {
                int color = sprite.getRGB(x / scale, y / scale);
                if (ARGB.alpha(color) == 0)
                    continue;
                int px = box.left() + x, py = box.top() + y;
                for (var fill : fills)
                    if (fill.bounds().containsPoint(px, py) && fill.bounds().width() >= 16)
                        color = blend(color, fill.col1());
                picture.setRGB(px, py, color);
            }
        }
    }

    private static int blend(int under, int over) {
        float a = ARGB.alpha(over) / 255F;
        return ARGB.color(255, Math.round(ARGB.red(over) * a + ARGB.red(under) * (1 - a)), Math.round(ARGB.green(over) * a + ARGB.green(under) * (1 - a)),
                Math.round(ARGB.blue(over) * a + ARGB.blue(under) * (1 - a)));
    }

    private static void copy(BufferedImage from, int u, int v, int width, int height, BufferedImage to, int x, int y, int scale) {
        for (int i = 0; i < width; i++)
            for (int j = 0; j < height; j++) {
                int color = from.getRGB(u + i / scale, v + j / scale);
                if (ARGB.alpha(color) > 0)
                    to.setRGB(x + i, y + j, blend(to.getRGB(x + i, y + j), color));
            }
    }

    private static @Nullable BufferedImage image(String path) {
        try (var stream = AugmentingTableViewTest.class.getClassLoader().getResourceAsStream(path)) {
            return stream == null ? null : ImageIO.read(stream);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
