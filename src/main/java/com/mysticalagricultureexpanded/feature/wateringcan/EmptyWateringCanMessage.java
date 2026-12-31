package com.mysticalagricultureexpanded.feature.wateringcan;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;

/**
 * The message an empty watering can gives when used. In MA, using an empty can does nothing and says nothing, on a
 * plant, a block or the air alike: on a block, its {@code useOn} passes to its {@code use}, which only fills it from
 * a water source. {@code BaseWateringCanItemMixin} and {@code EssenceWateringCanItemMixin} call {@link #afterUse}
 * after each {@code use}.
 */
public final class EmptyWateringCanMessage {
    public static final String KEY = "message.mysticalagricultureexpanded.watering_can_empty";

    private EmptyWateringCanMessage() { }

    /**
     * Says above the hotbar to fill the can first, if this use, on the server, didn't fill it and it's still empty.
     * A use that filled it succeeds, so passing means nothing happened.
     */
    public static void afterUse(Player player, ItemStack stack, InteractionResult result) {
        if (shows(player, stack, result))
            player.sendOverlayMessage(message(stack));
    }

    static boolean shows(Player player, ItemStack stack, InteractionResult result) {
        return ModConfigs.wateringCansShowEmptyMessage()
                && !player.level().isClientSide()
                && !(player instanceof FakePlayer)
                && result == InteractionResult.PASS
                && !BaseWateringCanItem.isFilled(stack);
    }

    public static Component message(ItemStack stack) {
        return Component.translatable(KEY, stack.getHoverName());
    }
}
