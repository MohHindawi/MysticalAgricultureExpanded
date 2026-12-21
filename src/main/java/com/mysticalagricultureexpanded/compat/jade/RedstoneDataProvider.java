package com.mysticalagricultureexpanded.compat.jade;

import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.redstone.MachineRedstone;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneControl;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMachines;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneStatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Tells the client the machine's redstone mode (under full redstone control) and whether redstone is stopping it.
 * Decided on the server, which knows the real signal (a comparator's output, for one, is only stored there) and the
 * server's config.
 */
enum RedstoneDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    static final String MODE_KEY = "mysticalagricultureexpanded:redstone_mode";
    static final String STATUS_KEY = "mysticalagricultureexpanded:redstone_status";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!ModConfigs.machinesShowRedstoneInJade())
            return;

        var tile = accessor.getBlockEntity();
        var machine = RedstoneMachines.byTile(tile);

        if (machine == null)
            return;

        if (ModConfigs.redstoneControl() == RedstoneControl.FULL)
            data.putString(MODE_KEY, MachineRedstone.modeOf(tile).getSerializedName());

        var status = MachineRedstone.status(accessor.getLevel(), accessor.getPosition(), machine.ownControl());

        if (status != RedstoneStatus.ALLOWED)
            data.putString(STATUS_KEY, status.getSerializedName());
    }

    @Override
    public Identifier getUid() {
        return ModJadePlugin.REDSTONE;
    }
}
