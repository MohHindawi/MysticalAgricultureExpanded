package com.mysticalagricultureexpanded.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which mixins {@link FeatureMixinPlugin} leaves out, for what the config file says. */
class MixinGatesTest {
    private static final List<String> MIXIN_CONFIGS = List.of("mysticalagricultureexpanded.mixins.json",
            "mysticalagricultureexpanded.automation.mixins.json", "mysticalagricultureexpanded.jei.mixins.json",
            "mysticalagricultureexpanded.automation.jei.mixins.json");

    private static Set<String> mixinsInConfigs() {
        var mixins = new HashSet<String>();
        for (var name : MIXIN_CONFIGS) {
            var stream = Objects.requireNonNull(MixinGatesTest.class.getClassLoader().getResourceAsStream(name), name);
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                var json = JsonParser.parseReader(reader).getAsJsonObject();
                assertEquals(FeatureMixinPlugin.class.getName(), json.get("plugin").getAsString(), name + " uses the plugin");
                for (var side : List.of("mixins", "client", "server"))
                    if (json.has(side))
                        json.getAsJsonArray(side).asList().stream().map(JsonElement::getAsString).map(mixin -> mixin.substring(mixin.lastIndexOf('.') + 1)).forEach(mixins::add);
            } catch (java.io.IOException e) {
                throw new AssertionError(e);
            }
        }
        return mixins;
    }

    private static boolean applied(String toml, String mixin) {
        return !MixinGates.of(mixin).isOff(StartupConfigFile.parse(toml));
    }

    private static Set<String> leftOut(String toml) {
        var file = StartupConfigFile.parse(toml);
        return MixinGates.mixins().stream().filter(mixin -> MixinGates.of(mixin).isOff(file)).collect(Collectors.toSet());
    }

    @Test
    void everyMixinHasAGate() {
        assertEquals(mixinsInConfigs(), MixinGates.mixins(), "a new mixin needs its gate in MixinGates, a removed one taken out");
    }

    @Test
    void gatesNameBooleanOptions() {
        var spec = ModConfigs.COMMON.getSpec();
        for (var mixin : MixinGates.mixins())
            MixinGates.of(mixin).paths().forEach(path -> {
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
        assertTrue(MixinGates.mixins().stream().noneMatch(mixin -> MixinGates.of(mixin).isOff(missing)));
        assertTrue(MixinGates.mixins().stream().noneMatch(mixin -> MixinGates.of(mixin).isOff(StartupConfigFile.EMPTY)));
        assertEquals(Set.of(), leftOut(""));
    }

    @Test
    void readsTheFile(@TempDir Path folder) throws java.io.IOException {
        var path = folder.resolve(ConfigSections.FILE_NAME);
        Files.writeString(path, "[WateringCans]\nsofterSound = false\n");
        assertTrue(MixinGates.of("WateringCanSoundMixin").isOff(StartupConfigFile.read(path)));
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

        var allGated = MixinGates.mixins().stream().filter(mixin -> !MixinGates.of(mixin).equals(MixinGates.ALWAYS)).collect(Collectors.toSet());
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
        assertEquals(MixinGates.ALWAYS, MixinGates.of("com.example.SomeOtherMixin"));
        assertEquals(MixinGates.of("WateringCanSoundMixin"), MixinGates.of("com.mysticalagricultureexpanded.mixin.client.WateringCanSoundMixin"));
    }

    @Test
    void pluginAppliesEverythingInTests() {
        assertTrue(Boolean.getBoolean(FeatureMixinPlugin.APPLY_ALL_PROPERTY), "the tests turn features on and off at runtime");
        var plugin = new FeatureMixinPlugin();
        plugin.onLoad("com.mysticalagricultureexpanded.mixin");
        assertTrue(MixinGates.mixins().stream().allMatch(mixin -> plugin.shouldApplyMixin("Target", mixin)));
    }
}
