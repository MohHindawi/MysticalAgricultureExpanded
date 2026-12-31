package com.mysticalagricultureexpanded.feature.machine.upgrade;

/**
 * How a machine turns its operation time and fuel usage into ticks and energy per operation. The machines differ in
 * small ways that matter once an upgrade brings the operation time down to a few ticks.
 */
public enum UpgradeTiming {
    /** Uses fuel every tick it runs and finishes once its progress reaches the operation time, at least a tick. */
    EACH_TICK(false, true, false),
    /**
     * Like {@link #EACH_TICK}, but per growth stage: Mystical Automation's Farmer takes the operation time for each
     * stage of the crop, plus one more to harvest it.
     */
    EACH_TICK_PER_STAGE(false, true, false),
    /**
     * Mystical Automation's Infuser: uses fuel for the operation time, then finishes on a tick of its own that uses
     * none.
     */
    EACH_TICK_THEN_FINISH(true, true, true),
    /** MA's Harvester: waits a tick past the operation time, then uses its fuel for the block it works on. */
    PER_OPERATION_AFTER_TIME(true, false, false),
    /** Mystical Automation's Fertilizer: uses its fuel for the block it works on once the operation time is up. */
    PER_OPERATION(false, false, false);

    private final boolean extraTick;
    private final boolean fuelEachTick;
    private final boolean freeLastTick;

    UpgradeTiming(boolean extraTick, boolean fuelEachTick, boolean freeLastTick) {
        this.extraTick = extraTick;
        this.fuelEachTick = fuelEachTick;
        this.freeLastTick = freeLastTick;
    }

    /** Whether the fuel usage is per tick rather than per operation. */
    public boolean usesFuelEachTick() {
        return this.fuelEachTick;
    }

    /** Whether the times are per growth stage rather than per operation. */
    public boolean isPerStage() {
        return this == EACH_TICK_PER_STAGE;
    }

    /** Ticks from one operation (or growth stage) to the next. */
    public int ticks(int operationTime) {
        return this.extraTick ? operationTime + 1 : Math.max(operationTime, 1);
    }

    /** The energy one operation (or growth stage) takes. */
    public long energy(int operationTime, int fuelUsage) {
        if (!this.fuelEachTick)
            return fuelUsage;

        return (long) fuelUsage * (this.freeLastTick ? operationTime : this.ticks(operationTime));
    }
}
