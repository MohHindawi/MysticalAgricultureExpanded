package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.util.Formatting;
import com.blakebr0.mysticalagriculture.api.machine.IMachineUpgrade;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.upgrade.UpgradeProfile;
import com.mysticalagricultureexpanded.lib.upgrade.UpgradeProfiles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * With {@code Machines.showUpgradeEffects}, while a machine's screen is open: machine upgrade tooltips (with Shift)
 * show what each stat comes to on that machine, worked out by its {@link UpgradeProfile}, and strike out the area
 * when it has none to grow; hovering the empty upgrade slot shows the machine's stats without an upgrade.
 */
public final class UpgradeTooltips {
    private static final String MA_TOOLTIP = "tooltip.mysticalagriculture.";
    private static final String SPEED_KEY = MA_TOOLTIP + "upgrade_speed";
    private static final String FUEL_USAGE_KEY = MA_TOOLTIP + "upgrade_fuel_rate";
    private static final String FUEL_CAPACITY_KEY = MA_TOOLTIP + "upgrade_fuel_capacity";
    private static final String AREA_KEY = MA_TOOLTIP + "upgrade_area";

    private static final String UPGRADE = "tooltip.mysticalagricultureexpanded.upgrade.";
    private static final String SLOT = "gui.mysticalagricultureexpanded.upgrade_slot.";
    /** Every machine's upgrade slot is the first slot of its menu. */
    private static final int UPGRADE_SLOT = 0;

    private UpgradeTooltips() { }

