package com.mysticalagricultureexpanded.feature.tinkering;

import com.mysticalagricultureexpanded.config.ConfigSections;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.neoforged.bus.api.IEventBus;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** Listeners of features that are off aren't registered at all. */
class ConditionalListenersTest {
    private static List<Object> registered(Consumer<IEventBus> register) {
        var listeners = new ArrayList<>();
        var bus = (IEventBus) Proxy.newProxyInstance(IEventBus.class.getClassLoader(), new Class<?>[] { IEventBus.class }, (proxy, method, args) -> {
            if (!method.getName().equals("register"))
                throw new UnsupportedOperationException(method.getName());
            listeners.add(args[0]);
            return null;
        });
        register.accept(bus);
        return listeners;
    }

    @Test
    void highestAugmentWinsListensOnlyWhileOn() {
        assertInstanceOf(HighestAugmentWins.class, registered(HighestAugmentWins::register).getFirst());
        with(ModConfigs.AUGMENT_HIGHEST_WINS, false, () -> assertEquals(List.of(), registered(HighestAugmentWins::register)));
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.MACHINES), () -> assertEquals(List.of(), registered(HighestAugmentWins::register)));
    }

    @Test
    void hiddenTinkeringTableListensOnlyWhileOn() {
        assertInstanceOf(HiddenTinkeringTable.class, registered(HiddenTinkeringTable::register).getFirst());
        with(ModConfigs.TINKERING_TABLE_HIDE_TABLE, false, () -> assertEquals(List.of(), registered(HiddenTinkeringTable::register)));
        with(ModConfigs.TINKERING_TABLE_CHANGES_ENABLED, false, () -> assertEquals(List.of(), registered(HiddenTinkeringTable::register)));
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.MACHINES), () -> assertEquals(List.of(), registered(HiddenTinkeringTable::register)));
    }
}
