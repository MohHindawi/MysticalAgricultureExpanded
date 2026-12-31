package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.blakebr0.mysticalagriculture.lib.ModCrops;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTables;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlock;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity;
import com.mysticalagricultureexpanded.init.ModCreativeModeTabs;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** The Augmenting Table: what it takes, augments going on and off, breaking it, and the table turned off. */
public final class AugmentingTableTests {
    private static final BlockPos TABLE = new BlockPos(3, 1, 3);
    private static final BlockPos PLAYER = new BlockPos(1, 1, 1);
    private static final int EQUIPMENT = AugmentingTableBlockEntity.EQUIPMENT;
    private static final int FIRST_AUGMENT = AugmentingTableBlockEntity.FIRST_AUGMENT;
    /** The menu's first player inventory slot. */
    private static final int FIRST_PLAYER_SLOT = AugmentingTableBlockEntity.SIZE;

    private AugmentingTableTests() { }

    @ModGameTest
    public static void theEquipmentSlotTakesOnlyItemsWithAugmentSlots(GameTestHelper helper) {
        var slot = menu(helper).getSlot(EQUIPMENT);
        for (var item : new Item[] { ModItems.INFERIUM_SWORD.get(), ModItems.INFERIUM_PICKAXE.get(), ModItems.INFERIUM_HELMET.get(), ModItems.AWAKENED_SUPREMIUM_SWORD.get() })
            helper.assertTrue(slot.mayPlace(new ItemStack(item)), "the table doesn't take " + item);
        for (var item : new Item[] { Items.DIAMOND_PICKAXE, ModCrops.FIRE.getEssenceItem(), ModAugments.ATTACK_AOE_I.getItem(), Items.STONE })
            helper.assertFalse(slot.mayPlace(new ItemStack(item)), "the table takes " + item + " as its equipment");
        helper.succeed();
    }

