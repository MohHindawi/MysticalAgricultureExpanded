package com.mysticalagricultureexpanded.compat.jade;

import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.MachineRedstone;
import com.mysticalagricultureexpanded.lib.RedstoneMachines;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Tells the client whether a redstone signal is pausing the machine. Decided on the server, which knows the real
 * signal (a comparator's output, for one, is only stored there) and the server's config.
 */
enum RedstoneDisabledDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    static final String KEY = "mysticalagricultureexpanded:redstone_disabled";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!ModConfigs.machinesShowRedstoneInJade())
            return;

        var machine = RedstoneMachines.byTile(accessor.getBlockEntity());

        if (machine != null && MachineRedstone.isPausedByRedstone(accessor.getLevel(), accessor.getPosition(), machine.ownControl()))
            data.putBoolean(KEY, true);
    }

    @Override
    public Identifier getUid() {
        return ModJadePlugin.REDSTONE_DISABLED;
    }
}
