package com.mysticalagricultureexpanded.config;

import java.util.List;
import java.util.stream.Stream;

/**
 * The switches a mixin serves, so {@link FeatureMixinPlugin} leaves it out when they're off: when the file turns off
 * any of {@code required}, or every one of {@code anyOf} when there are some. A mixin may only be left out when it does
 * exactly nothing with those switches off, so MA runs as it would without it.
 * <p>
 * Some mixins are always applied ({@link #ALWAYS}):
 * <ul>
 *   <li>accessors, and mixins that only add fields and methods other code reads (a block entity's remembered redstone
 *       signal, its side state), so casts to them always work;</li>
 *   <li>mixins that change what a server and its players must agree on, as block states;</li>
 *   <li>mixins for what a server decides for its players, whatever their own config says, as the machine screens'
 *       tabs and JEI's click areas.</li>
 * </ul>
 * Switches are named by their path in the file, {@code Section.key}.
 */
public record MixinGate(List<String> required, List<String> anyOf) {
    /** For mixins that are always applied. */
    public static final MixinGate ALWAYS = new MixinGate(List.of(), List.of());

    public MixinGate {
        required = List.copyOf(required);
        anyOf = List.copyOf(anyOf);
    }

    /** Left out when any of these is off. */
    public static MixinGate when(String... required) {
        return new MixinGate(List.of(required), List.of());
    }

    /** Also left out when every one of these is off. */
    public MixinGate andAnyOf(String... anyOf) {
        return new MixinGate(this.required, List.of(anyOf));
    }

    /** The path of a switch in the file. */
    public static String path(String section, String key) {
        return section + "." + key;
    }

    boolean isOff(StartupConfigFile file) {
        return this.required.stream().anyMatch(file::isOff) || !this.anyOf.isEmpty() && this.anyOf.stream().allMatch(file::isOff);
    }

    /** Every switch it names. */
    public Stream<String> paths() {
        return Stream.concat(this.required.stream(), this.anyOf.stream());
    }
}
