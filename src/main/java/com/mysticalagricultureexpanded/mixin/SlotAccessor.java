package com.mysticalagricultureexpanded.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Moves a slot, which vanilla keeps final; for {@code MachineScreenLayout}, on the client's copy of a menu only. */
@Mixin(Slot.class)
public interface SlotAccessor {
    @Mutable
    @Accessor("x")
    void mysticalagricultureexpanded$setX(int x);

    @Mutable
    @Accessor("y")
    void mysticalagricultureexpanded$setY(int y);
}
