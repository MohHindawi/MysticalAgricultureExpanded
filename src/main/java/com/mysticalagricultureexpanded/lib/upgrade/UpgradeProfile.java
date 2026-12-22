package com.mysticalagricultureexpanded.lib.upgrade;

import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import org.jspecify.annotations.Nullable;

/**
 * A machine's stats without an upgrade, and what an upgrade makes of them, worked out the way the machine itself does.
 *
 * @param operationTime        its operation time in ticks, per growth stage for the Farmer
 * @param fuelUsage            its fuel usage, per tick or per operation as {@code timing} says
 * @param fuelCapacity         how much energy it holds
 * @param baseRange            the range of its working area, or 0 if upgrades don't change one
 * @param recipeDependentTime  whether its operation time comes from the recipe (the Essence Furnace's), so the times
 *                             are for {@code operationTime}, a vanilla furnace's
 */
public record UpgradeProfile(UpgradeTiming timing, int operationTime, int fuelUsage, int fuelCapacity, int baseRange,
                             boolean recipeDependentTime) {
    public static UpgradeProfile of(UpgradeTiming timing, int operationTime, int fuelUsage, int fuelCapacity) {
        return new UpgradeProfile(timing, operationTime, fuelUsage, fuelCapacity, 0, false);
    }

    public static UpgradeProfile withArea(UpgradeTiming timing, int operationTime, int fuelUsage, int fuelCapacity, int baseRange) {
        return new UpgradeProfile(timing, operationTime, fuelUsage, fuelCapacity, baseRange, false);
    }

    public UpgradeProfile withRecipeDependentTime() {
        return new UpgradeProfile(this.timing, this.operationTime, this.fuelUsage, this.fuelCapacity, this.baseRange, true);
    }

    /** Whether the upgrade's added range does anything here. */
    public boolean usesArea() {
        return this.baseRange > 0;
    }

    /** Ticks from one operation (or growth stage) to the next, with this upgrade or none. */
    public int ticks(@Nullable MachineUpgradeTier tier) {
        return this.timing.ticks(this.operationTime(tier));
    }

    /** The fuel usage, per tick or per operation, with this upgrade or none. */
    public int fuelUsage(@Nullable MachineUpgradeTier tier) {
        return tier == null ? this.fuelUsage : tier.getFuelUsage(this.fuelUsage);
    }

    /** The energy one operation (or growth stage) takes, with this upgrade or none. */
    public long energy(@Nullable MachineUpgradeTier tier) {
        return this.timing.energy(this.operationTime(tier), this.fuelUsage(tier));
    }

    public int fuelCapacity(@Nullable MachineUpgradeTier tier) {
        return tier == null ? this.fuelCapacity : tier.getFuelCapacity(this.fuelCapacity);
    }

    /** The side of the square working area, with this upgrade or none. */
    public int areaSide(@Nullable MachineUpgradeTier tier) {
        var range = tier == null ? this.baseRange : this.baseRange + tier.getAddedRange();
        return 2 * range + 1;
    }

    /** How many times as fast this upgrade really makes it, which can differ from the speed the upgrade shows. */
    public double speed(MachineUpgradeTier tier) {
        return (double) this.ticks(null) / this.ticks(tier);
    }

    private int operationTime(@Nullable MachineUpgradeTier tier) {
        return tier == null ? this.operationTime : tier.getOperationTime(this.operationTime);
    }
}
