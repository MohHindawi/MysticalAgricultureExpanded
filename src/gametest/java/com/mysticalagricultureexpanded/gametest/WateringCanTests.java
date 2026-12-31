package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.blakebr0.mysticalagriculture.init.ModDataComponentTypes;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.feature.wateringcan.WateringCanParticles;
import com.mysticalagricultureexpanded.feature.wateringcan.EmptyWateringCanMessage;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * MA's watering cans: the message an empty can gives, the sparkles on the plants a can ticks, and filled cans in the
 * upgrade recipes.
 */
public final class WateringCanTests {
    /** Where the player stands, looking at {@link #YOUNG_WHEAT}. */
    private static final BlockPos PLAYER = new BlockPos(3, 2, 0);
    /** The basic and Inferium cans reach one block around the one they point at, and 3 up and down. */
    private static final BlockPos YOUNG_WHEAT = new BlockPos(3, 2, 3);
    private static final BlockPos INFERIUM_CROP = new BlockPos(2, 2, 3);
    private static final BlockPos GROWN_WHEAT = new BlockPos(4, 2, 3);
    private static final BlockPos GRASS = new BlockPos(3, 1, 4);
    /** A plant that counts the random ticks it gets, to tell when the can has ticked the plants around it. */
    private static final BlockPos COUNTER = new BlockPos(4, 2, 4);
    private static final BlockPos WATER = new BlockPos(3, 1, 3);
    /** Uses of the can at most: it ticks the plants on a quarter of them. */
    private static final int MAX_USES = 400;

    private WateringCanTests() { }

    // --- the empty-can message --------------------------------------------------------------------------------------

    @ModGameTest
    public static void emptyCanInTheAirSaysToFillIt(GameTestHelper helper) {
        for (var can : List.of(ModItems.WATERING_CAN, ModItems.INFERIUM_WATERING_CAN)) {
            var player = holding(helper, new ItemStack(can.get()));
            lookUp(player);
            useInTheAir(player);
            expectMessages(helper, player, 1);
        }
        helper.succeed();
    }

    @ModGameTest
    public static void emptyEssenceCanCrouchingInTheAirSaysToFillIt(GameTestHelper helper) {
        var player = holding(helper, new ItemStack(ModItems.INFERIUM_WATERING_CAN.get()));
        player.setShiftKeyDown(true);
        lookUp(player);
        useInTheAir(player);
        expectMessages(helper, player, 1);
        helper.assertFalse(player.getMainHandItem().getOrDefault(ModDataComponentTypes.WATERING_CAN_ACTIVE, false), "an empty can turned on");
        helper.succeed();
    }

    @ModGameTest
    public static void emptyCanOnACropSaysToFillIt(GameTestHelper helper) {
        field(helper);
        for (var can : List.of(ModItems.WATERING_CAN, ModItems.INFERIUM_WATERING_CAN)) {
            var player = holding(helper, new ItemStack(can.get()));
            useOn(helper, player, YOUNG_WHEAT);
            expectMessages(helper, player, 1);
        }
        helper.succeed();
    }

    @ModGameTest
    public static void filledCanSaysNothing(GameTestHelper helper) {
        field(helper);
        for (var can : List.of(ModItems.WATERING_CAN, ModItems.INFERIUM_WATERING_CAN)) {
            var player = holding(helper, filled(can.get()));
            useOn(helper, player, YOUNG_WHEAT);
            lookUp(player);
            useInTheAir(player);
            expectMessages(helper, player, 0);
        }
        helper.succeed();
    }

    @ModGameTest
    public static void fillingACanSaysNothing(GameTestHelper helper) {
        helper.setBlock(WATER, Blocks.WATER);
        for (var can : List.of(ModItems.WATERING_CAN, ModItems.INFERIUM_WATERING_CAN)) {
            var player = holding(helper, new ItemStack(can.get()));
            lookAt(helper, player, WATER);
            useInTheAir(player);
            helper.assertTrue(BaseWateringCanItem.isFilled(player.getMainHandItem()), can.getId() + " wasn't filled");
            expectMessages(helper, player, 0);
        }
        helper.succeed();
    }

