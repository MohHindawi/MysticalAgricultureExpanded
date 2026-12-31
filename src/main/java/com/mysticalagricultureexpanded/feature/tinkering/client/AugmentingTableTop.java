package com.mysticalagricultureexpanded.feature.tinkering.client;

import net.minecraft.core.Direction;

/**
 * Where the Augmenting Table lays its items on its green top, as its screen does: the equipment on the left and its
 * augments in a column on its right, Augment I further from the player than Augment II. Left, right and further are as
 * seen by the player who placed the table, who faced its {@code facing}. Each item lies flat, its top pointing away from
 * that player.
 */
public final class AugmentingTableTop {
    /** The height of the top, from the block's bottom. */
    static final double SURFACE_Y = 14 / 16.0;
    /** The green part of the top, from each side of the block. */
    static final double GREEN_FROM = 2 / 16.0;
    static final double GREEN_TO = 14 / 16.0;

    static final float EQUIPMENT_SCALE = 0.45F;
    static final float AUGMENT_SCALE = 0.2F;
    /** From the top's centre: positive is to the player's right, or away from the player. */
    private static final double EQUIPMENT_RIGHT = -0.08;
    private static final double AUGMENT_RIGHT = 0.26;
    private static final double AUGMENT_AWAY = 0.17;
    /** How far above the top a flat item's middle is, as a part of its size: half the 1/16 thickness, and a gap. */
    private static final double LIFT = 1 / 32.0 + 0.01;

    /** Where an item goes: its middle, in the block, the size of its side, and the turn around the vertical axis. */
    public record Placement(double x, double y, double z, float scale, float yRotation) { }

    private AugmentingTableTop() { }

    public static Placement equipment(Direction facing) {
        return place(facing, EQUIPMENT_RIGHT, 0, EQUIPMENT_SCALE);
    }

    /** Augment {@code augment} (0 or 1) of the equipment. */
    public static Placement augment(Direction facing, int augment) {
        return place(facing, AUGMENT_RIGHT, augment == 0 ? AUGMENT_AWAY : -AUGMENT_AWAY, AUGMENT_SCALE);
    }

    private static Placement place(Direction facing, double right, double away, float scale) {
        var rightward = facing.getClockWise();
        double x = 0.5 + rightward.getStepX() * right + facing.getStepX() * away;
        double z = 0.5 + rightward.getStepZ() * right + facing.getStepZ() * away;
        // Turned so the item's top, which lying flat points south, points the way the table faces
        return new Placement(x, SURFACE_Y + scale * LIFT, z, scale, -90F * facing.get2DDataValue());
    }
}
