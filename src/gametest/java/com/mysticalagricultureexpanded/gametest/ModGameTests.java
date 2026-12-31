package com.mysticalagricultureexpanded.gametest;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Registers the {@link ModGameTest}s of the {@link #SUITES} as vanilla GameTests, named
 * {@code mysticalagricultureexpanded:<suite>/<test>} in snake case, each in an empty area.
 * {@code ./gradlew runGameTestServer} runs them all.
 */
@EventBusSubscriber(modid = MysticalAgricultureExpanded.MOD_ID)
public final class ModGameTests {
    /** The classes with GameTests. */
    static final List<Class<?>> SUITES = List.of(
            SideTests.class,
            SoulJarTests.class,
            SouliumSpawnerTests.class,
            AutoTransferTests.class,
            UpgradeTests.class,
            RedstoneTests.class,
            PersistenceTests.class,
            WorkingAreaTests.class,
            MachineFixTests.class,
            AcceleratorTests.class,
            TinkeringTableTests.class,
            AugmentingTableTests.class,
            AugmentStackingTests.class,
            WateringCanTests.class,
            com.mysticalagricultureexpanded.feature.machine.network.NetworkTests.class
    );

    /** An empty 8 by 6 by 8 area. */
    private static final Identifier EMPTY = MysticalAgricultureExpanded.resource("empty");
    private static final int SETUP_TICKS = 0;

    private record Test(Identifier name, Method method, ModGameTest settings) { }

    /** Which tests run together. */
    private record Batch(List<String> config, @Nullable Identifier alone) { }

    private static final List<Test> TESTS = SUITES.stream().flatMap(ModGameTests::testsOf).toList();

    private ModGameTests() { }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> helper.register(CountingPlant.ID, new CountingPlant()));
        event.register(Registries.TEST_ENVIRONMENT_DEFINITION_TYPE,
                helper -> helper.register(MysticalAgricultureExpanded.resource("config"), ConfigEnvironment.CODEC));
        event.register(Registries.TEST_FUNCTION, helper -> {
            for (var test : TESTS)
                helper.register(test.name, run(test.method));
        });
    }

    @SubscribeEvent
    static void registerTests(RegisterGameTestsEvent event) {
        // Tests run in batches, one per environment: those with the same config together, and those alone each on their own
        var environments = new HashMap<Batch, Holder<TestEnvironmentDefinition<?>>>();
        for (var test : TESTS) {
            var config = List.of(test.settings.config());
            var batch = new Batch(config, test.settings.alone() ? test.name : null);
            var environment = environments.computeIfAbsent(batch, _ -> event.registerEnvironment(
                    MysticalAgricultureExpanded.resource("config_" + environments.size()), new ConfigEnvironment(config)));
            var function = ResourceKey.create(Registries.TEST_FUNCTION, test.name);
            event.registerTest(test.name, new FunctionGameTestInstance(function,
                    new TestData<>(environment, EMPTY, test.settings.maxTicks(), SETUP_TICKS, true)));
        }
    }

    private static Stream<Test> testsOf(Class<?> suite) {
        var suiteName = snakeCase(suite.getSimpleName().replaceFirst("Tests$", ""));
        return Arrays.stream(suite.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(ModGameTest.class))
                .peek(ModGameTests::check)
                .map(method -> new Test(MysticalAgricultureExpanded.resource(suiteName + "/" + snakeCase(method.getName())),
                        method, method.getAnnotation(ModGameTest.class)));
    }

    private static void check(Method method) {
        if (!Modifier.isStatic(method.getModifiers()) || !Arrays.equals(method.getParameterTypes(), new Class<?>[] { GameTestHelper.class }))
            throw new IllegalStateException(method + " must be static and take a GameTestHelper");
    }

    private static Consumer<GameTestHelper> run(Method method) {
        return helper -> {
            try {
                method.invoke(null, helper);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException runtime)
                    throw runtime;
                throw new IllegalStateException(e.getCause());
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    private static String snakeCase(String camelCase) {
        return camelCase.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }
}
