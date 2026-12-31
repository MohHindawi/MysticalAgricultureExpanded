package com.mysticalagricultureexpanded.config;

import net.neoforged.fml.loading.FMLPaths;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Leaves out the mixins of the features the config file turns off, by the {@linkplain #gates() gates} of a feature's
 * mixin config, so a feature that's off doesn't touch MA's code at all: another mod changing the same code can't clash
 * with it. Each feature with mixins that can be left out has its own subclass. Mixins are applied before NeoForge loads
 * the config, so this reads the file itself ({@link StartupConfigFile}). Anything the file doesn't turn off is
 * applied, and the feature's accessor in {@link ModConfigs} decides at runtime as before.
 * <p>
 * With the system property {@value #APPLY_ALL_PROPERTY} set to true every mixin is applied, whatever the file says: the
 * unit tests and GameTests set it, as they turn features on and off at runtime.
 */
public abstract class FeatureMixinPlugin implements IMixinConfigPlugin {
    public static final String APPLY_ALL_PROPERTY = "mysticalagricultureexpanded.applyAllMixins";

    private static final Logger LOGGER = LoggerFactory.getLogger("Mystical Agriculture: Expanded");

    private StartupConfigFile file = StartupConfigFile.EMPTY;

    @Override
    public void onLoad(String mixinPackage) {
        if (Boolean.getBoolean(APPLY_ALL_PROPERTY))
            return;

        try {
            this.file = StartupConfigFile.read(FMLPaths.CONFIGDIR.get().resolve(ConfigSections.FILE_NAME));
        } catch (RuntimeException e) {
            // NeoForge will say what's wrong with it when it loads it; until then, leave the features to their accessors
            LOGGER.warn("Couldn't read {} to leave out the mixins of features that are off, so all are applied", ConfigSections.FILE_NAME, e);
        }
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!this.gate(mixinClassName).isOff(this.file))
            return true;

        LOGGER.debug("Leaving out {}: its features are off", mixinClassName);
        return false;
    }

    /**
     * The gate of each of the config's mixins, by its class's simple name. Every mixin must be listed, those that
     * are always applied with {@link MixinGate#ALWAYS}.
     */
    protected abstract Map<String, MixinGate> gates();

    /** The gate of the mixin with this class name; one that isn't listed is always applied. */
    final MixinGate gate(String mixinClassName) {
        return this.gates().getOrDefault(mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1), MixinGate.ALWAYS);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }
}
