package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.machine.RecipeSyncTracker;
import com.mysticalagricultureexpanded.feature.machine.SpawnerAnimation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

/**
 * What the Soulium Spawner's client copy gets, and what it does with it. The client only uses the recipe: the mob
 * shown in the cage and in the screen, which it builds again from each update it gets. With
 * {@code Machines.skipUnusedClientSync}, the spawner tells when its recipe changed ({@link RecipeSyncTracker}) and its
 * updates hold only the recipe, as vanilla's spawner leaves out what its client doesn't draw. Its machine settings
 * (redstone mode, sides) reach the client through their own synced attachments. With
 * {@code Machines.pauseFarSpawnerAnimation}, the mob stops spinning and the particles stop while no player is near
 * ({@link SpawnerAnimation}).
 */
@Mixin(SouliumSpawnerTileEntity.class)
public abstract class SouliumSpawnerTileEntityMixin extends BaseInventoryTileEntity implements RecipeSyncTracker {
    /** MA's key for the recipe, which its {@code loadAdditional} reads. */
    @Unique
    private static final String MYSTICALAGRICULTUREEXPANDED$RECIPE_KEY = "recipe_id";

    @Shadow
    private @Nullable Identifier recipeId;
    @Shadow
    private double spin;
    @Shadow
    private double oSpin;

    /** Recipe the last update went out with. Starts null, so the first check after loading sends once. */
    @Unique
    private @Nullable Identifier mysticalagricultureexpanded$sentRecipeId;

    private SouliumSpawnerTileEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean mysticalagricultureexpanded$takeRecipeChange() {
        if (Objects.equals(this.recipeId, this.mysticalagricultureexpanded$sentRecipeId))
            return false;

        this.mysticalagricultureexpanded$sentRecipeId = this.recipeId;
        return true;
    }

    /** Sent with the chunk, and in each update: just the recipe, or nothing without one. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        if (!ModConfigs.machinesSkipUnusedClientSync())
            return super.getUpdateTag(registries);

        var tag = new CompoundTag();
        tag.storeNullable(MYSTICALAGRICULTUREEXPANDED$RECIPE_KEY, Identifier.CODEC, this.recipeId);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ModConfigs.machinesSkipUnusedClientSync() ? ClientboundBlockEntityDataPacket.create(this) : super.getUpdatePacket();
    }

    /** With no player near, the mob holds still (spin and its last value the same, so it doesn't jump) and no particles. */
    @Inject(method = "clientTick", at = @At("HEAD"), cancellable = true)
    private static void mysticalagricultureexpanded$pauseWhenFar(Level level, BlockPos pos, BlockState state, SouliumSpawnerTileEntity tile, CallbackInfo ci) {
        if (SpawnerAnimation.animates(level, pos))
            return;

        var spawner = (SouliumSpawnerTileEntityMixin) (Object) tile;
        spawner.oSpin = spawner.spin;
        ci.cancel();
    }
}
