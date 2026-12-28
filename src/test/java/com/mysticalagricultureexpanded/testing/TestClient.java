package com.mysticalagricultureexpanded.testing;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import sun.misc.Unsafe;

import java.lang.reflect.Constructor;

/**
 * Enough of a client to build screens and their menus in a unit test, without a window: a {@code Minecraft} that
 * was never initialised (screens only keep it, and its font, until they're opened) and a player's inventory.
 */
public final class TestClient {
    private static final Unsafe UNSAFE = unsafe();

    /** Makes {@code Minecraft.getInstance()} return an empty {@code Minecraft} unless there's one already. */
    public static synchronized void install() {
        try {
            var field = Minecraft.class.getDeclaredField("instance");
            field.setAccessible(true);
            if (field.get(null) == null)
                field.set(null, UNSAFE.allocateInstance(Minecraft.class));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Can't fake a Minecraft instance", e);
        }
    }

    /** An inventory of a player that was never initialised either, in a client level that was never initialised either: menus only keep them. */
    public static Inventory inventory() {
        try {
            var level = UNSAFE.allocateInstance(ClientLevel.class);
            setField(Level.class, level, "isClientSide", true);
            var player = (Player) UNSAFE.allocateInstance(RemotePlayer.class);
            setField(Entity.class, player, "level", level);
            return new Inventory(player, new EntityEquipment());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Can't fake a player", e);
        }
    }

    /**
     * A player that was never initialised, but with a player's attributes at their base values and a level that knows the
     * default features, for what reads them, like the attack damage and speed lines of a weapon's tooltip.
     */
    public static Player player() {
        var player = inventory().player;
        var connection = allocate(ClientPacketListener.class);
        setField(ClientPacketListener.class, connection, "enabledFeatures", FeatureFlags.DEFAULT_FLAGS);
        setField(ClientLevel.class, player.level(), "connection", connection);
        setField(LivingEntity.class, player, "attributes", new AttributeMap(Player.createAttributes().build()));
        return player;
    }

    /** A menu of this class as the client opens it, from a buffer with the machine's position. */
    public static <T extends AbstractContainerMenu> T menu(Class<T> menuClass) {
        for (var constructor : menuClass.getConstructors()) {
            var params = constructor.getParameterTypes();
            if (params.length == 3 && params[0] == int.class && params[1] == Inventory.class
                    && params[2].isAssignableFrom(RegistryFriendlyByteBuf.class))
                return menuClass.cast(newInstance(constructor, 0, inventory(), positionBuffer()));
        }
        throw new IllegalArgumentException(menuClass + " has no client constructor");
    }


    private static RegistryFriendlyByteBuf positionBuffer() {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        buffer.writeBlockPos(BlockPos.ZERO);
        return buffer;
    }

    public static Object newInstance(Constructor<?> constructor, Object... args) {
        try {
            return constructor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Can't build " + constructor.getDeclaringClass().getSimpleName(), e);
        }
    }

    /** Sets a field, final or not, without running anything. */
    @SuppressWarnings("removal")
    public static void setField(Class<?> owner, Object object, String name, Object value) {
        long offset = offset(owner, name);
        if (value instanceof Boolean b)
            UNSAFE.putBoolean(object, offset, b);
        else
            UNSAFE.putObject(object, offset, value);
    }

    @SuppressWarnings("removal")
    public static void setInt(Class<?> owner, Object object, String name, int value) {
        UNSAFE.putInt(object, offset(owner, name), value);
    }

    @SuppressWarnings("removal")
    public static void setFloat(Class<?> owner, Object object, String name, float value) {
        UNSAFE.putFloat(object, offset(owner, name), value);
    }

    /** An object of this class with every field empty, none of its constructors run. */
    public static <T> T allocate(Class<T> type) {
        try {
            return type.cast(UNSAFE.allocateInstance(type));
        } catch (InstantiationException e) {
            throw new IllegalStateException("Can't make a " + type.getSimpleName(), e);
        }
    }

    @SuppressWarnings("removal")
    private static long offset(Class<?> owner, String name) {
        try {
            return UNSAFE.objectFieldOffset(owner.getDeclaredField(name));
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(owner.getSimpleName() + " has no field " + name, e);
        }
    }

    static Unsafe unsafe() {
        try {
            var field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private TestClient() { }
}
