package com.mysticalagricultureexpanded.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Shows "Disabled by redstone" when the server said so ({@link RedstoneDisabledDataProvider}). Client only. */
enum RedstoneDisabledComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Component LINE = Component.translatable("jade.mysticalagricultureexpanded.redstone_disabled")
            .withStyle(ChatFormatting.RED);

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getServerData().getBooleanOr(RedstoneDisabledDataProvider.KEY, false))
            tooltip.add(LINE);
    }

    @Override
    public Identifier getUid() {
        return ModJadePlugin.REDSTONE_DISABLED;
    }
}
