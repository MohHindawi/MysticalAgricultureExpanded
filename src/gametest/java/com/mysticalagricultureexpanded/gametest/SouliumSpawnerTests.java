package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.MachineClientSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.Set;

import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;

/**
 * What the Soulium Spawner sends its players and what they do with it: updates only when its recipe changes, holding
 * only the recipe, and the mob in its cage spinning only while a player is near.
 */
public final class SouliumSpawnerTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);
    private static final int INPUT = 0;
    private static final int FUEL = 1;

    private SouliumSpawnerTests() { }

    @ModGameTest
    public static void sendsRecipeChangesOnly(GameTestHelper helper) {
        var spawner = spawner(helper);
        // The first check after loading sends once, then nothing until the recipe changes
        MachineClientSync.shouldDispatch(spawner);
        helper.assertFalse(MachineClientSync.shouldDispatch(spawner), "sends updates without a recipe change");

        set(spawner, INPUT, essence(16));
        helper.assertTrue(MachineClientSync.shouldDispatch(spawner), "doesn't send its new recipe");
        helper.assertFalse(MachineClientSync.shouldDispatch(spawner), "sends the new recipe again");

        set(spawner, INPUT, essence(13));
        helper.assertFalse(MachineClientSync.shouldDispatch(spawner), "sends when only the essence count changed");

        // Fewer than the recipe's 12
        set(spawner, INPUT, essence(4));
        helper.assertTrue(MachineClientSync.shouldDispatch(spawner), "doesn't send that it has no recipe any more");

        set(spawner, INPUT, ItemStack.EMPTY);
        helper.assertFalse(MachineClientSync.shouldDispatch(spawner), "sends again that it has no recipe");
        helper.succeed();
    }

    @ModGameTest
    public static void updateHoldsOnlyTheRecipe(GameTestHelper helper) {
        var spawner = running(helper);
        var registries = helper.getLevel().registryAccess();

        var tag = spawner.getUpdateTag(registries);
        Expect.equal(helper, tag.keySet(), Set.of("recipe_id"), "keys of the update tag");
        Expect.equal(helper, spawner.getUpdatePacket().getTag(), tag, "tag of the update packet");

        // The client reads it with MA's own loading code
        var client = new SouliumSpawnerTileEntity(spawner.getBlockPos(), spawner.getBlockState());
        client.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
        Expect.equal(helper, recipeId(client), recipeId(spawner), "recipe the client read");
        helper.assertTrue(recipeId(spawner) != null, "the spawner has no recipe");
        helper.succeed();
    }

    @ModGameTest
    public static void updateWithoutARecipeIsEmpty(GameTestHelper helper) {
        var spawner = spawner(helper);
        set(spawner, FUEL, new ItemStack(Items.COAL, 8));

        Expect.equal(helper, spawner.getUpdateTag(helper.getLevel().registryAccess()), new CompoundTag(), "update tag");
        helper.succeed();
    }

    @ModGameTest(config = "Machines.skipUnusedClientSync=false")
    public static void updateHoldsEverythingWithTheSavingOff(GameTestHelper helper) {
        var tag = running(helper).getUpdateTag(helper.getLevel().registryAccess());
        for (var key : Set.of("recipe_id", "inventory", "energy", "progress"))
            helper.assertTrue(tag.contains(key), "MA's update is missing " + key + ": " + tag);
        helper.succeed();
    }

    @ModGameTest(alone = true)
    public static void spinsOnlyWithAPlayerNear(GameTestHelper helper) {
        var spawner = spawner(helper);
        clientTicks(helper, spawner, 5);
        Expect.equal(helper, spawner.getSpin(), 0.0, "spin with nobody near");
        Expect.equal(helper, spawner.getoSpin(), spawner.getSpin(), "last spin with nobody near");

        var far = TestPlayers.at(helper, MACHINE.south(17));
        clientTicks(helper, spawner, 5);
        Expect.equal(helper, spawner.getSpin(), 0.0, "spin with a player 17 blocks away");

        var near = TestPlayers.at(helper, MACHINE.south(15));
        clientTicks(helper, spawner, 5);
        helper.assertTrue(spawner.getSpin() > 0, "doesn't spin with a player 15 blocks away");

        // Stopping where it is, so the mob doesn't jump back to its last spin
        TestPlayers.remove(near);
        var spin = spawner.getSpin();
        clientTicks(helper, spawner, 1);
        Expect.equal(helper, spawner.getSpin(), spin, "spin after the player left");
        Expect.equal(helper, spawner.getoSpin(), spin, "last spin after the player left");
        TestPlayers.remove(far);
        helper.succeed();
    }

    @ModGameTest(config = "Machines.spawnerAnimationRange=4", alone = true)
    public static void spinsWithinTheConfiguredRange(GameTestHelper helper) {
        var spawner = spawner(helper);
        var player = TestPlayers.at(helper, MACHINE.south(6));
        clientTicks(helper, spawner, 5);
        Expect.equal(helper, spawner.getSpin(), 0.0, "spin with a player 6 blocks away, range 4");

        player.teleportTo(player.getX(), player.getY(), player.getZ() - 3);
        clientTicks(helper, spawner, 5);
        helper.assertTrue(spawner.getSpin() > 0, "doesn't spin with a player 3 blocks away, range 4");
        TestPlayers.remove(player);
        helper.succeed();
    }

    @ModGameTest(config = "Machines.pauseFarSpawnerAnimation=false", alone = true)
    public static void spinsWithNobodyNearWithThePauseOff(GameTestHelper helper) {
        var spawner = spawner(helper);
        clientTicks(helper, spawner, 5);
        helper.assertTrue(spawner.getSpin() > 0, "doesn't spin with the pause off");
        helper.succeed();
    }

    private static SouliumSpawnerTileEntity spawner(GameTestHelper helper) {
        return (SouliumSpawnerTileEntity) place(helper, MACHINE, ModBlocks.SOULIUM_SPAWNER.get(), Direction.NORTH);
    }

    /** A spawner with a recipe, fuel and energy: everything MA would put in its update. */
    private static SouliumSpawnerTileEntity running(GameTestHelper helper) {
        var spawner = spawner(helper);
        set(spawner, INPUT, essence(16));
        set(spawner, FUEL, new ItemStack(Items.COAL, 8));
        spawner.getEnergy().set(5000);
        return spawner;
    }

    /** Runs MA's client tick, which spins the mob, as the client would. */
    private static void clientTicks(GameTestHelper helper, SouliumSpawnerTileEntity spawner, int ticks) {
        for (int i = 0; i < ticks; i++)
            SouliumSpawnerTileEntity.clientTick(helper.getLevel(), spawner.getBlockPos(), spawner.getBlockState(), spawner);
    }

    private static ItemStack essence(int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("mysticalagriculture:chicken_essence")), count);
    }

    private static Object recipeId(SouliumSpawnerTileEntity spawner) {
        try {
            var field = SouliumSpawnerTileEntity.class.getDeclaredField("recipeId");
            field.setAccessible(true);
            return field.get(spawner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