    @ModGameTest
    public static void theAugmentSlotsTakeOnlyAugments(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(EQUIPMENT).set(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        var slot = menu.getSlot(FIRST_AUGMENT);

        helper.assertTrue(slot.mayPlace(new ItemStack(ModAugments.ATTACK_AOE_I.getItem())), "an augment slot doesn't take a sword augment");
        for (var item : new Item[] { ModCrops.FIRE.getEssenceItem(), ModItems.INFERIUM_SWORD.get(), Items.STONE })
            helper.assertFalse(slot.mayPlace(new ItemStack(item)), "an augment slot takes " + item);
        helper.succeed();
    }

    @ModGameTest
    public static void elementalEssenceCantBeShiftClickedIn(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(EQUIPMENT).set(new ItemStack(ModItems.INFERIUM_STAFF.get()));
        var from = menu.getSlot(FIRST_PLAYER_SLOT);
        from.set(new ItemStack(ModCrops.FIRE.getEssenceItem(), 4));

        menu.quickMoveStack(player(helper), FIRST_PLAYER_SLOT);
        Expect.equal(helper, from.getItem().getCount(), 4, "fire essence left in the inventory");
        helper.succeed();
    }

    @ModGameTest
    public static void anAugmentPutInGoesOnTheEquipmentAndComesOffWhenTakenOut(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(EQUIPMENT).set(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));

        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.ATTACK_AOE_I.getItem()));
        helper.assertTrue(AugmentUtils.getAugment(menu.getSlot(EQUIPMENT).getItem(), 0) == ModAugments.ATTACK_AOE_I, "the augment isn't on the sword");

        var player = player(helper);
        var taken = menu.quickMoveStack(player, FIRST_AUGMENT);
        helper.assertTrue(taken.is(ModAugments.ATTACK_AOE_I.getItem()), "the augment wasn't taken out");
        helper.assertTrue(AugmentUtils.getAugment(menu.getSlot(EQUIPMENT).getItem(), 0) == null, "the augment is still on the sword");
        helper.succeed();
    }

    @ModGameTest
    public static void takingTheEquipmentOutTakesItsAugmentsWithIt(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(EQUIPMENT).set(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.ATTACK_AOE_I.getItem()));

        var sword = menu.quickMoveStack(player(helper), EQUIPMENT);
        helper.assertTrue(AugmentUtils.getAugment(sword, 0) == ModAugments.ATTACK_AOE_I, "the sword lost its augment");
        helper.assertFalse(menu.getSlot(FIRST_AUGMENT).hasItem(), "the augment stayed in the table too");
        helper.succeed();
    }

    @ModGameTest
    public static void breakingTheTableDropsOnlyTheEquipmentWithItsAugments(GameTestHelper helper) {
        var table = place(helper, Direction.NORTH);
        var menu = new AugmentingTableMenu(0, player(helper).getInventory(), table.getInventory(), table.getBlockPos());
        menu.getSlot(EQUIPMENT).set(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        menu.getSlot(FIRST_AUGMENT).set(new ItemStack(ModAugments.ATTACK_AOE_I.getItem()));

        helper.destroyBlock(TABLE);
        var drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(TABLE)).inflate(2));
        var swords = drops.stream().filter(drop -> drop.getItem().is(ModItems.AWAKENED_SUPREMIUM_SWORD.get())).toList();
        Expect.equal(helper, swords.size(), 1, "swords dropped");
        helper.assertTrue(AugmentUtils.getAugment(swords.getFirst().getItem(), 0) == ModAugments.ATTACK_AOE_I, "the dropped sword lost its augment");
        helper.assertFalse(drops.stream().anyMatch(drop -> drop.getItem().is(ModAugments.ATTACK_AOE_I.getItem())), "the augment dropped too");
        helper.succeed();
    }

    @ModGameTest
    public static void theTableKeepsItsEquipmentThroughAReload(GameTestHelper helper) {
        var table = place(helper, Direction.EAST);
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.ATTACK_AOE_I, 1);
        table.getInventory().set(EQUIPMENT, ItemResource.of(sword), 1);

        var tag = table.saveWithFullMetadata(helper.getLevel().registryAccess());
        var loaded = (AugmentingTableBlockEntity) BlockEntity.loadStatic(table.getBlockPos(), table.getBlockState(), tag, helper.getLevel().registryAccess());
        helper.assertTrue(loaded != null, "the table didn't load");
        helper.assertTrue(AugmentUtils.getAugment(loaded.getEquipment(), 1) == ModAugments.ATTACK_AOE_I, "the sword or its augment wasn't kept");
        helper.succeed();
    }

    @ModGameTest
    public static void playersAreSentTheEquipmentAndItsAugmentsToShowOnTheTable(GameTestHelper helper) {
        var table = place(helper, Direction.SOUTH);
        var menu = new AugmentingTableMenu(0, player(helper).getInventory(), table.getInventory(), table.getBlockPos());
        menu.getSlot(EQUIPMENT).set(new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get()));
        menu.getSlot(FIRST_AUGMENT + 1).set(new ItemStack(ModAugments.ATTACK_AOE_I.getItem()));

        // What a client's table loads from what the server sends when the chunk loads or the table changes
        var registries = helper.getLevel().registryAccess();
        var client = new AugmentingTableBlockEntity(table.getBlockPos(), table.getBlockState());
        client.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, table.getUpdateTag(registries)));
        var stacks = client.getInventory().getStacks();
        helper.assertTrue(stacks.get(EQUIPMENT).is(ModItems.AWAKENED_SUPREMIUM_SWORD.get()), "the client's table has no sword");
        helper.assertTrue(stacks.get(FIRST_AUGMENT).isEmpty(), "the client's table has an augment in slot I");
        helper.assertTrue(stacks.get(FIRST_AUGMENT + 1).is(ModAugments.ATTACK_AOE_I.getItem()), "the client's table has no augment in slot II");
        helper.succeed();
    }

    @ModGameTest
    public static void theTableOpensFacingEveryWay(GameTestHelper helper) {
        var player = player(helper);
        for (var facing : Direction.Plane.HORIZONTAL) {
            place(helper, facing);
            helper.assertTrue(use(helper, player).consumesAction(), "the table facing " + facing + " didn't open");
            helper.assertTrue(player.containerMenu instanceof AugmentingTableMenu, "no menu open for the table facing " + facing);
            player.closeContainer();
        }
        helper.succeed();
    }

    @ModGameTest
    public static void theTableHasItsRecipeAndIsInTheCreativeTab(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(recipe()).isPresent(), "the Augmenting Table has no recipe");
        helper.assertTrue(creativeTabHasTable(helper), "the Augmenting Table isn't in the creative tab");
        helper.succeed();
    }

    @ModGameTest(config = "AugmentingTable.enabled=false")
    public static void aTurnedOffTableIsHiddenFromTheCreativeTab(GameTestHelper helper) {
        // Its recipe is gated too, but recipes load with the server, before this test turns the table off
        helper.assertFalse(creativeTabHasTable(helper), "the turned off table is in the creative tab");
        helper.succeed();
    }

    @ModGameTest(config = "AugmentingTable.enabled=false")
    public static void aTurnedOffTableDoesntOpenAndKeepsItsEquipment(GameTestHelper helper) {
        var table = place(helper, Direction.NORTH);
        table.getInventory().set(EQUIPMENT, ItemResource.of(new ItemStack(ModItems.INFERIUM_SWORD.get())), 1);
        var player = player(helper);

        helper.assertFalse(use(helper, player).consumesAction(), "the turned off table opened");
        helper.assertFalse(player.containerMenu instanceof AugmentingTableMenu, "a menu is open for the turned off table");
        helper.assertTrue(table.getEquipment().is(ModItems.INFERIUM_SWORD.get()), "the turned off table lost its sword");
        helper.succeed();
    }

    private static ServerPlayer player(GameTestHelper helper) {
        return TestPlayers.at(helper, PLAYER);
    }

    /** A server's menu over a new table inventory, not placed in the world. */
    private static AugmentingTableMenu menu(GameTestHelper helper) {
        return new AugmentingTableMenu(0, player(helper).getInventory(), AugmentingTableBlockEntity.createInventory((_, _) -> { }), helper.absolutePos(TABLE));
    }

    private static AugmentingTableBlockEntity place(GameTestHelper helper, Direction facing) {
        helper.setBlock(TABLE, AugmentingTables.BLOCK.get().defaultBlockState().setValue(AugmentingTableBlock.FACING, facing));
        var table = helper.getBlockEntity(TABLE, AugmentingTableBlockEntity.class);
        helper.assertTrue(table != null, "the table facing " + facing + " has no block entity");
        return table;
    }

    /** The player right-clicking the table's top with an empty hand. */
    private static InteractionResult use(GameTestHelper helper, ServerPlayer player) {
        var pos = helper.absolutePos(TABLE);
        var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
        return helper.getLevel().getBlockState(pos).useItemOn(ItemStack.EMPTY, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }

    private static ResourceKey<Recipe<?>> recipe() {
        return ResourceKey.create(Registries.RECIPE, MysticalAgricultureExpanded.resource("augmenting_table"));
    }

    private static boolean creativeTabHasTable(GameTestHelper helper) {
        var tab = ModCreativeModeTabs.CREATIVE_TAB.get();
        var level = helper.getLevel();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), true, level.registryAccess()));
        var table = AugmentingTables.BLOCK.get().asItem();
        return tab.getDisplayItems().stream().anyMatch(stack -> stack.is(table));
    }
}