    /** Registers the handlers on the game event bus, unless the option is off. */
    public static void register(IEventBus bus) {
        if (ModConfigs.machinesShowUpgradeEffects())
            bus.register(new UpgradeTooltips());
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof IMachineUpgrade upgrade))
            return;

        var machine = MachineScreens.openMachine();
        var profile = machine == null ? null : UpgradeProfiles.of(machine);
        if (profile != null)
            explain(event.getToolTip(), profile, upgrade.getTier());
    }

    @SubscribeEvent
    public void onScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen))
            return;

        var slot = screen.getHoveredSlot();
        if (slot == null || slot.index != UPGRADE_SLOT || slot.hasItem() || !screen.getMenu().getCarried().isEmpty())
            return;

        var machine = MachineScreens.machineOf(screen);
        var profile = machine == null ? null : UpgradeProfiles.of(machine);
        if (profile != null) {
            event.getGuiGraphics().setTooltipForNextFrame(Minecraft.getInstance().font, baseStats(profile), Optional.empty(),
                    event.getMouseX(), event.getMouseY());
        }
    }

    /** Adds what MA's stat lines come to on this machine, or does nothing without them (Shift not held). */
    private static void explain(List<Component> lines, UpgradeProfile profile, MachineUpgradeTier tier) {
        boolean explained = false;

        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            var key = line.getContents() instanceof TranslatableContents translatable ? translatable.getKey() : null;
            if (key == null)
                continue;

            switch (key) {
                case SPEED_KEY -> lines.set(i, line.copy().append(speed(profile, tier)));
                case FUEL_USAGE_KEY -> {
                    lines.set(i, line.copy().append(fuelUsage(profile, tier)));
                    if (profile.timing().usesFuelEachTick())
                        lines.add(++i, energy(profile, tier));
                }
                case FUEL_CAPACITY_KEY -> lines.set(i, line.copy().append(change(UPGRADE + "fuel_capacity",
                        number(profile.fuelCapacity(null)), number(profile.fuelCapacity(tier)), tier)));
                case AREA_KEY -> lines.set(i, profile.usesArea() ? line.copy().append(area(profile, tier)) : struckOut(line));
                default -> {
                    continue;
                }
            }

            explained = true;
        }

        if (explained && profile.recipeDependentTime())
            lines.add(recipeTimeNote(profile));
    }

    private static Component speed(UpgradeProfile profile, MachineUpgradeTier tier) {
        var key = UPGRADE + (profile.timing().isPerStage() ? "stage_ticks" : "ticks");
        var before = number(profile.ticks(null));
        var after = colored(number(profile.ticks(tier)), tier);

        // MA's speed is 1 / the time multiplier; the machine's own rounding and timing can make it another
        var actual = roundToTenths(profile.speed(tier));
        if (actual == roundToTenths(1 / tier.getOperationTimeMultiplier()))
            return detail(key, before, after);

        return detail(key + "_actual", before, after, colored(number(actual), tier));
    }

    private static Component fuelUsage(UpgradeProfile profile, MachineUpgradeTier tier) {
        var key = UPGRADE + (profile.timing().usesFuelEachTick() ? "fuel_per_tick" : "fuel_per_operation");
        return change(key, number(profile.fuelUsage(null)), number(profile.fuelUsage(tier)), tier);
    }

    private static Component energy(UpgradeProfile profile, MachineUpgradeTier tier) {
        var key = UPGRADE + (profile.timing().isPerStage() ? "energy_per_stage" : "energy_per_operation");
        return Component.translatable(key, number(profile.energy(null)), colored(number(profile.energy(tier)), tier))
                .withStyle(ChatFormatting.GRAY);
    }

    private static Component area(UpgradeProfile profile, MachineUpgradeTier tier) {
        return change(UPGRADE + "area", square(profile.areaSide(null)), square(profile.areaSide(tier)), tier);
    }

    /** The line greyed and struck out, with a note that this machine doesn't use it. */
    private static Component struckOut(Component line) {
        var struck = Component.literal(line.getString()).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH);
        var note = Component.translatable(UPGRADE + "unused").withStyle(ChatFormatting.DARK_GRAY);
        return Component.empty().append(struck).append(" ").append(note);
    }

    /** What the slot shows while empty: the machine's stats without an upgrade. */
    private static List<Component> baseStats(UpgradeProfile profile) {
        var timing = profile.timing();
        var lines = new ArrayList<Component>();
        lines.add(Component.translatable(SLOT + "title"));
        lines.add(stat(SLOT + "base"));
        lines.add(stat(SLOT + (timing.isPerStage() ? "stage_time" : "operation_time"), number(profile.ticks(null))));
        lines.add(stat(SLOT + (timing.usesFuelEachTick() ? "fuel_per_tick" : "fuel_per_operation"), number(profile.fuelUsage(null))));

        if (timing.usesFuelEachTick())
            lines.add(stat(SLOT + (timing.isPerStage() ? "energy_per_stage" : "energy_per_operation"), number(profile.energy(null))));

        lines.add(stat(SLOT + "fuel_capacity", number(profile.fuelCapacity(null))));

        if (profile.usesArea())
            lines.add(stat(SLOT + "area", square(profile.areaSide(null))));

        if (profile.recipeDependentTime())
            lines.add(recipeTimeNote(profile));

        lines.add(Component.translatable(SLOT + "hint").withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    private static Component recipeTimeNote(UpgradeProfile profile) {
        return Component.translatable(UPGRADE + "recipe_time", number(profile.operationTime())).withStyle(ChatFormatting.DARK_GRAY);
    }

    /** A {@code (before → after)} detail, the value after in the tier's color. */
    private static Component change(String key, Component before, MutableComponent after, MachineUpgradeTier tier) {
        return detail(key, before, colored(after, tier));
    }

    private static Component detail(String key, Object... args) {
        return Component.literal(" ").append(Component.translatable(key, args)).withStyle(ChatFormatting.GRAY);
    }

    private static Component stat(String key, Object... args) {
        return Component.translatable(key, args).withStyle(ChatFormatting.GRAY);
    }

    private static MutableComponent number(Object value) {
        return Formatting.number(value).withStyle(ChatFormatting.WHITE);
    }

    private static Component colored(MutableComponent value, MachineUpgradeTier tier) {
        return value.withStyle(tier.getTextColor());
    }

    private static MutableComponent square(int side) {
        return Component.translatable(UPGRADE + "square", side, side).withStyle(ChatFormatting.WHITE);
    }

    private static double roundToTenths(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
