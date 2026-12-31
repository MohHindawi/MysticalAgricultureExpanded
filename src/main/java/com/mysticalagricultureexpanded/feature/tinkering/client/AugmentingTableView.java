package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.client.WornFraming;
import com.mysticalagricultureexpanded.feature.tinkering.ApplicableAugments;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentKind;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.tinkering.NonStackingAugments;
import com.mysticalagricultureexpanded.feature.tinkering.UnfillableAugmentSlots;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws the Augmenting Table's screen. On the left the equipment turns slowly over a shadow in its tier's colour:
 * armor as it looks worn, anything else in 3D, three times its size. On the right each slot is labelled with what goes
 * in it and what's there: the equipment's tier, or each augment's name in the colour of its tier. Augment slots the
 * equipment doesn't have show MA's padlock; with no equipment, a greyed-out pickaxe shows what goes in.
 */
public final class AugmentingTableView {
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/gui/augmenting_table.png");
    public static final int WIDTH = 176;
    public static final int HEIGHT = 193;

    static final int LABEL_COLOR = 0xFF404040;
    static final int SUB_COLOR = 0xFF505050;
    static final int LOCKED_COLOR = 0xFF8B8B8B;
    static final int UNFILLABLE_COLOR = 0xFF902020;
    static final int SEPARATOR_COLOR = 0xFFA0A0A0;
    /** MA's slot inside, see-through, over a ghost item to grey it out, as Cucumber does. */
    static final int GHOST_COVER = ARGB.color(0xAB, 0x8B8B8B);
    /** The screen's background, see-through, over the big ghost item. */
    static final int BIG_GHOST_COVER = ARGB.color(0xC0, 0xC6C6C6);
    /** The screen's light grey, and how much darker than it text must be to read well on it (WCAG's 4.5 to 1). */
    static final int BACKGROUND = 0xFFC6C6C6;
    static final double MIN_CONTRAST = 4.5;
    /** The heading of a slot whose augment does nothing, in the amber of its frame. */
    static final int NON_STACKING_COLOR = readable(0xFFC8963C);

    /** The padlocked and the open slot frame in the texture, 18 by 18. */
    static final int LOCKED_FRAME_U = 176;
    static final int LOCKED_FRAME_V = 0;
    static final int OPEN_FRAME_U = 176;
    static final int OPEN_FRAME_V = 18;
    /** The padlocked frame in red, for a slot no augment can usefully fill. */
    static final int UNFILLABLE_FRAME_U = 176;
    static final int UNFILLABLE_FRAME_V = 36;
    /** The open frame in amber, for a slot whose augment does nothing, since it doesn't stack with another on. */
    static final int NON_STACKING_FRAME_U = 176;
    static final int NON_STACKING_FRAME_V = 70;
    static final int FRAME = 18;
    /** The ghost: MA's Inferium Pickaxe in grey, so it shows no tier. */
    static final int GHOST_U = 176;
    static final int GHOST_V = 54;

    static final int TITLE_Y = 6;
    static final int INVENTORY_LABEL_X = 8;
    static final int INVENTORY_LABEL_Y = HEIGHT - 94;
    /** From a slot's item to its label, and from the label's title to the line under it. */
    static final int LABEL_GAP = 5;
    static final int SUB_DOWN = 8;
    /** The size the headings and the text under them are drawn at, a step smaller than the title. */
    static final float LABEL_SCALE = 0.75F;
    static final int LABEL_RIGHT = 168;
    /** How many lines the text under a heading may wrap onto, and how much smaller it gets each try while it still doesn't fit. */
    static final int SUB_LINES = 2;
    static final float SHRINK_STEP = 0.05F;
    /** The line between the equipment and its augments. */
    static final int SEPARATOR_Y = 41;

    /** The big equipment: its top left, size, and how long it takes to turn once. */
    static final int SHOWCASE_X = 16;
    static final int SHOWCASE_Y = 26;
    static final int SHOWCASE_SCALE = 3;
    static final int SHOWCASE_SIZE = 16 * SHOWCASE_SCALE;
    static final long SPIN_PERIOD = 6000L;
    /** The shadow under it: one width per row, centred under the item. */
    static final int SHADOW_Y = SHOWCASE_Y + SHOWCASE_SIZE + 6;
    static final int[] SHADOW_ROWS = { 20, 32, 38, 40, 38, 32, 20 };
    static final int SHADOW_ALPHA = 0x50;
    private static final String KEY = "gui.mysticalagricultureexpanded.augmenting_table.";

