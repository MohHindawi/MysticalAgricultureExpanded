package com.mysticalagricultureexpanded.feature.armor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** What an armor piece layer submits for a state: each model part, with how and where it's drawn. */
final class ArmorPieceSubmits {
    static final int LIGHT = 0xF000F0;

    record Submit(int order, ModelPart part, RenderType type, int light, int overlay, int outline, Matrix4f pose) {
        /** Where the part's origin is drawn, in pixels. */
        Vector3f origin() {
            return this.pose.getTranslation(new Vector3f()).mul(16);
        }
    }

    private ArmorPieceSubmits() { }

    static <S extends HumanoidRenderState> List<Submit> of(RenderLayer<S, ?> layer, S state) {
        var submits = new ArrayList<Submit>();
        var loader = ArmorPieceSubmits.class.getClassLoader();
        var collector = (SubmitNodeCollector) Proxy.newProxyInstance(loader, new Class<?>[] { SubmitNodeCollector.class },
                (proxy, method, args) -> {
                    if (!method.getName().equals("order"))
                        throw new AssertionError("unexpected " + method);
                    int order = (int) args[0];
                    return Proxy.newProxyInstance(loader, new Class<?>[] { OrderedSubmitNodeCollector.class }, (p, m, a) -> {
                        if (!m.getName().equals("submitModelPart") || a.length != 11)
                            throw new AssertionError("unexpected " + m);
                        submits.add(new Submit(order, (ModelPart) a[0], (RenderType) a[2], (int) a[3], (int) a[4], (int) a[10],
                                new Matrix4f(((PoseStack) a[1]).last().pose())));
                        return null;
                    });
                });
        var pose = new PoseStack();
        layer.submit(pose, collector, LIGHT, state, 0, 0);
        assertTrue(pose.isEmpty(), "pose stack left as it was");
        return submits;
    }
}
