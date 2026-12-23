package com.mysticalagricultureexpanded.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A GameTest: a {@code public static void} method taking a {@code GameTestHelper}, in a class listed in
 * {@link ModGameTests#SUITES}. It runs in an empty 8 by 6 by 8 area and has to call {@code helper.succeed()} (or one of
 * the {@code succeedWhen} methods) within {@link #maxTicks}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ModGameTest {
    int maxTicks() default 100;

    /**
     * Config values the test runs with, as {@code "Section.option=value"}. Tests with the same ones run together,
     * apart from the others, with the values set for them only.
     */
    String[] config() default { };

    /**
     * Runs the test on its own, after or before the others, for one whose machines reach past its area and would
     * touch (or be touched by) the tests next to it.
     */
    boolean alone() default false;
}
