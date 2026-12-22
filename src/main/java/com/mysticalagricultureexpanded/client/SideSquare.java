package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.lib.sides.MachineSides;
import com.mysticalagricultureexpanded.lib.sides.RelativeSide;
import com.mysticalagricultureexpanded.lib.sides.SideMode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One side of a machine on its {@link SidesPanel}, in the panel's {@link SmallerScale}: a slot-like square showing that
 * side of the machine as it looks in the world, painted in its mode's color with the mode's letter once it has one.
 * Left-clicking picks the side's next mode, right-clicking its previous one.
 */
final class SideSquare extends ScaledWidget {
    /** What the squares show and change. */
    interface Sides {
        SideMode mode(RelativeSide side);

        void cycle(RelativeSide side, boolean back);
    }

    /** A slot's size, frame included. */
    static final int SIZE = 18;
    private static final int FACE_SIZE = 16;
    private static final int MODE_ALPHA = 0xC8;
    private static final int HOVER_COLOR = 0x80FFFFFF;
    private static final int FRAME_DARK = 0xFF373737;
    private static final int FRAME_LIGHT = 0xFFFFFFFF;
    private static final int FRAME_INSIDE = 0xFF8B8B8B;
    private static final int LETTER_COLOR = 0xFFFFFFFF;

    private static final Component HINT = Component.translatable("gui.mysticalagricultureexpanded.sides.hint")
            .withStyle(ChatFormatting.DARK_GRAY);

    private final BlockEntity tile;
    private final RelativeSide side;
    private final Sides sides;

    private @Nullable BlockState spriteState;
    private List<TextureAtlasSprite> sprites = List.of();

    SideSquare(SmallerScale scale, int x, int y, BlockEntity tile, RelativeSide side, Sides sides) {
        super(scale, x, y, SIZE, SIZE, side.displayName(MachineSides.facing(tile.getBlockState())));
        this.tile = tile;
        this.side = side;
        this.sides = sides;
    }

    @Override
    protected void extractScaled(GuiGraphicsExtractor gfx, int x, int y, int width, int height) {
        int faceX = x + 1;
        int faceY = y + 1;
        var mode = this.sides.mode(this.side);

        gfx.fill(x, y, x + SIZE - 1, y + SIZE - 1, FRAME_DARK);
        gfx.fill(x + 1, y + 1, x + SIZE, y + SIZE, FRAME_LIGHT);
        gfx.fill(faceX, faceY, faceX + FACE_SIZE, faceY + FACE_SIZE, FRAME_INSIDE);

        for (var sprite : this.sprites())
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, faceX, faceY, FACE_SIZE, FACE_SIZE);

        if (mode.color() != 0) {
            var color = mode.color();
            gfx.fill(faceX, faceY, faceX + FACE_SIZE, faceY + FACE_SIZE, ARGB.color(MODE_ALPHA, ARGB.red(color), ARGB.green(color), ARGB.blue(color)));
        }

        var font = Minecraft.getInstance().font;
        if (!mode.letter().isEmpty())
            gfx.centeredText(font, mode.letter(), faceX + FACE_SIZE / 2, faceY + (FACE_SIZE - font.lineHeight) / 2 + 1, LETTER_COLOR);

        if (this.isHoveredOrFocused())
            gfx.fill(faceX, faceY, faceX + FACE_SIZE, faceY + FACE_SIZE, HOVER_COLOR);
    }

    @Override
    protected void extractUnscaled(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        if (this.isHovered())
            gfx.setTooltipForNextFrame(Minecraft.getInstance().font, this.tooltip(this.sides.mode(this.side)), Optional.empty(), mouseX, mouseY);
    }


    @Override
    protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return buttonInfo.button() == 0 || buttonInfo.button() == 1;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.sides.cycle(this.side, event.button() == 1);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getMessage().copy().append(": ").append(this.sides.mode(this.side).displayName()));
        output.add(NarratedElementType.USAGE, HINT);
    }

    private List<Component> tooltip(SideMode mode) {
        var name = mode.color() == 0 ? mode.displayName().copy().withStyle(ChatFormatting.GRAY)
                : mode.displayName().copy().withColor(mode.color() & 0xFFFFFF);

        return List.of(
                this.side.displayName(MachineSides.facing(this.tile.getBlockState())).copy().append(": ").append(name),
                mode.description().copy().withStyle(ChatFormatting.GRAY),
                HINT
        );
    }

    /**
     * The textures of this side of the machine's model, bottom layer first; looked up again when its state changes (it
     * lights up, say).
     */
    private List<TextureAtlasSprite> sprites() {
        var state = this.tile.getBlockState();
        var level = Minecraft.getInstance().level;

        if (state != this.spriteState && level != null) {
            var direction = this.side.toDirection(MachineSides.facing(state));
            var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
            var parts = new ArrayList<BlockStateModelPart>();
            model.collectParts(level, this.tile.getBlockPos(), state, RandomSource.create(state.getSeed(this.tile.getBlockPos())), parts);

            this.sprites = parts.stream()
                    .flatMap(part -> part.getQuads(direction).stream())
                    .map(quad -> quad.materialInfo().sprite())
                    .toList();
            this.spriteState = state;
        }

        return this.sprites;
    }
}
