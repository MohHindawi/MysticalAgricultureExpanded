package com.mysticalagricultureexpanded.gametest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs a batch of GameTests with some config values changed, and changes them back afterwards. Logs out the batch's
 * test players afterwards as well. The values are
 * {@code "Section.option=value"}, as in {@link ModGameTest#config}.
 */
public record ConfigEnvironment(List<String> values) implements TestEnvironmentDefinition<Map<ModConfigSpec.ConfigValue<Object>, Object>> {
    public static final MapCodec<ConfigEnvironment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.listOf().fieldOf("values").forGetter(ConfigEnvironment::values)
    ).apply(instance, ConfigEnvironment::new));

    @Override
    public Map<ModConfigSpec.ConfigValue<Object>, Object> setup(ServerLevel level) {
        var previous = new HashMap<ModConfigSpec.ConfigValue<Object>, Object>();
        for (var entry : this.values) {
            var parts = entry.split("=", 2);
            var value = configValue(parts[0]);
            previous.put(value, value.get());
            value.set(parse(value.get(), parts[1]));
        }
        return previous;
    }

    @Override
    public void teardown(ServerLevel level, Map<ModConfigSpec.ConfigValue<Object>, Object> previous) {
        // The batch's test players too, so the next batch starts with nobody near its machines
        TestPlayers.removeAll();
        previous.forEach(ModConfigSpec.ConfigValue::set);
    }

    @Override
    public MapCodec<ConfigEnvironment> codec() {
        return CODEC;
    }

    @SuppressWarnings("unchecked")
    private static ModConfigSpec.ConfigValue<Object> configValue(String path) {
        var value = ModConfigs.COMMON.getValues().get(path);
        if (!(value instanceof ModConfigSpec.ConfigValue<?> configValue))
            throw new IllegalArgumentException("No config value " + path);
        return (ModConfigSpec.ConfigValue<Object>) configValue;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Object parse(Object current, String text) {
        return switch (current) {
            case Boolean _ -> Boolean.parseBoolean(text);
            case Integer _ -> Integer.parseInt(text);
            case Double _ -> Double.parseDouble(text);
            case Enum<?> e -> Enum.valueOf((Class) e.getDeclaringClass(), text);
            default -> text;
        };
    }
}
