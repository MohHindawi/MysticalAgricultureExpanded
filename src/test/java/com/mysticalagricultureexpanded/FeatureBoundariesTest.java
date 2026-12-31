package com.mysticalagricultureexpanded;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Keeps each feature in {@code feature.<name>} on its own, so it can become its own module: no feature uses another,
 * and nothing outside the features (the core) uses one, except {@link MysticalAgricultureExpanded}, which puts them
 * together. Reads the compiled classes, so every use counts: imports, fully qualified names, signatures, annotations.
 */
class FeatureBoundariesTest {
    private static final String ROOT = "com/mysticalagricultureexpanded/";
    private static final String FEATURES = ROOT + "feature/";
    private static final String ASSEMBLY = ROOT + "MysticalAgricultureExpanded";

    /** Every class of the mod's, by internal name, with the classes of the mod's it uses. */
    private static Map<String, Set<String>> uses() {
        var dirs = Objects.requireNonNull(System.getProperty("mysticalagricultureexpanded.mainClasses"), "set by build.gradle");
        var uses = new TreeMap<String, Set<String>>();
        for (var dir : dirs.split(File.pathSeparator)) {
            var root = Path.of(dir);
            if (!Files.isDirectory(root))
                continue;
            try (Stream<Path> files = Files.walk(root)) {
                for (var file : files.filter(path -> path.toString().endsWith(".class")).toList()) {
                    var reader = new ClassReader(Files.readAllBytes(file));
                    var used = new TreeSet<String>();
                    reader.accept(new ClassRemapper(new ClassWriter(0), new Remapper() {
                        @Override
                        public String map(String internalName) {
                            if (internalName.startsWith(ROOT))
                                used.add(internalName);
                            return internalName;
                        }
                    }), 0);
                    uses.put(reader.getClassName(), used);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return uses;
    }

    /** The feature a class is in, {@code feature/<name>/}; nothing for the core. */
    static Optional<String> feature(String internalName) {
        if (!internalName.startsWith(FEATURES))
            return Optional.empty();
        var rest = internalName.substring(FEATURES.length());
        var slash = rest.indexOf('/');
        return slash < 0 ? Optional.empty() : Optional.of(rest.substring(0, slash));
    }

    /** What's wrong with a class using another: a use across features, or of a feature from the core. */
    static Optional<String> violation(String user, String used) {
        var from = feature(user);
        var to = feature(used);
        if (to.isEmpty() || to.equals(from))
            return Optional.empty();
        if (from.isEmpty())
            return user.equals(ASSEMBLY) || user.startsWith(ASSEMBLY + "$") ? Optional.empty() : Optional.of("core uses " + to.get() + ": " + user + " -> " + used);
        return Optional.of(from.get() + " uses " + to.get() + ": " + user + " -> " + used);
    }

    @Test
    void featuresStayApart() {
        var uses = uses();
        assertTrue(uses.size() > 100, "read the mod's classes: " + uses.size());
        assertTrue(uses.keySet().stream().anyMatch(name -> feature(name).isPresent()), "found the features");

        List<String> violations = new ArrayList<>();
        uses.forEach((user, used) -> used.forEach(target -> violation(user, target).ifPresent(violations::add)));
        assertEquals(List.of(), violations, "a feature may only use the core and itself, and only MysticalAgricultureExpanded the features");
    }

    @Test
    void tellsFeaturesApart() {
        assertEquals(Optional.of("machine"), feature(FEATURES + "machine/sides/SideConfig"));
        assertEquals(Optional.empty(), feature(ROOT + "config/ModConfigs"));
        assertEquals(Optional.empty(), feature(FEATURES + "Loose"));

        assertTrue(violation(FEATURES + "tinkering/client/AugmentingTableView", FEATURES + "armor/client/HelmetHornLayer").isPresent());
        assertTrue(violation(ROOT + "compat/JeiCompat", FEATURES + "machine/client/MachineTab").isPresent());
        assertFalse(violation(FEATURES + "machine/client/MachineTab", ROOT + "config/ModConfigs").isPresent());
        assertFalse(violation(FEATURES + "machine/client/MachineTab", FEATURES + "machine/sides/SideConfig").isPresent());
        assertFalse(violation(ASSEMBLY, FEATURES + "machine/MachineFeature").isPresent());
        assertFalse(violation(ASSEMBLY + "$1", FEATURES + "machine/MachineFeature").isPresent());
    }
}
