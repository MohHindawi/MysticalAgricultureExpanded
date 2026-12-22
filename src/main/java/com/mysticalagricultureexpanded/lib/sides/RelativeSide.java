package com.mysticalagricultureexpanded.lib.sides;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/**
 * A side of a machine relative to the way it faces, so its configuration turns with it. Left and right are as seen
 * when standing in front of it.
 */
public enum RelativeSide implements StringRepresentable {
    FRONT("front"),
    BACK("back"),
    LEFT("left"),
    RIGHT("right"),
    TOP("top"),
    BOTTOM("bottom");

    public static final Codec<RelativeSide> CODEC = StringRepresentable.fromEnum(RelativeSide::values);

    private static final RelativeSide[] VALUES = values();

    private final String name;

    RelativeSide(String name) {
        this.name = name;
    }

    public static RelativeSide byIndex(int index) {
        return VALUES[index];
    }

    /** The side of a machine facing {@code facing} that looks toward {@code direction}. */
    public static RelativeSide of(Direction direction, Direction facing) {
        if (direction == Direction.UP)
            return TOP;
        if (direction == Direction.DOWN)
            return BOTTOM;
        if (direction == facing)
            return FRONT;
        if (direction == facing.getOpposite())
            return BACK;

        return direction == facing.getClockWise() ? LEFT : RIGHT;
    }

    /** The world direction this side looks toward on a machine facing {@code facing}. */
    public Direction toDirection(Direction facing) {
        return switch (this) {
            case FRONT -> facing;
            case BACK -> facing.getOpposite();
            case LEFT -> facing.getClockWise();
            case RIGHT -> facing.getCounterClockWise();
            case TOP -> Direction.UP;
            case BOTTOM -> Direction.DOWN;
        };
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /** The side's name, with the compass direction it looks toward for the four around the machine. */
    public Component displayName(Direction facing) {
        var name = Component.translatable("machine_side.mysticalagricultureexpanded." + this.name);
        if (this == TOP || this == BOTTOM)
            return name;

        var direction = Component.translatable("direction.mysticalagricultureexpanded." + this.toDirection(facing).getSerializedName());
        return Component.translatable("machine_side.mysticalagricultureexpanded.with_direction", name, direction);
    }
}