    @ModGameTest(config = "WateringCans.emptyCanMessage=false")
    public static void noMessageWhenItsOff(GameTestHelper helper) {
        expectNoMessage(helper);
    }

    @ModGameTest(config = "WateringCans.enabled=false")
    public static void noMessageWhenWateringCanChangesAreOff(GameTestHelper helper) {
        expectNoMessage(helper);
    }

    private static void expectNoMessage(GameTestHelper helper) {
        field(helper);
        for (var can : List.of(ModItems.WATERING_CAN, ModItems.INFERIUM_WATERING_CAN)) {
            var player = holding(helper, new ItemStack(can.get()));
            useOn(helper, player, YOUNG_WHEAT);
            lookUp(player);
            useInTheAir(player);
            expectMessages(helper, player, 0);
        }
        helper.succeed();
    }

    // --- the sparkles -----------------------------------------------------------------------------------------------

    @ModGameTest
    public static void sparklesOnTheGrowingPlantsTheCanTicks(GameTestHelper helper) {
        field(helper);
        var player = holding(helper, filled(ModItems.WATERING_CAN.get()));
        var sparkles = water(helper, player);
        Expect.equal(helper, sparkles.plants, absolute(helper, YOUNG_WHEAT, INFERIUM_CROP, COUNTER), "plants with sparkles");
        Expect.equal(helper, sparkles.counts, Set.of(2), "sparkles per plant");
        helper.succeed();
    }

    @ModGameTest
    public static void sparklesInAutoMode(GameTestHelper helper) {
        field(helper);
        var can = filled(ModItems.INFERIUM_WATERING_CAN.get());
        can.set(ModDataComponentTypes.WATERING_CAN_ACTIVE, true);
        var player = holding(helper, can);
        lookAtBottom(helper, player, YOUNG_WHEAT);
        var sparkles = sparkles(helper, player, () -> can.getItem().inventoryTick(can, helper.getLevel(), player, EquipmentSlot.MAINHAND));
        Expect.equal(helper, sparkles.plants, absolute(helper, YOUNG_WHEAT, INFERIUM_CROP, COUNTER), "plants with sparkles");
        helper.succeed();
    }

    @ModGameTest(config = {"WateringCans.particlesOnlyOnGrowingPlants=false", "WateringCans.particlesPerPlant=5"})
    public static void sparklesOnEveryBlockTheCanTicks(GameTestHelper helper) {
        field(helper);
        var player = holding(helper, filled(ModItems.WATERING_CAN.get()));
        var sparkles = water(helper, player);
        Expect.equal(helper, sparkles.plants, absolute(helper, YOUNG_WHEAT, INFERIUM_CROP, COUNTER, GROWN_WHEAT, GRASS), "blocks with sparkles");
        Expect.equal(helper, sparkles.counts, Set.of(5), "sparkles per block");
        helper.succeed();
    }

    @ModGameTest(config = "WateringCans.growthParticles=false")
    public static void noSparklesWhenTheyreOff(GameTestHelper helper) {
        expectNoSparkles(helper);
    }

    @ModGameTest(config = "WateringCans.enabled=false")
    public static void noSparklesWhenWateringCanChangesAreOff(GameTestHelper helper) {
        expectNoSparkles(helper);
    }

    private static void expectNoSparkles(GameTestHelper helper) {
        field(helper);
        var player = holding(helper, filled(ModItems.WATERING_CAN.get()));
        Expect.equal(helper, water(helper, player).plants, Set.<BlockPos>of(), "plants with sparkles");
        helper.succeed();
    }

    // --- recipes ----------------------------------------------------------------------------------------------------

