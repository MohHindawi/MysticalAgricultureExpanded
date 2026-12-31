package com.mysticalagricultureexpanded.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which mixins each feature's {@link FeatureMixinPlugin} leaves out, for what the config file says, and that every
 * mixin config is listed, lists all its mixins, and gives each a gate.
 */
class MixinGatesTest {
    private static final Pattern CONFIG_ENTRY = Pattern.compile("config=\"(?:\\$\\{mod_id}|mysticalagricultureexpanded)(\\.[\\w.]+)\"");

    /** A mixin config: its plugin, if it has one, and its mixins, by name relative to its package. */
    private record MixinConfig(String name, String mixinPackage, @Nullable FeatureMixinPlugin plugin, Set<String> mixins) { }

    private static final List<MixinConfig> CONFIGS = readConfigs();

    /** A resource of this mod: its own, not another mod's of the same name, as {@code META-INF/neoforge.mods.toml}. */
    private static String resource(String name) {
        var stream = Objects.requireNonNull(MixinGatesTest.class.getResourceAsStream("/" + name), name);
        try (stream) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The mixin configs neoforge.mods.toml lists. */
    private static List<MixinConfig> readConfigs() {
        var configs = new ArrayList<MixinConfig>();
        var matcher = CONFIG_ENTRY.matcher(resource("META-INF/neoforge.mods.toml"));
        while (matcher.find()) {
            var name = "mysticalagricultureexpanded" + matcher.group(1);
            var json = JsonParser.parseString(resource(name)).getAsJsonObject();
            FeatureMixinPlugin plugin = null;
            if (json.has("plugin")) {
                try {
                    plugin = (FeatureMixinPlugin) Class.forName(json.get("plugin").getAsString()).getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(name, e);
                }
            }
            var mixins = new TreeSet<String>();
            for (var side : List.of("mixins", "client", "server"))
                if (json.has(side))
                    json.getAsJsonArray(side).asList().stream().map(JsonElement::getAsString).forEach(mixins::add);
            configs.add(new MixinConfig(name, json.get("package").getAsString(), plugin, mixins));
        }
        return configs;
    }

    private static String simpleName(String mixin) {
        return mixin.substring(mixin.lastIndexOf('.') + 1);
    }

    /** Every mixin's gate, by its simple name, across the configs; those of a config without a plugin are always applied. */
    private static final class Gates {
        static final MixinGate ALWAYS = MixinGate.ALWAYS;
        private static final Map<String, MixinGate> ALL = new HashMap<>();

        static {
            for (var config : CONFIGS)
                for (var mixin : config.mixins())
                    ALL.put(simpleName(mixin), config.plugin() == null ? ALWAYS : config.plugin().gate(mixin));
        }

        static MixinGate of(String mixin) {
            return ALL.getOrDefault(simpleName(mixin), ALWAYS);
        }

        static Set<String> mixins() {
            return ALL.keySet();
        }
    }

    private static boolean applied(String toml, String mixin) {
        return !Gates.of(mixin).isOff(StartupConfigFile.parse(toml));
    }

    private static Set<String> leftOut(String toml) {
        var file = StartupConfigFile.parse(toml);
        return Gates.mixins().stream().filter(mixin -> Gates.of(mixin).isOff(file)).collect(Collectors.toSet());
    }

    @Test
    void everyMixinHasAGate() {
        assertEquals(9, CONFIGS.size(), "read the configs neoforge.mods.toml lists");
        // A plugin can serve several configs, as the machine one does Mystical Automation's
        var served = CONFIGS.stream().filter(config -> config.plugin() != null).collect(Collectors.groupingBy(
                config -> config.plugin().getClass(),
                Collectors.flatMapping(config -> config.mixins().stream().map(MixinGatesTest::simpleName), Collectors.toSet())));
        assertEquals(4, served.size(), "the features with a plugin");
        for (var config : CONFIGS) {
            if (config.plugin() == null)
                continue;
            assertEquals(served.get(config.plugin().getClass()), config.plugin().gates().keySet(), config.name()
                    + ": a new mixin needs its gate in " + config.plugin().getClass().getSimpleName() + ", a removed one taken out");
        }
        var names = CONFIGS.stream().flatMap(config -> config.mixins().stream()).map(MixinGatesTest::simpleName).toList();
        assertEquals(names.size(), Set.copyOf(names).size(), "gates are found by simple name, so no two mixins share one");
    }

    @Test
    void everyMixinIsInItsConfig() throws IOException {
        var dirs = Objects.requireNonNull(System.getProperty("mysticalagricultureexpanded.mainClasses"), "set by build.gradle");
        for (var config : CONFIGS) {
            var found = new TreeSet<String>();
            for (var dir : dirs.split(File.pathSeparator)) {
                var root = Path.of(dir, config.mixinPackage().split("\\."));
                if (!Files.isDirectory(root))
                    continue;
                try (var files = Files.walk(root)) {
                    files.map(file -> root.relativize(file).toString().replace(File.separatorChar, '.'))
                            .filter(name -> name.endsWith(".class") && !name.contains("$"))
                            .map(name -> name.substring(0, name.length() - ".class".length()))
                            .forEach(found::add);
                }
            }
            assertEquals(found, config.mixins(), config.name() + " lists every class in its package, and only those");
        }
    }

    @Test
    void featureMixinsHaveTheirFeaturesPlugin() {
        for (var config : CONFIGS)
            if (config.plugin() != null)
                assertEquals(config.mixinPackage().replaceFirst("\\.(compat|mixin)\\..*|\\.mixin$", ""),
                        config.plugin().getClass().getPackageName(), config.name());
    }
    @Test
    void gatesNameBooleanOptions() {
        var spec = ModConfigs.COMMON.getSpec();
        for (var mixin : Gates.mixins())
            Gates.of(mixin).paths().forEach(path -> {
                var value = assertInstanceOf(ModConfigSpec.ValueSpec.class, spec.get(path), mixin + ": " + path);
                assertInstanceOf(Boolean.class, value.getDefault(), mixin + ": " + path);
            });
    }

    @Test
    void featureSectionsAreTheFileSections() {
        var sections = ModConfigs.COMMON.getSpec().valueMap().keySet().stream().filter(name -> !name.equals(ConfigSections.GENERAL)).toList();
        assertEquals(Set.copyOf(sections), Set.copyOf(ConfigSections.FEATURES));
        assertTrue(ModConfigs.COMMON.getSpec().contains(ConfigSections.GENERAL + "." + ConfigSections.ONLY_ENABLE));
    }

    @Test
    void nothingIsLeftOutWithoutAFile(@TempDir Path folder) {
        var missing = StartupConfigFile.read(folder.resolve(ConfigSections.FILE_NAME));
        assertTrue(Gates.mixins().stream().noneMatch(mixin -> Gates.of(mixin).isOff(missing)));
        assertTrue(Gates.mixins().stream().noneMatch(mixin -> Gates.of(mixin).isOff(StartupConfigFile.EMPTY)));
        assertEquals(Set.of(), leftOut(""));
    }

    @Test
    void readsTheFile(@TempDir Path folder) throws java.io.IOException {
        var path = folder.resolve(ConfigSections.FILE_NAME);
        Files.writeString(path, "[WateringCans]\nsofterSound = false\n");
        assertTrue(Gates.of("WateringCanSoundMixin").isOff(StartupConfigFile.read(path)));
    }

    @Test
    void sectionOffLeavesOutItsMixinsOnly() {
        var toml = "[Machines]\nenabled = false\n";
        var out = leftOut(toml);
        assertTrue(out.containsAll(Set.of("MachineScreenMixin", "MachineRedstoneControlMixin", "HarvesterTileEntityMixin",
                "MachineAutoTransferMixin", "AutomationPulseMixin", "InfuserScreenMixin", "BaseTileEntityMixin")), out.toString());
        assertTrue(applied(toml, "WateringCanSoundMixin"));
        assertTrue(applied(toml, "TinkeringTableSlotMixin"));
        assertTrue(applied(toml, "BaseTileEntitySidesMixin"), "always applied: MachineSides casts to it");
        assertTrue(applied(toml, "AbstractContainerScreenMixin"), "always applied: the server decides the tabs");
        assertTrue(applied(toml, "GrowthAcceleratorBlockMixin"), "always applied: it adds block states");
        assertTrue(applied(toml, "MysticalAgricultureJeiMixin"));
    }

    @Test
    void optionOffLeavesOutWhatOnlyItServes() {
        var toml = "[Machines]\nsideConfiguration = false\n";
        assertFalse(applied(toml, "BlockEntitySidesMixin"));
        assertFalse(applied(toml, "MachineAutoTransferMixin"), "auto-transfer needs the sides");
        assertTrue(applied(toml, "MachineScreenMixin"));
        assertFalse(applied("[Machines]\nautoTransfer = false\n", "AutomationAutoTransferMixin"));
        assertTrue(applied("[Machines]\nautoTransfer = false\n", "BlockEntitySidesMixin"));
    }

    @Test
    void mixinServingSeveralOptionsNeedsAllOff() {
        assertTrue(applied("[Machines]\nfixHarvesterItemDuplication = false\n", "HarvesterTileEntityMixin"));
        assertTrue(applied("[Machines]\nfullRedstoneControl = false\n", "HarvesterTileEntityMixin"));
        assertFalse(applied("[Machines]\nfixHarvesterItemDuplication = false\nfullRedstoneControl = false\n", "HarvesterTileEntityMixin"));

        assertTrue(applied("[Machines]\nfullRedstoneControl = false\nbasicRedstoneControl = false\n", "MachineRedstoneControlMixin"),
                "the signal cache still uses it");
        assertFalse(applied("[Machines]\nfullRedstoneControl = false\nbasicRedstoneControl = false\ncacheRedstoneSignal = false\n",
                "MachineRedstoneControlMixin"));
        assertFalse(applied("[Machines]\nfullRedstoneControl = false\n", "MachinePulseMixin"));

        var armorOn = "[DetailedArmor]\nenabled = true\n";
        assertTrue(applied(armorOn + "awakenedSupremiumRingedHelmet = false\n", "HumanoidArmorLayerMixin"));
        assertFalse(applied(armorOn + "awakenedSupremiumRingedHelmet = false\nawakenedSupremiumChainmailChestplate = false\n"
                + "awakenedSupremiumPlatedLeggings = false\nawakenedSupremiumRingedBoots = false\n", "HumanoidArmorLayerMixin"));
    }

    @Test
    void onlyTrueOrFalseCounts() {
        assertTrue(applied("[WateringCans]\nsofterSound = \"no\"\n", "WateringCanSoundMixin"), "NeoForge puts the default back in");
        assertTrue(applied("[WateringCans]\nsofterSound = true\n", "WateringCanSoundMixin"));
        assertTrue(applied("[DetailedArmor]\n", "HumanoidArmorLayerMixin"),
                "a missing switch isn't off, even one that's off by default: the accessor decides at runtime");
    }

    @Test
    void onlyEnableLeavesOutTheSectionsNotListed() {
        var toml = "[General]\nonlyEnable = [\"WateringCans\"]\n";
        assertTrue(applied(toml, "WateringCanSoundMixin"));
        assertTrue(applied(toml, "BaseWateringCanItemMixin"));
        assertFalse(applied(toml, "MachineScreenMixin"));
        assertFalse(applied(toml, "TinkeringTableSlotMixin"));
        assertFalse(applied(toml, "AbsorptionAugmentMixin"), "highestWins is in AugmentStacking");
        assertFalse(applied(toml + "[WateringCans]\nsofterSound = false\n", "WateringCanSoundMixin"), "listed sections follow their switches");

        var allGated = Gates.mixins().stream().filter(mixin -> !Gates.of(mixin).equals(Gates.ALWAYS)).collect(Collectors.toSet());
        assertEquals(allGated, leftOut("[General]\nonlyEnable = [\"GrowthAccelerators\"]\n"), "no mixin is gated on the accelerators");
    }

    @Test
    void onlyEnableIsReadAsNeoForgeCorrectsIt() {
        assertEquals(Set.of(), leftOut("[General]\nonlyEnable = []\n"), "empty means every section");
        assertEquals(Set.of(), leftOut("[General]\nonlyEnable = \"Machines\"\n"), "not a list: NeoForge resets it to empty");
        assertEquals(Set.of(), leftOut("[General]\nonlyEnable = [1, 2]\n"), "what isn't a name is taken out, leaving it empty");
        assertTrue(applied("[General]\nonlyEnable = [1, \"Machines\"]\n", "MachineScreenMixin"));
        assertFalse(applied("[General]\nonlyEnable = [1, \"Machines\"]\n", "WateringCanSoundMixin"));
        assertFalse(applied("[General]\nonlyEnable = [\"machines\"]\n", "MachineScreenMixin"), "names are case-sensitive, as in the file");
    }

    @Test
    void unlistedMixinIsApplied() {
        for (var config : CONFIGS)
            if (config.plugin() != null)
                assertEquals(MixinGate.ALWAYS, config.plugin().gate("com.example.SomeOtherMixin"), config.name());
    }

    @Test
    void pluginFindsGatesByFullName() {
        var plugin = CONFIGS.stream().map(MixinConfig::plugin).filter(Objects::nonNull)
                .filter(candidate -> candidate.gates().containsKey("WateringCanSoundMixin")).findFirst().orElseThrow();
        assertEquals(plugin.gates().get("WateringCanSoundMixin"),
                plugin.gate("com.mysticalagricultureexpanded.feature.wateringcan.mixin.client.WateringCanSoundMixin"));
        assertFalse(plugin.gate("WateringCanSoundMixin").equals(MixinGate.ALWAYS));
    }

    @Test
    void pluginAppliesEverythingInTests() {
        assertTrue(Boolean.getBoolean(FeatureMixinPlugin.APPLY_ALL_PROPERTY), "the tests turn features on and off at runtime");
        for (var config : CONFIGS) {
            if (config.plugin() == null)
                continue;
            config.plugin().onLoad(config.mixinPackage());
            assertTrue(config.mixins().stream().allMatch(mixin -> config.plugin().shouldApplyMixin("Target", config.mixinPackage() + "." + mixin)), config.name());
        }
    }
}
