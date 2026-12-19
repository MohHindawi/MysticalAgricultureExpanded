package com.mysticalagricultureexpanded.hotswap;

import java.io.IOException;
import java.lang.instrument.ClassDefinition;
import java.lang.instrument.Instrumentation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Dev-only Java agent that hot-swaps recompiled classes into the running game.
 * <p>
 * Loaded via {@code -javaagent:hotswap-agent.jar=<classes dir>} on the dev runs (see build.gradle). It polls the
 * compiled classes directory; when {@code .class} files change (e.g. after {@code ./gradlew compileJava}), it waits for
 * the compiler to finish writing, then redefines every changed class that is already loaded.
 * <p>
 * Limits (standard JVM redefinition): only method bodies may change. Adding/removing methods or fields, changing
 * signatures, superclasses or interfaces, or adding/removing lambdas fails and needs a restart. Classes that haven't
 * been loaded yet need nothing: the game reads the new class file when it first loads them.
 * Never part of the mod jar.
 */
public final class HotSwapAgent {
    private static final String PREFIX = "[HotSwap] ";
    private static final long POLL_MS = 500;
    private static final long QUIET_MS = 400;

    private HotSwapAgent() { }

    public static void premain(String args, Instrumentation inst) {
        if (args == null || args.isBlank()) {
            log("No classes directory given, hot swap disabled");
            return;
        }
        if (!inst.isRedefineClassesSupported()) {
            log("This JVM does not support class redefinition, hot swap disabled");
            return;
        }

        var root = Path.of(args.trim()).toAbsolutePath().normalize();
        var thread = new Thread(() -> watch(root, inst), "HotSwap Watcher");
        thread.setDaemon(true);
        thread.start();

        log("Watching " + root);
    }

    private static void watch(Path root, Instrumentation inst) {
        var known = snapshot(root);
        Map<Path, FileTime> pending = new HashMap<>();
        long lastChange = 0;

        while (true) {
            try {
                Thread.sleep(POLL_MS);

                var current = snapshot(root);
                for (var entry : current.entrySet()) {
                    if (!entry.getValue().equals(known.get(entry.getKey()))) {
                        pending.put(entry.getKey(), entry.getValue());
                        lastChange = System.currentTimeMillis();
                    }
                }
                known = current;

                // wait until the compiler has stopped writing files before swapping
                if (!pending.isEmpty() && System.currentTimeMillis() - lastChange >= QUIET_MS) {
                    swap(root, pending.keySet(), inst);
                    pending.clear();
                }
            } catch (InterruptedException e) {
                return;
            } catch (Throwable t) {
                log("Watcher error: " + t);
            }
        }
    }

    private static Map<Path, FileTime> snapshot(Path root) {
        Map<Path, FileTime> files = new HashMap<>();
        if (!Files.isDirectory(root)) return files;

        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(p -> p.toString().endsWith(".class")).forEach(p -> {
                try {
                    files.put(p, Files.getLastModifiedTime(p));
                } catch (IOException ignored) {
                    // deleted mid-walk by the compiler; it will show up again next poll
                }
            });
        } catch (IOException | java.io.UncheckedIOException ignored) {
            // directory being rewritten; try again next poll
        }

        return files;
    }

    private static void swap(Path root, Iterable<Path> changed, Instrumentation inst) {
        Map<String, Path> byName = new HashMap<>();
        for (var file : changed) {
            if (!Files.exists(file)) continue;

            var relative = root.relativize(file).toString();
            var name = relative.substring(0, relative.length() - ".class".length())
                    .replace('\\', '.').replace('/', '.');
            byName.put(name, file);
        }
        if (byName.isEmpty()) return;

        List<ClassDefinition> definitions = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (var clazz : inst.getAllLoadedClasses()) {
            var file = byName.get(clazz.getName());
            if (file == null || !inst.isModifiableClass(clazz)) continue;

            try {
                definitions.add(new ClassDefinition(clazz, Files.readAllBytes(file)));
                names.add(clazz.getName());
            } catch (IOException e) {
                log("Could not read " + file + ": " + e.getMessage());
            }
        }

        if (definitions.isEmpty()) {
            log(byName.size() + " class file(s) changed, none loaded yet (they'll load fresh when first used)");
            return;
        }

        try {
            inst.redefineClasses(definitions.toArray(ClassDefinition[]::new));
            log("Reloaded " + definitions.size() + " class(es): " + shortNames(names));
        } catch (Throwable batchError) {
            // retry one by one so compatible changes still apply, and report exactly which classes need a restart
            int ok = 0;
            for (var definition : definitions) {
                try {
                    inst.redefineClasses(definition);
                    ok++;
                } catch (UnsupportedOperationException e) {
                    log("RESTART NEEDED for " + definition.getDefinitionClass().getName()
                            + ": structural change (added/removed method, field, lambda, or changed a signature)");
                } catch (Throwable e) {
                    log("FAILED " + definition.getDefinitionClass().getName() + ": " + e);
                }
            }
            log("Reloaded " + ok + "/" + definitions.size() + " class(es)");
        }
    }

    private static String shortNames(List<String> names) {
        var shown = names.stream().map(n -> n.substring(n.lastIndexOf('.') + 1)).sorted().limit(8).toList();
        return String.join(", ", shown) + (names.size() > 8 ? ", ..." : "");
    }

    private static void log(String message) {
        System.out.println(PREFIX + message);
    }
}
