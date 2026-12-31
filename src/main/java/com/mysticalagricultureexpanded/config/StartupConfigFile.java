package com.mysticalagricultureexpanded.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.toml.TomlParser;

import java.nio.file.Path;
import java.util.List;

/**
 * The config file as written, read before NeoForge loads it, which happens after mixins are applied. Only tells which
 * switches it turns off, for {@link FeatureMixinPlugin}. A switch that's missing, or isn't true or false, isn't off:
 * NeoForge puts its default in, and the feature's accessor in {@link ModConfigs} decides at runtime.
 */
final class StartupConfigFile {
    /** A file that turns nothing off, as a missing one. */
    static final StartupConfigFile EMPTY = new StartupConfigFile(null);

    private final UnmodifiableConfig config;

    private StartupConfigFile(UnmodifiableConfig config) {
        this.config = config;
    }

    /** Reads the file at this path, or {@link #EMPTY} if there's none. */
    static StartupConfigFile read(Path path) {
        return new StartupConfigFile(new TomlParser().parse(path, FileNotFoundAction.READ_NOTHING));
    }

    /** Reads a file's text. */
    static StartupConfigFile parse(String toml) {
        return new StartupConfigFile(new TomlParser().parse(toml));
    }

    /**
     * Whether the file turns off the switch at this path ({@code Section.key}): it sets it to false, or its section
     * isn't in a non-empty {@code General.onlyEnable}.
     */
    boolean isOff(String path) {
        if (this.config == null)
            return false;

        var section = path.substring(0, path.indexOf('.'));
        return !ConfigSections.listed(this.onlyEnable(), section) || Boolean.FALSE.equals(this.config.get(path));
    }

    /** The list as NeoForge corrects it: what isn't a name left out, and empty if it isn't a list. */
    private List<?> onlyEnable() {
        return this.config.get(ConfigSections.GENERAL + "." + ConfigSections.ONLY_ENABLE) instanceof List<?> list
                ? list.stream().filter(String.class::isInstance).toList()
                : List.of();
    }
}