    private AugmentingTableView() { }

    /** The texture, each slot's frame, the big equipment and its shadow, and the ghosts while it's empty. */
    public static void extractBackground(GuiGraphicsExtractor gfx, int left, int top, AugmentingTableMenu menu, long millis) {
        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0, 0, WIDTH, HEIGHT, 256, 256);

        var idle = idle(menu);
        var unfillable = unfillable(menu);
        for (int i = 0; i < AugmentingTableBlockEntity.SIZE; i++) {
            var slot = menu.getSlot(i);
            int u = LOCKED_FRAME_U, v = LOCKED_FRAME_V;
            if (idle.containsKey(i - AugmentingTableBlockEntity.FIRST_AUGMENT)) {
                u = NON_STACKING_FRAME_U;
                v = NON_STACKING_FRAME_V;
            } else if (unfillable.containsKey(i - AugmentingTableBlockEntity.FIRST_AUGMENT)) {
                u = UNFILLABLE_FRAME_U;
                v = UNFILLABLE_FRAME_V;
            } else if (i == AugmentingTableBlockEntity.EQUIPMENT || slot.isActive()) {
                u = OPEN_FRAME_U;
                v = OPEN_FRAME_V;
            }
            gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + slot.x - 1, top + slot.y - 1, u, v, FRAME, FRAME, 256, 256);
        }

        int separatorX = left + AugmentingTableMenu.EQUIPMENT_X - 1;
        gfx.fill(separatorX, top + SEPARATOR_Y, left + LABEL_RIGHT, top + SEPARATOR_Y + 1, SEPARATOR_COLOR);

        var equipment = equipment(menu);
        if (equipment.isEmpty()) {
            var slot = menu.getSlot(AugmentingTableBlockEntity.EQUIPMENT);
            extractGhost(gfx, left + slot.x, top + slot.y, 1);
            gfx.fill(left + slot.x, top + slot.y, left + slot.x + 16, top + slot.y + 16, GHOST_COVER);
            extractGhost(gfx, left + SHOWCASE_X, top + SHOWCASE_Y, SHOWCASE_SCALE);
            gfx.fill(left + SHOWCASE_X, top + SHOWCASE_Y, left + SHOWCASE_X + SHOWCASE_SIZE, top + SHOWCASE_Y + SHOWCASE_SIZE, BIG_GHOST_COVER);
        } else {
            extractShadow(gfx, left, top + SHADOW_Y, tierColor(tier(equipment)));
            extractShowcase(gfx, left, top, equipment, spin(millis));
        }
    }

    /** The title, "Inventory", and each slot's label. */
    public static void extractLabels(GuiGraphicsExtractor gfx, Font font, Component title, Component inventory, AugmentingTableMenu menu) {
        gfx.text(font, title, (WIDTH - font.width(title)) / 2, TITLE_Y, LABEL_COLOR, false);
        gfx.text(font, inventory, INVENTORY_LABEL_X, INVENTORY_LABEL_Y, LABEL_COLOR, false);

        var equipment = equipment(menu);
        var equipmentSlot = menu.getSlot(AugmentingTableBlockEntity.EQUIPMENT);
        if (equipment.isEmpty())
            extractLabel(gfx, font, equipmentSlot, text("equipment"), LABEL_COLOR, text("add_equipment"), SUB_COLOR);
        else
            extractLabel(gfx, font, equipmentSlot, text("equipment"), LABEL_COLOR, text("tier", tier(equipment)), tierColor(tier(equipment)));

        var idle = idle(menu);
        var unfillable = unfillable(menu);
        for (int i = 0; i < AugmentingTableBlockEntity.AUGMENT_SLOTS; i++) {
            var slot = menu.getSlot(AugmentingTableBlockEntity.FIRST_AUGMENT + i);
            var heading = text("augment_" + (i + 1));
            var augment = equipment.isEmpty() ? null : AugmentUtils.getAugment(equipment, i);
            if (!slot.isActive())
                extractLabel(gfx, font, slot, heading, LOCKED_COLOR, text("locked"), LOCKED_COLOR);
            else if (unfillable.containsKey(i))
                extractLabel(gfx, font, slot, heading, LABEL_COLOR, text("none_exist"), UNFILLABLE_COLOR);
            else if (augment == null)
                extractLabel(gfx, font, slot, heading, LABEL_COLOR, text("empty"), SUB_COLOR);
            else
                extractLabel(gfx, font, slot, heading, idle.containsKey(i) ? NON_STACKING_COLOR : LABEL_COLOR, augment.getDisplayName().getString(), augmentColor(augment));
        }
    }

    /**
     * The tooltip of the hovered empty augment slot: why it can't be filled, if it can't be, or else, while the player
     * carries nothing, the augments that can go in it.
     */
    public static void extractTooltip(GuiGraphicsExtractor gfx, Font font, AugmentingTableMenu menu, @Nullable Slot hovered, int mouseX, int mouseY) {
        if (hovered == null || hovered.hasItem())
            return;
        int augment = menu.slots.indexOf(hovered) - AugmentingTableBlockEntity.FIRST_AUGMENT;
        if (augment < 0 || augment >= AugmentingTableBlockEntity.AUGMENT_SLOTS)
            return;
        var lines = tooltip(menu, augment);
        if (lines.isEmpty() && menu.getCarried().isEmpty())
            lines = applicableTooltip(menu, augment);
        if (!lines.isEmpty())
            gfx.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    /**
     * The augments that can go in augment slot {@code augment}, line by line: those that would do something there, one
     * line per kind, then those that would do nothing (listed or counted) and how many are turned off. Nothing if the
     * list is turned off, or the equipment hasn't the slot.
     */
    static List<Component> applicableTooltip(AugmentingTableMenu menu, int augment) {
        var equipment = equipment(menu);
        if (!ModConfigs.augmentingTableListsAugments() || !(equipment.getItem() instanceof ITinkerable tinkerable) || augment >= tinkerable.getAugmentSlots())
            return List.of();

        var fits = ApplicableAugments.find(equipment, augment, MysticalAgricultureAPI.getAugmentRegistry().getAugments());
        var lines = new ArrayList<Component>();
        lines.add(component("applicable"));
        if (fits.working().isEmpty())
            lines.add(component("applicable.none").withStyle(ChatFormatting.GRAY));
        lines.addAll(byKind(fits.working()));

        if (!fits.idle().isEmpty() && ModConfigs.augmentingTableListsIdleAugments()) {
            lines.add(component("applicable.idle").withStyle(ChatFormatting.GRAY));
            lines.addAll(byKind(fits.idle()));
        } else if (fits.idle().size() == 1) {
            lines.add(component("applicable.idle_one").withStyle(ChatFormatting.DARK_GRAY));
        } else if (fits.idle().size() > 1) {
            lines.add(component("applicable.idle_count", fits.idle().size()).withStyle(ChatFormatting.DARK_GRAY));
        }

        if (fits.turnedOff() == 1)
            lines.add(component("unfillable.turned_off_one").withStyle(ChatFormatting.DARK_GRAY));
        else if (fits.turnedOff() > 1)
            lines.add(component("unfillable.turned_off", fits.turnedOff()).withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /**
     * The augments, one indented line per {@link AugmentKind kind}, in the order the kinds first come: "Health Boost I,
     * II, III", each level in its tier's colour. A kind whose names share no first words, or an augment alone of its
     * kind, is named in full.
     */
    static List<Component> byKind(List<Augment> augments) {
        var kinds = new LinkedHashMap<Object, List<Augment>>();
        for (var augment : augments)
            kinds.computeIfAbsent(AugmentKind.of(augment).key(), key -> new ArrayList<>()).add(augment);

        var lines = new ArrayList<Component>();
        for (var kind : kinds.values()) {
            var names = kind.stream().map(augment -> augment.getDisplayName().getString()).toList();
            var shared = kind.size() > 1 ? sharedWords(names) : "";
            var line = Component.literal("  ");
            if (!shared.isEmpty())
                line.append(shared);
            for (int i = 0; i < kind.size(); i++) {
                if (i > 0)
                    line.append(", ");
                line.append(Component.literal(names.get(i).substring(shared.length())).withColor(tooltipColor(kind.get(i))));
            }
            lines.add(line);
        }
        return lines;
    }

    /** The whole words the names all start with, with the space after them, or nothing if they share no whole word. */
    static String sharedWords(List<String> names) {
        var first = names.getFirst();
        int common = first.length();
        for (var name : names) {
            int i = 0;
            while (i < common && i < name.length() && name.charAt(i) == first.charAt(i))
                i++;
            common = i;
        }
        int space = first.lastIndexOf(' ', common - 1);
        if (space < 0)
            return "";
        return first.substring(0, space + 1);
    }

    /** An augment's tier colour in a tooltip: its essence's as it is, since a tooltip is dark. */
    static int tooltipColor(Augment augment) {
        return ARGB.opaque(essenceColor(augment.getTier()));
    }

    /** Why augment slot {@code augment} can't be filled, line by line, or nothing if it can be. */
    static List<Component> tooltip(AugmentingTableMenu menu, int augment) {
        var why = unfillable(menu).get(augment);
        if (why == null)
            return List.of();

        var lines = new ArrayList<Component>();
        lines.add(component("unfillable").withStyle(ChatFormatting.RED));
        switch (why.reason()) {
            case NO_AUGMENT -> lines.add(component("unfillable.no_augment").withStyle(ChatFormatting.GRAY));
            case TIER_TOO_LOW -> lines.add(component("unfillable.tier_too_low", why.lowestTier()).withStyle(ChatFormatting.GRAY));
            case ONE_EACH -> {
                lines.add(component("unfillable.one_each").withStyle(ChatFormatting.GRAY));
                lines.add(component("unfillable.one_each_takes").withStyle(ChatFormatting.GRAY));
                why.augments().forEach(fit -> lines.add(augmentLine(fit)));
            }
            case CLASHES -> {
                lines.add(component("unfillable.clashes").withStyle(ChatFormatting.GRAY));
                why.augments().forEach(on -> lines.add(augmentLine(on)));
            }
        }
        if (why.turnedOff() == 1)
            lines.add(component("unfillable.turned_off_one").withStyle(ChatFormatting.DARK_GRAY));
        else if (why.turnedOff() > 1)
            lines.add(component("unfillable.turned_off", why.turnedOff()).withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /** Why the augment in the hovered slot does nothing, as lines to add to its tooltip, or nothing if it isn't one that does nothing. */
    public static List<Component> idleTooltip(AugmentingTableMenu menu, @Nullable Slot hovered) {
        int augment = hovered == null ? -1 : menu.slots.indexOf(hovered) - AugmentingTableBlockEntity.FIRST_AUGMENT;
        return augment < 0 || augment >= AugmentingTableBlockEntity.AUGMENT_SLOTS ? List.of() : idleTooltip(menu, augment);
    }

    /** Why the augment in augment slot {@code augment} does nothing, line by line, or nothing if it does something. */
    static List<Component> idleTooltip(AugmentingTableMenu menu, int augment) {
        var why = idle(menu).get(augment);
        if (why == null)
            return List.of();

        var counts = why.counts().getDisplayName().withColor(augmentColor(why.counts()));
        var slot = component("augment_" + (why.slot() + 1));
        var lines = new ArrayList<Component>();
        lines.add(component("idle", counts, slot).withStyle(ChatFormatting.GOLD));
        switch (why.reason()) {
            case SAME -> { } // the first line says it all
            case LOWER -> lines.add(component("idle.lower").withStyle(ChatFormatting.GRAY));
            case NOT_FIRST -> {
                lines.add(component("idle.not_first", slot).withStyle(ChatFormatting.GRAY));
                lines.add(component("idle.not_first_swap").withStyle(ChatFormatting.GRAY));
            }
        }
        return lines;
    }

    /** The equipment's augments that do nothing, since they don't stack with another on, by augment slot, if the screen warns about them. */
    static Map<Integer, NonStackingAugments.Idle> idle(AugmentingTableMenu menu) {
        var equipment = equipment(menu);
        if (equipment.isEmpty() || !ModConfigs.augmentingTableWarnsNonStacking())
            return Map.of();
        return NonStackingAugments.find(equipment);
    }

    /** The equipment's augment slots no augment can usefully fill, by augment slot, if the screen warns about them. */
    static Map<Integer, UnfillableAugmentSlots.Unfillable> unfillable(AugmentingTableMenu menu) {
        var equipment = equipment(menu);
        if (equipment.isEmpty() || !ModConfigs.augmentingTableWarnsUnfillableSlots())
            return Map.of();
        return UnfillableAugmentSlots.find(equipment, MysticalAgricultureAPI.getAugmentRegistry().getAugments());
    }

    private static Component augmentLine(Augment augment) {
        return Component.literal("  ").append(augment.getDisplayName().withColor(augmentColor(augment)));
    }

    /**
     * How {@code stack}, worn in {@code slot}, is framed: its middle in the middle, and as large as fits, unless a
     * feature that changes how it looks worn {@linkplain WornFraming#framed frames it}.
     */
    static WornFraming framing(ItemStack stack, EquipmentSlot slot) {
        return WornFraming.framed(stack, slot).orElseGet(() -> switch (slot) {
            case HEAD -> new WornFraming(1.75F, 52.0F);
            case CHEST -> new WornFraming(1.125F, 40.0F);
            case LEGS -> new WornFraming(0.5F, 44.0F);
            default -> new WornFraming(0.19F, 60.0F);
        });
    }

    /** The slot an armor piece is worn in, if it's one that shows on a body; nothing for anything else. */
    static @Nullable EquipmentSlot wornSlot(ItemStack stack) {
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR || equippable.assetId().isEmpty())
            return null;
        return equippable.slot();
    }

    /** How far the big equipment has turned at this time, in degrees. */
    static float spin(long millis) {
        return (float) (millis % SPIN_PERIOD) / SPIN_PERIOD * 360.0F;
    }

    /**
     * A tier's colour: its essence's, as MA colours Inferium to Supremium (grey for any other tier), darkened only as
     * far as it takes to read well on the screen.
     */
    static int tierColor(int tier) {
        return readable(essenceColor(tier));
    }

    static int essenceColor(int tier) {
        return switch (tier) {
            case 1 -> CropTier.ONE.getColor();
            case 2 -> CropTier.TWO.getColor();
            case 3 -> CropTier.THREE.getColor();
            case 4 -> CropTier.FOUR.getColor();
            case 5 -> CropTier.FIVE.getColor();
            default -> ChatFormatting.GRAY.getColor();
        };
    }

    /** The colour, darkened in steps of 1% until it has {@link #MIN_CONTRAST} against the background. */
    static int readable(int color) {
        for (int percent = 100; percent > 0; percent--) {
            int shade = ARGB.opaque(ARGB.scaleRGB(color, percent / 100.0F));
            if (contrast(shade, BACKGROUND) >= MIN_CONTRAST)
                return shade;
        }
        return ARGB.opaque(0);
    }

    /** WCAG's contrast ratio between two colours, from 1 (the same) to 21 (black on white). */
    static double contrast(int a, int b) {
        double lighter = Math.max(luminance(a), luminance(b)), darker = Math.min(luminance(a), luminance(b));
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double luminance(int color) {
        return 0.2126 * linear(ARGB.red(color)) + 0.7152 * linear(ARGB.green(color)) + 0.0722 * linear(ARGB.blue(color));
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    static int augmentColor(Augment augment) {
        return tierColor(augment.getTier());
    }

    /**
     * The text as the lines it's drawn in between {@code x} and the screen's right edge, and the scale they're drawn
     * at: {@link #LABEL_SCALE}, wrapped onto up to {@link #SUB_LINES} lines, and only made smaller still if it doesn't
     * fit in them. Never cut short.
     */
    record Wrapped(List<String> lines, float scale) { }

    static Wrapped wrap(Font font, String text, int x) {
        int width = LABEL_RIGHT - x;
        for (float scale = LABEL_SCALE; ; scale -= SHRINK_STEP) {
            int room = (int) (width / scale);
            var lines = font.getSplitter().splitLines(text, room, Style.EMPTY).stream().map(line -> line.getString().strip()).toList();
            if (lines.size() <= SUB_LINES || scale <= SHRINK_STEP)
                return new Wrapped(keepLastWordCompany(font, lines, room), scale);
        }
    }

    /** Moves a word down onto the last line if it's alone there, so "Health Boost I" wraps as "Health", "Boost I". */
    private static List<String> keepLastWordCompany(Font font, List<String> lines, int room) {
        if (lines.size() < 2 || lines.getLast().contains(" "))
            return lines;
        var before = lines.get(lines.size() - 2);
        int space = before.lastIndexOf(' ');
        if (space < 0)
            return lines;
        var last = before.substring(space + 1) + " " + lines.getLast();
        if (font.width(last) > room)
            return lines;
        var moved = new ArrayList<>(lines.subList(0, lines.size() - 2));
        moved.add(before.substring(0, space));
        moved.add(last);
        return moved;
    }

    private static void extractLabel(GuiGraphicsExtractor gfx, Font font, Slot slot, String title, int titleColor, String sub, int subColor) {
        int x = labelX(slot);
        var wrapped = wrap(font, sub, x);
        int y = labelY(font, slot, wrapped);
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y);
        gfx.pose().scale(LABEL_SCALE, LABEL_SCALE);
        gfx.text(font, title, 0, 0, titleColor, false);
        gfx.pose().popMatrix();
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y + SUB_DOWN);
        gfx.pose().scale(wrapped.scale(), wrapped.scale());
        for (int line = 0; line < wrapped.lines().size(); line++)
            gfx.text(font, wrapped.lines().get(line), 0, line * font.lineHeight, subColor, false);
        gfx.pose().popMatrix();
    }

    /** The top of a slot's label, its heading and the lines under it centred on the slot. */
    static int labelY(Font font, Slot slot, Wrapped wrapped) {
        float height = SUB_DOWN + wrapped.lines().size() * font.lineHeight * wrapped.scale();
        return slot.y + Math.round((16 - height) / 2);
    }

    static int labelX(Slot slot) {
        return slot.x + 16 + LABEL_GAP;
    }

    /** The big equipment, turning: armor as it looks worn, anything else as an item. */
    private static void extractShowcase(GuiGraphicsExtractor gfx, int left, int top, ItemStack stack, float angle) {
        var worn = wornSlot(stack);
        if (worn == null) {
            gfx.submitPictureInPictureRenderState(new SpinningItemRenderState(stack.copy(), angle, left + SHOWCASE_X, top + SHOWCASE_Y, SHOWCASE_SIZE, gfx.peekScissorStack()));
            return;
        }
        var framing = framing(stack, worn);
        var box = new ScreenRectangle(left + SHOWCASE_X, top + SHOWCASE_Y, SHOWCASE_SIZE, SHOWCASE_SIZE);
        gfx.submitPictureInPictureRenderState(new WornArmorRenderState(stack.copy(), worn, angle, framing.scale(), framing.focus(), box, gfx.peekScissorStack()));
    }

    private static void extractGhost(GuiGraphicsExtractor gfx, int x, int y, int scale) {
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y);
        gfx.pose().scale(scale, scale);
        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, GHOST_U, GHOST_V, 16, 16, 256, 256);
        gfx.pose().popMatrix();
    }

    /** The equipment's shadow, from {@code top} down. */
    private static void extractShadow(GuiGraphicsExtractor gfx, int left, int top, int color) {
        int center = left + SHOWCASE_X + SHOWCASE_SIZE / 2;
        int shadow = ARGB.color(SHADOW_ALPHA, color);
        for (int row = 0; row < SHADOW_ROWS.length; row++) {
            int half = SHADOW_ROWS[row] / 2;
            int y = top + row;
            gfx.fill(center - half, y, center + half, y + 1, shadow);
        }
    }

    private static ItemStack equipment(AugmentingTableMenu menu) {
        return menu.getSlot(AugmentingTableBlockEntity.EQUIPMENT).getItem();
    }

    private static int tier(ItemStack equipment) {
        return equipment.getItem() instanceof ITinkerable tinkerable ? tinkerable.getTinkerableTier() : 0;
    }

    private static String text(String key, Object... args) {
        return Component.translatable(KEY + key, args).getString();
    }

    private static MutableComponent component(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }
}
