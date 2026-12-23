package com.mysticalagricultureexpanded.testing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Block models for the client of {@link TestClient}: every block state's model has, on each face, a texture and an
 * overlay over it, named after the state and the face ({@link #face}, {@link #overlay}), so a test can tell which
 * face of which state was drawn.
 */
public final class TestModels {
    private static final List<BlockState> STATES = new ArrayList<>();
    private static int lookups;
    private static boolean installed;

    private TestModels() { }

    public static synchronized void install() {
        TestGui.install();
        if (installed)
            return;

        var manager = TestClient.allocate(ModelManager.class);
        TestClient.setField(ModelManager.class, manager, "blockStateModelSet", new BlockStateModelSet(Map.of(), null) {
            @Override
            public BlockStateModel get(BlockState state) {
                lookups++;
                return model(state);
            }
        });
        TestClient.setField(Minecraft.class, Minecraft.getInstance(), "modelManager", manager);
        installed = true;
    }

    /** The texture on this face of this state's model. */
    public static synchronized Identifier face(BlockState state, Direction direction) {
        return Identifier.fromNamespaceAndPath("test", "state_" + index(state) + "/" + direction.getSerializedName());
    }

    /** The overlay over it. */
    public static Identifier overlay(BlockState state, Direction direction) {
        return face(state, direction).withSuffix("_overlay");
    }

    /** How many times a model was looked up. */
    public static synchronized int lookups() {
        return lookups;
    }

    private static int index(BlockState state) {
        int index = STATES.indexOf(state);
        if (index >= 0)
            return index;
        STATES.add(state);
        return STATES.size() - 1;
    }

    private static BlockStateModel model(BlockState state) {
        BlockStateModelPart part = new BlockStateModelPart() {
            @Override
            public List<BakedQuad> getQuads(@Nullable Direction direction) {
                return direction == null ? List.of() : List.of(quad(face(state, direction), direction), quad(overlay(state, direction), direction));
            }

            @Override
            public boolean useAmbientOcclusion() {
                return true;
            }

            @Override
            public Material.Baked particleMaterial() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int materialFlags() {
                return 0;
            }
        };

        return new BlockStateModel() {
            @Override
            public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
                output.add(part);
            }

            @Override
            public Material.Baked particleMaterial() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int materialFlags() {
                return 0;
            }
        };
    }

    private static BakedQuad quad(Identifier sprite, Direction direction) {
        TextureAtlasSprite texture = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(sprite);
        var corner = new Vector3f();
        return new BakedQuad(corner, corner, corner, corner, 0, 0, 0, 0, direction,
                new BakedQuad.MaterialInfo(texture, ChunkSectionLayer.SOLID, null, -1, true, 0, true));
    }
}
