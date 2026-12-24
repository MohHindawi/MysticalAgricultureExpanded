package com.mysticalagricultureexpanded.lib.sides;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * What each slot of a machine's inventory is for, so a configured side knows which slots it reaches. A slot can have
 * more than one role: the Soul Extractor's jar slot takes empty jars and gives full ones.
 */
public final class MachineSlots {
    private static final int INPUT = 1;
    private static final int FUEL = 2;
    private static final int OUTPUT = 4;

    private final int[] roles;
    private final @Nullable Predicate<ItemStack> inputFilter;
    private final boolean spreadsInputs;
    private final boolean hasInputs;
    private final boolean hasFuel;
    private final boolean hasOutputs;

    private MachineSlots(int[] roles, @Nullable Predicate<ItemStack> inputFilter, boolean spreadsInputs) {
        this.roles = roles;
        this.inputFilter = inputFilter;
        this.spreadsInputs = spreadsInputs;
        this.hasInputs = this.any(INPUT);
        this.hasFuel = this.any(FUEL);
        this.hasOutputs = this.any(OUTPUT);
    }

    public static Builder builder(int size) {
        return new Builder(size);
    }

    public int size() {
        return this.roles.length;
    }

    public boolean isInput(int slot) {
        return this.has(slot, INPUT);
    }

    public boolean isFuel(int slot) {
        return this.has(slot, FUEL);
    }

    public boolean isOutput(int slot) {
        return this.has(slot, OUTPUT);
    }

    public boolean hasInputs() {
        return this.hasInputs;
    }

    public boolean hasFuel() {
        return this.hasFuel;
    }

    public boolean hasOutputs() {
        return this.hasOutputs;
    }

    /**
     * Whether an item may go into the input slots. Only machines whose own mod takes anything there (the Essence
     * Furnace takes items it can't smelt) get an extra check; the rest check for themselves.
     */
    public boolean acceptsInput(ItemStack stack) {
        return this.inputFilter == null || this.inputFilter.test(stack);
    }

    /**
     * Whether items going in should be spread over the input slots ({@link SpreadInputHandler}): machines whose recipes
     * can need the same item in several slots, one per slot.
     */
    public boolean spreadsInputs() {
        return this.spreadsInputs;
    }

    /** Whether the machine has anything for a side in this mode to do. */
    public boolean supports(SideMode mode) {
        return switch (mode) {
            case DEFAULT, NONE -> true;
            case INPUT -> this.hasInputs;
            case FUEL -> this.hasFuel;
            case OUTPUT -> this.hasOutputs;
            case INPUT_OUTPUT -> this.hasInputs && this.hasOutputs;
        };
    }

    private boolean has(int slot, int role) {
        return slot >= 0 && slot < this.roles.length && (this.roles[slot] & role) != 0;
    }

    private boolean any(int role) {
        return Arrays.stream(this.roles).anyMatch(roles -> (roles & role) != 0);
    }

    public static final class Builder {
        private final int[] roles;
        private @Nullable Predicate<ItemStack> inputFilter;
        private boolean spreadsInputs;

        private Builder(int size) {
            this.roles = new int[size];
        }

        public Builder input(int... slots) {
            return this.add(INPUT, slots);
        }

        public Builder inputs(int first, int last) {
            return this.add(INPUT, range(first, last));
        }

        public Builder fuel(int slot) {
            return this.add(FUEL, slot);
        }

        public Builder output(int... slots) {
            return this.add(OUTPUT, slots);
        }

        public Builder outputs(int first, int last) {
            return this.add(OUTPUT, range(first, last));
        }

        public Builder inputFilter(Predicate<ItemStack> filter) {
            this.inputFilter = filter;
            return this;
        }

        public Builder spreadInputs() {
            this.spreadsInputs = true;
            return this;
        }

        public MachineSlots build() {
            return new MachineSlots(this.roles.clone(), this.inputFilter, this.spreadsInputs);
        }

        private Builder add(int role, int... slots) {
            for (var slot : slots)
                this.roles[slot] |= role;

            return this;
        }

        private static int[] range(int first, int last) {
            var slots = new int[last - first + 1];
            Arrays.setAll(slots, i -> first + i);
            return slots;
        }
    }
}
