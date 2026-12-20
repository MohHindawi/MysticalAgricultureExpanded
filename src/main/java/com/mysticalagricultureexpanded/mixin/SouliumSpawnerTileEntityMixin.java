package com.mysticalagricultureexpanded.mixin;

import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.lib.RecipeSyncTracker;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Objects;

/**
 * Lets the Soulium Spawner tell when its recipe changed, the only thing its client copy uses (the mob shown in the
 * cage and in its screen). Each update the client gets rebuilds those display mobs, so sending one every tick also
 * costs the client.
 */
@Mixin(SouliumSpawnerTileEntity.class)
public abstract class SouliumSpawnerTileEntityMixin implements RecipeSyncTracker {
    @Shadow
    private @Nullable Identifier recipeId;

    /** Recipe the last update went out with. Starts null, so the first check after loading sends once. */
    @Unique
    private @Nullable Identifier mysticalagricultureexpanded$sentRecipeId;

    @Override
    public boolean mysticalagricultureexpanded$takeRecipeChange() {
        if (Objects.equals(this.recipeId, this.mysticalagricultureexpanded$sentRecipeId))
            return false;

        this.mysticalagricultureexpanded$sentRecipeId = this.recipeId;
        return true;
    }
}
