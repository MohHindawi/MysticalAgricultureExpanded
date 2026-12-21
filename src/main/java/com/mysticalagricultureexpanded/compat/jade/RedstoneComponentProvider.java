package com.mysticalagricultureexpanded.compat.jade;

import com.mysticalagricultureexpanded.lib.redstone.RedstoneMode;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneStatus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.config.IPluginConfig;

/**
 * Shows the machine's redstone mode and, in red, why redstone is stopping it, as the server said
 * ({@link RedstoneDataProvider}). Client only.
 */
enum RedstoneComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var data = accessor.getServerData();

        data.getString(RedstoneDataProvider.MODE_KEY).map(RedstoneMode::byName).ifPresent(mode ->
                tooltip.add(Component.translatable("jade.mysticalagricultureexpanded.redstone_mode", mode.displayName())));

        data.getString(RedstoneDataProvider.STATUS_KEY).map(RedstoneStatus::byName)
                .filter(status -> status != RedstoneStatus.ALLOWED)
                .ifPresent(status -> tooltip.add(status.displayName().copy().withStyle(ChatFormatting.RED)));
    }

    @Override
    public Identifier getUid() {
        return ModJadePlugin.REDSTONE;
    }
}
