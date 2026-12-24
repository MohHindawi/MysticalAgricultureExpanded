package com.mysticalagricultureexpanded.block;

import com.blakebr0.cucumber.block.BaseTileEntityBlock;
import com.blakebr0.cucumber.helper.BlockHelper;
import com.blakebr0.cucumber.iface.IHoverTextProvider;
import com.blakebr0.cucumber.util.FeatureFlag;
import com.blakebr0.mysticalagriculture.block.TinkeringTableBlock;
import com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity;
import com.mysticalagricultureexpanded.config.FeatureGated;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.config.ModFeatureFlags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Consumer;

/**
 * Puts augments on tools and armor and takes them off: MA's Tinkering Table without the elemental essence. Same shape,
 * strength and comparator output as MA's table. While {@code AugmentingTable.enabled} is off, a placed table doesn't
 * open, and keeps what's in it.
 */
public class AugmentingTableBlock extends BaseTileEntityBlock implements FeatureGated, IHoverTextProvider {
    public static final EnumProperty<Direction> FACING = TinkeringTableBlock.FACING;

    public AugmentingTableBlock(Identifier id) {
        super(id, SoundType.STONE, 10.0F, 12.0F, true);
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AugmentingTableBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TinkeringTableBlock.TABLE_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!ModConfigs.augmentingTableEnabled())
            return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AugmentingTableBlockEntity table)
            player.openMenu(table, pos);

        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return BlockHelper.getRedstoneSignalFromInventory(level.getBlockEntity(pos));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        if (!ModConfigs.augmentingTableEnabled())
            builder.accept(Component.translatable("tooltip.mysticalagricultureexpanded.disabled").withStyle(ChatFormatting.RED));
    }

    @Override
    public FeatureFlag getFeatureFlag() {
        return ModFeatureFlags.AUGMENTING_TABLE;
    }
}
