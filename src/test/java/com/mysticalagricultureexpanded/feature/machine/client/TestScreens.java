package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.mysticalagricultureexpanded.testing.TestClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Machine screens built as the game builds them, with the mod's screen listeners on the game bus. */
final class TestScreens {
    static final int WINDOW_WIDTH = 480;
    static final int WINDOW_HEIGHT = 270;

    private static boolean listening;

    private TestScreens() { }

    /**
     * Listens on the game bus as the mod does, once for all tests: the open screen gets a furnace's tabs, then the
     * {@link SidesPanel} its widgets. The tabs are added first, as the mod registers its listeners in that order.
     */
    static synchronized void listen() {
        if (listening)
            return;

        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ScreenEvent.Init.Post.class, event -> {
            if (event.getScreen() instanceof AbstractContainerScreen<?> screen && screen == Minecraft.getInstance().screen)
                MachineTabs.create(screen.getLeftPos(), screen.getTopPos(), screen.getImageWidth(), SideSquareTest.furnace(Direction.NORTH))
                        .forEach(event::addListener);
        });
        NeoForge.EVENT_BUS.register(SidesPanel.class);
        listening = true;
    }

    /** The screen, as short as its layout makes it, as the screen mixins do. Not initialised. */
    static AbstractContainerScreen<?> build(Class<? extends BaseContainerScreen<?>> screenClass) {
        var constructor = screenClass.getConstructors()[0];
        @SuppressWarnings("unchecked")
        var menuClass = (Class<? extends AbstractContainerMenu>) constructor.getParameterTypes()[0];
        var screen = (AbstractContainerScreen<?>) TestClient.newInstance(constructor, TestClient.menu(menuClass), TestClient.inventory(), Component.empty());
        var layout = MachineScreenLayout.of(screen);
        if (layout != null)
            TestClient.setInt(AbstractContainerScreen.class, screen, "imageHeight", layout.shortHeight());
        return screen;
    }

    /** The screen built, made the open one and initialised. */
    static AbstractContainerScreen<?> show(Class<? extends BaseContainerScreen<?>> screenClass) {
        var screen = build(screenClass);
        Minecraft.getInstance().screen = screen;
        screen.init(WINDOW_WIDTH, WINDOW_HEIGHT);
        return screen;
    }

    /** Closes the open screen, if any. */
    static void close() {
        var screen = Minecraft.getInstance().screen;
        if (screen != null)
            NeoForge.EVENT_BUS.post(new ScreenEvent.Closing(screen));
        Minecraft.getInstance().screen = null;
    }
}
