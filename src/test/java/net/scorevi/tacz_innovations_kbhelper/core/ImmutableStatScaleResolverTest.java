package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ImmutableStatScaleResolverTest {

    @Test
    void disabledReturnsPassThrough() {
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(0.5, false, 0.35));
    }

    @Test
    void zeroNegativeNanOrInfiniteMaxReductionReturnsPassThrough() {
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(0.5, true, 0.0));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(0.5, true, -0.2));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(0.5, true, Double.NaN));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(0.5, true, Double.POSITIVE_INFINITY));
    }

    @Test
    void parsedScaleBelowConfigLimitIsPreserved() {
        assertEquals(0.65, ImmutableStatScaleResolver.effectiveScale(0.65, true, 0.35));
    }

    @Test
    void parsedScaleIsClampedWhenConfigLimitLowersReduction() {
        assertEquals(0.90, ImmutableStatScaleResolver.effectiveScale(0.65, true, 0.10));
    }

    @Test
    void invalidParsedScalesReturnPassThrough() {
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(0.0, true, 0.35));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(-0.5, true, 0.35));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(1.0, true, 0.35));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(1.5, true, 0.35));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(Double.NaN, true, 0.35));
        assertEquals(1.0, ImmutableStatScaleResolver.effectiveScale(Double.POSITIVE_INFINITY, true, 0.35));
    }

    @Test
    void configReductionAboveHardLimitIsBounded() {
        assertEquals(0.10, ImmutableStatScaleResolver.effectiveScale(0.05, true, 1.0));
    }

    @Test
    void scaleSecondsMultiplicationAndFloor() {
        assertEquals(0.65f, ImmutableStatScaleResolver.scaleSeconds(1.0f, 0.65), 0.00001f);
        assertEquals(0.05f, ImmutableStatScaleResolver.scaleSeconds(0.06f, 0.5), 0.00001f);
        assertEquals(0.001f, ImmutableStatScaleResolver.scaleSeconds(0.001f, 0.1), 0.00001f);
        assertEquals(0.04f, ImmutableStatScaleResolver.scaleSeconds(0.04f, 0.5), 0.00001f);
    }

    @Test
    void scaleSecondsPassThroughCases() {
        assertEquals(1.0f, ImmutableStatScaleResolver.scaleSeconds(1.0f, 1.0), 0.00001f);
        assertEquals(1.0f, ImmutableStatScaleResolver.scaleSeconds(1.0f, 0.0), 0.00001f);
        assertEquals(1.0f, ImmutableStatScaleResolver.scaleSeconds(1.0f, -0.5), 0.00001f);
        assertEquals(1.0f, ImmutableStatScaleResolver.scaleSeconds(1.0f, Double.NaN), 0.00001f);
        assertEquals(0.0f, ImmutableStatScaleResolver.scaleSeconds(0.0f, 0.5), 0.00001f);
        assertEquals(-1.0f, ImmutableStatScaleResolver.scaleSeconds(-1.0f, 0.5), 0.00001f);
        assertEquals(Float.NaN, ImmutableStatScaleResolver.scaleSeconds(Float.NaN, 0.5));
        assertEquals(Float.POSITIVE_INFINITY,
                ImmutableStatScaleResolver.scaleSeconds(Float.POSITIVE_INFINITY, 0.5));
    }

    @Test
    void scaleMillisMultiplicationAndFloor() {
        assertEquals(650L, ImmutableStatScaleResolver.scaleMillis(1000L, 0.65));
        assertEquals(50L, ImmutableStatScaleResolver.scaleMillis(60L, 0.5));
        assertEquals(1L, ImmutableStatScaleResolver.scaleMillis(1L, 0.1));
        assertEquals(40L, ImmutableStatScaleResolver.scaleMillis(40L, 0.5));
    }

    @Test
    void scaleMillisPassThroughCases() {
        assertEquals(1000L, ImmutableStatScaleResolver.scaleMillis(1000L, 1.0));
        assertEquals(1000L, ImmutableStatScaleResolver.scaleMillis(1000L, 0.0));
        assertEquals(1000L, ImmutableStatScaleResolver.scaleMillis(1000L, Double.NaN));
        assertEquals(0L, ImmutableStatScaleResolver.scaleMillis(0L, 0.5));
        assertEquals(-1L, ImmutableStatScaleResolver.scaleMillis(-1L, 0.5));
    }

    @Test
    void scaleMillisHandlesHugeInputWithoutWrapping() {
        long result = ImmutableStatScaleResolver.scaleMillis(Long.MAX_VALUE, 0.5);
        assertEquals(Long.MAX_VALUE / 2 + 1, result);
        long nearOne = ImmutableStatScaleResolver.scaleMillis(Long.MAX_VALUE, 0.999999);
        org.junit.jupiter.api.Assertions.assertTrue(nearOne > 0L);
    }
}
