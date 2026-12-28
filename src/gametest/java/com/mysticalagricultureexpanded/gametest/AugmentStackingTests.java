package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.MysticalAgriculture;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.blakebr0.mysticalagriculture.tileentity.TinkeringTableTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Of two Strength or two Absorption augments, which one works: the higher, or with highestWins off, MA's first. */
public final class AugmentStackingTests {
    private static final BlockPos PLAYER = new BlockPos(1, 1, 1);

    private AugmentStackingTests() { }

    @ModGameTest
    public static void theHigherStrengthWorksInTheSecondSlot(GameTestHelper helper) {
        Expect.equal(helper, strength(ModAugments.STRENGTH_I, ModAugments.STRENGTH_III), 20.0, "Strength III's damage");
        Expect.equal(helper, strength(ModAugments.STRENGTH_III, ModAugments.STRENGTH_I), 20.0, "Strength III's damage, first");
        Expect.equal(helper, strength(ModAugments.STRENGTH_II), 10.0, "one Strength II's damage");
        helper.succeed();
    }

    @ModGameTest(config = "AugmentStacking.highestWins=false")
    public static void withoutHighestWinsTheFirstStrengthWorks(GameTestHelper helper) {
        Expect.equal(helper, strength(ModAugments.STRENGTH_I, ModAugments.STRENGTH_III), 5.0, "Strength I's damage");
        Expect.equal(helper, strength(ModAugments.STRENGTH_III, ModAugments.STRENGTH_I), 20.0, "Strength III's damage, first");
        helper.succeed();
    }

    @ModGameTest
    public static void theHigherStrengthWorksWhenPutOnInTheTinkeringTable(GameTestHelper helper) {
        Expect.equal(helper, tinkeringTableStrength(helper), 20.0, "Strength III's damage");
        helper.succeed();
    }

    @ModGameTest(config = "AugmentStacking.highestWins=false")
    public static void withoutHighestWinsTheTinkeringTablesFirstStrengthWorks(GameTestHelper helper) {
        Expect.equal(helper, tinkeringTableStrength(helper), 5.0, "Strength I's damage");
        helper.succeed();
    }

    @ModGameTest
    public static void theHigherAbsorptionWorksOnALaterArmorPiece(GameTestHelper helper) {
        Expect.equal(helper, absorption(helper), 4, "Absorption V's level");
        helper.succeed();
    }

    @ModGameTest(config = "AugmentStacking.highestWins=false")
    public static void withoutHighestWinsTheFirstAbsorptionWorks(GameTestHelper helper) {
        Expect.equal(helper, absorption(helper), 0, "Absorption I's level");
        helper.succeed();
    }

    /** The attack damage the Strength augments on an Awakened Supremium Sword add, in its slots in order. */
    private static double strength(Augment... augments) {
        return strengthOf(tinkered(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), augments));
    }

    private static double strengthOf(ItemStack sword) {
        var id = MysticalAgriculture.resource("strength_augment");
        return sword.getAttributeModifiers().modifiers().stream()
                .filter(entry -> entry.attribute().equals(Attributes.ATTACK_DAMAGE) && entry.modifier().id().equals(id))
                .mapToDouble(entry -> entry.modifier().amount())
                .sum();
    }

    /** Strength I then III put on an Awakened Supremium Sword in MA's Tinkering Table, and the damage they add. */
    private static double tinkeringTableStrength(GameTestHelper helper) {
        var player = TestPlayers.at(helper, PLAYER);
        var menu = new TinkeringTableContainer(0, player.getInventory(), TinkeringTableTileEntity.createInventoryHandler(), helper.absolutePos(PLAYER));
        menu.getSlot(0).set(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        menu.getSlot(1).set(new ItemStack(ModAugments.STRENGTH_I.getItem()));
        menu.getSlot(2).set(new ItemStack(ModAugments.STRENGTH_III.getItem()));
        menu.slotsChanged(menu.getSlot(0).container);
        var sword = menu.getSlot(0).getItem();
        Expect.equal(helper, AugmentUtils.getAugments(sword).size(), 2, "augments the table put on the sword");
        return strengthOf(sword);
    }

    /**
     * The Absorption level a player gets wearing a helmet with Absorption I and a chestplate with Absorption V, their
     * augments ticked in the order MA ticks armor: the helmet first.
     */
    private static int absorption(GameTestHelper helper) {
        ServerPlayer player = TestPlayers.at(helper, PLAYER);
        var helmet = tinkered(ModItems.SUPREMIUM_HELMET.get(), ModAugments.ABSORPTION_I);
        var chestplate = tinkered(ModItems.SUPREMIUM_CHESTPLATE.get(), ModAugments.ABSORPTION_V);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.setItemSlot(EquipmentSlot.CHEST, chestplate);
        // MA applies Absorption only 9600 ticks after it last did, and a new test world is younger than that.
        player.getPersistentData().putLong("MA_AbsorptionAugment", helper.getLevel().getGameTime() - 10_000L);

        ModAugments.ABSORPTION_I.onArmorTick(helmet, helper.getLevel(), player);
        ModAugments.ABSORPTION_V.onArmorTick(chestplate, helper.getLevel(), player);
        var effect = player.getEffect(MobEffects.ABSORPTION);
        helper.assertTrue(effect != null, "no Absorption");
        return effect.getAmplifier();
    }

    private static ItemStack tinkered(Item item, Augment... augments) {
        var stack = new ItemStack(item);
        for (int slot = 0; slot < augments.length; slot++)
            AugmentUtils.addAugment(stack, augments[slot], slot);
        return stack;
    }
}