    @ModGameTest
    public static void filledCansStayFilledThroughEveryUpgrade(GameTestHelper helper) {
        var upgrades = List.of(
                List.of(ModItems.WATERING_CAN.get(), ModItems.INFERIUM_INGOT.get(), ModItems.INFERIUM_WATERING_CAN.get()),
                List.of(ModItems.INFERIUM_WATERING_CAN.get(), ModItems.PRUDENTIUM_INGOT.get(), ModItems.PRUDENTIUM_WATERING_CAN.get()),
                List.of(ModItems.PRUDENTIUM_WATERING_CAN.get(), ModItems.TERTIUM_INGOT.get(), ModItems.TERTIUM_WATERING_CAN.get()),
                List.of(ModItems.TERTIUM_WATERING_CAN.get(), ModItems.IMPERIUM_INGOT.get(), ModItems.IMPERIUM_WATERING_CAN.get()),
                List.of(ModItems.IMPERIUM_WATERING_CAN.get(), ModItems.SUPREMIUM_INGOT.get(), ModItems.SUPREMIUM_WATERING_CAN.get()));
        for (var upgrade : upgrades) {
            var fertilizer = new ItemStack(ModItems.MYSTICAL_FERTILIZER.get());
            var ingot = new ItemStack(upgrade.get(1));
            var input = CraftingInput.of(3, 3, List.of(
                    fertilizer, ingot, fertilizer,
                    ingot, filled(upgrade.get(0)), ingot,
                    fertilizer, ingot, fertilizer));
            var recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
            helper.assertTrue(recipe.isPresent(), "no recipe takes a filled " + name(upgrade.get(0)));
            expectFilled(helper, recipe.get().value().assemble(input), upgrade.get(2));
        }

        var awakening = helper.getLevel().recipeAccess()
                .byKey(ResourceKey.create(Registries.RECIPE, Identifier.parse("mysticalagriculture:gear/awakened_supremium_watering_can")))
                .orElseThrow();
        var ingot = new ItemStack(ModItems.AWAKENED_SUPREMIUM_INGOT.get());
        var input = CraftingInput.of(3, 3, List.of(
                filled(ModItems.SUPREMIUM_WATERING_CAN.get()),
                essence("air"), ingot,
                essence("earth"), ingot,
                essence("water"), ingot,
                essence("fire"), ingot));
        @SuppressWarnings("unchecked")
        var recipe = (Recipe<CraftingInput>) awakening.value();
        helper.assertTrue(recipe.matches(input, helper.getLevel()), "the Awakening Altar doesn't take a filled Supremium can");
        expectFilled(helper, recipe.assemble(input), ModItems.AWAKENED_SUPREMIUM_WATERING_CAN.get());
        helper.succeed();
    }

