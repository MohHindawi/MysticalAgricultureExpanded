package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Worn armor turns the same way as a spinning tool. */
class WornArmorRendererTest {
    @Test
    void armorTurnsTheSameWayAsATool() {
        for (float angle : new float[] { 0, 37, 90, 200 }) {
            float later = angle + 15;
            var tool = turnOf(item(angle), item(later));
            var armor = turnOf(stand(angle), stand(later));
            assertEquals(tool.x, armor.x, 1e-4, "at " + angle);
            assertEquals(tool.z, armor.z, 1e-4, "at " + angle);
        }
    }

    /** Where a point in front of the model moves to on the screen as it turns from one pose to the next. */
    private static Vector3f turnOf(Matrix4f from, Matrix4f to) {
        var front = new Vector3f(0, 0, 1);
        return to.mul(from.invert(new Matrix4f()), new Matrix4f()).transformPosition(front);
    }

    /** What {@link SpinningItemRenderer} applies to the item. */
    private static Matrix4f item(float angle) {
        return new Matrix4f().scale(1, -1, -1).rotate(Axis.YP.rotationDegrees(angle));
    }

    /** What {@link WornArmorRenderer} and the armor stand's renderer apply to the stand, up to its model. */
    private static Matrix4f stand(float angle) {
        return new Matrix4f().rotate(new Quaternionf().rotateZ((float) Math.PI))
                .rotate(Axis.YP.rotationDegrees(180.0F - WornArmorRenderer.bodyRot(angle)))
                .scale(-1, -1, 1);
    }
}