    private static ItemStack essence(String element) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("mysticalagriculture:" + element + "_essence")), 40);
    }

    private static void expectFilled(GameTestHelper helper, ItemStack result, Item expected) {
        Expect.equal(helper, result.getItem(), expected, "crafted");
        helper.assertTrue(BaseWateringCanItem.isFilled(result), name(expected) + " came out empty");
    }

    private static String name(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    // --- helpers ----------------------------------------------------------------------------------------------------

    /**
     * Young wheat, a young Inferium crop and grown wheat on farmland in a row, the counting plant behind the grown
     * wheat and a grass block behind the young wheat, all within reach of a basic can pointed at the young wheat.
     */
    private static void field(GameTestHelper helper) {
        for (var crop : List.of(YOUNG_WHEAT, INFERIUM_CROP, GROWN_WHEAT))
            helper.setBlock(crop.below(), Blocks.FARMLAND);
        helper.setBlock(YOUNG_WHEAT, Blocks.WHEAT);
        helper.setBlock(INFERIUM_CROP, BuiltInRegistries.BLOCK.getValue(Identifier.parse("mysticalagriculture:inferium_crop")));
        helper.setBlock(GROWN_WHEAT, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        helper.setBlock(GRASS, Blocks.GRASS_BLOCK);
        CountingPlant.place(helper, COUNTER, 0);
    }

    private static ItemStack filled(Item can) {
        var stack = new ItemStack(can);
        BaseWateringCanItem.setFilled(stack, true);
        return stack;
    }

    /** A player at {@link #PLAYER} holding {@code can}, with nothing sent to them yet. */
    private static ServerPlayer holding(GameTestHelper helper, ItemStack can) {
        var player = TestPlayers.at(helper, PLAYER);
        player.setItemInHand(InteractionHand.MAIN_HAND, can);
        TestPlayers.packets(player);
        return player;
    }

    private static void lookUp(ServerPlayer player) {
        player.setXRot(-90);
    }

    private static void lookAt(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(helper.absolutePos(pos)));
    }

    /** Points the player at the bottom of the block at {@code pos}, which a young crop's low shape takes up. */
    private static void lookAtBottom(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atBottomCenterOf(helper.absolutePos(pos)).add(0, 0.05, 0));
    }

    /** Right-clicking with the can where it doesn't point at a block it can use (or at water, which it fills from). */
    private static void useInTheAir(ServerPlayer player) {
        player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    /** Right-clicking a block with the can: the client uses the item on its own as well when that passes. */
    private static void useOn(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        lookAt(helper, player, pos);
        var absolute = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        var result = player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction())
            useInTheAir(player);
    }

    private static void expectMessages(GameTestHelper helper, ServerPlayer player, int expected) {
        var message = EmptyWateringCanMessage.message(player.getMainHandItem());
        var messages = TestPlayers.packets(player).stream()
                .filter(packet -> packet instanceof ClientboundSystemChatPacket chat && chat.overlay() && chat.content().equals(message))
                .count();
        Expect.equal(helper, (int) messages, expected, "empty-can messages for " + name(player.getMainHandItem().getItem()));
        TestPlayers.remove(player);
    }

    /** Where the sparkles went and how many each block got. */
    private record Sparkles(Set<BlockPos> plants, Set<Integer> counts) { }

    /** Holds the can's use button down, pointed at the young wheat, until it has ticked the plants around it. */
    private static Sparkles water(GameTestHelper helper, ServerPlayer player) {
        lookAtBottom(helper, player, YOUNG_WHEAT);
        var can = player.getMainHandItem();
        return sparkles(helper, player, () -> can.getItem().onUseTick(helper.getLevel(), player, can, 100));
    }

    /**
     * Uses the can until it has ticked the plants around it, without the wait it puts between uses, and collects the
     * sparkles sent to the player on this test's blocks.
     */
    private static Sparkles sparkles(GameTestHelper helper, ServerPlayer player, Runnable use) {
        var can = player.getMainHandItem();
        for (int uses = 0; uses < MAX_USES && CountingPlant.ticks(helper, COUNTER) == 0; uses++) {
            player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(can));
            use.run();
        }
        helper.assertTrue(CountingPlant.ticks(helper, COUNTER) > 0, "the can never ticked the plants");

        var plants = new HashSet<BlockPos>();
        var counts = new HashSet<Integer>();
        for (var packet : TestPlayers.packets(player))
            if (packet instanceof ClientboundLevelParticlesPacket particles && particles.getParticle().getType() == WateringCanParticles.GROWTH.get()) {
                var pos = BlockPos.containing(particles.getX(), particles.getY(), particles.getZ());
                if (inThisTest(helper, pos)) {
                    plants.add(pos);
                    counts.add(particles.getCount());
                }
            }
        TestPlayers.remove(player);
        return new Sparkles(plants, counts);
    }

    /** Tests next to this one send sparkles to its player too. */
    private static boolean inThisTest(GameTestHelper helper, BlockPos absolute) {
        var corner = helper.absolutePos(BlockPos.ZERO);
        var opposite = helper.absolutePos(new BlockPos(7, 5, 7));
        return BoundingBox.fromCorners(corner, opposite).isInside(absolute);
    }

    /** Where the blocks at {@code relative} are in the world: the test area may be turned. */
    private static Set<BlockPos> absolute(GameTestHelper helper, BlockPos... relative) {
        var positions = new HashSet<BlockPos>();
        for (var pos : relative)
            positions.add(helper.absolutePos(pos));
        return positions;
    }
}
