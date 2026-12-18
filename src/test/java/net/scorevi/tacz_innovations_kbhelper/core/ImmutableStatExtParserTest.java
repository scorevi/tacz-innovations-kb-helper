package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

class ImmutableStatExtParserTest {

    private static ImmutableStatExt parse(Double reload, Double bolt, Double sprint, Double draw) {
        return ImmutableStatExtParser.parse(1, reload, bolt, sprint, draw);
    }

    @Test
    void absentVersionReturnsPassThrough() {
        assertSame(ImmutableStatExt.NONE, ImmutableStatExtParser.parse(null, 0.65, 0.7, 0.65, 0.7));
    }

    @Test
    void versionZeroReturnsPassThrough() {
        assertSame(ImmutableStatExt.NONE, ImmutableStatExtParser.parse(0, 0.65, 0.7, 0.65, 0.7));
    }

    @Test
    void versionTwoReturnsPassThrough() {
        assertSame(ImmutableStatExt.NONE, ImmutableStatExtParser.parse(2, 0.65, 0.7, 0.65, 0.7));
    }

    @Test
    void negativeVersionReturnsPassThrough() {
        assertSame(ImmutableStatExt.NONE, ImmutableStatExtParser.parse(-1, 0.65, 0.7, 0.65, 0.7));
    }

    @Test
    void integerMaxVersionReturnsPassThrough() {
        assertSame(ImmutableStatExt.NONE,
                ImmutableStatExtParser.parse(Integer.MAX_VALUE, 0.65, 0.7, 0.65, 0.7));
    }

    @Test
    void allFieldsAbsentReturnsPassThrough() {
        ImmutableStatExt parsed = parse(null, null, null, null);
        assertSame(ImmutableStatExt.NONE, parsed);
        assertTrue(parsed.isPassThrough());
        assertEquals(1.0, parsed.reloadTimeScale());
        assertEquals(1.0, parsed.boltTimeScale());
        assertEquals(1.0, parsed.sprintTimeScale());
        assertEquals(1.0, parsed.drawTimeScale());
    }

    @Test
    void zeroValuesReturnPassThrough() {
        assertSame(ImmutableStatExt.NONE, parse(0.0, 0.0, 0.0, 0.0));
    }

    @Test
    void negativeValuesReturnPassThrough() {
        assertSame(ImmutableStatExt.NONE, parse(-0.5, -1.0, -0.01, -2.0));
    }

    @Test
    void valuesAtOrAboveOneReturnPassThrough() {
        assertSame(ImmutableStatExt.NONE, parse(1.0, 1.0, 1.0, 1.0));
        assertSame(ImmutableStatExt.NONE, parse(1.5, 2.0, Double.MAX_VALUE, 1.0001));
    }

    @Test
    void nanAndInfiniteValuesReturnPassThrough() {
        assertSame(ImmutableStatExt.NONE, parse(Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY, Double.NaN));
    }

    @Test
    void validScalesArePreserved() {
        ImmutableStatExt parsed = parse(0.65, 0.70, 0.65, 0.70);
        assertEquals(1, parsed.version());
        assertEquals(0.65, parsed.reloadTimeScale());
        assertEquals(0.70, parsed.boltTimeScale());
        assertEquals(0.65, parsed.sprintTimeScale());
        assertEquals(0.70, parsed.drawTimeScale());
        assertFalse(parsed.isPassThrough());
    }

    @Test
    void partialExtKeepsPresentFieldAndDefaultsOthers() {
        ImmutableStatExt parsed = parse(0.85, null, 0.90, null);
        assertEquals(0.85, parsed.reloadTimeScale());
        assertEquals(1.0, parsed.boltTimeScale());
        assertEquals(0.90, parsed.sprintTimeScale());
        assertEquals(1.0, parsed.drawTimeScale());
        assertFalse(parsed.isPassThrough());
    }

    @Test
    void scalesBelowFloorAreClampedToFloor() {
        ImmutableStatExt parsed = parse(0.01, 0.0, 0.09, 0.10);
        assertEquals(ImmutableStatExtParser.MIN_SCALE, parsed.reloadTimeScale());
        assertEquals(1.0, parsed.boltTimeScale());
        assertEquals(ImmutableStatExtParser.MIN_SCALE, parsed.sprintTimeScale());
        assertEquals(ImmutableStatExtParser.MIN_SCALE, parsed.drawTimeScale());
    }

    @Test
    void nearOneScaleIsKept() {
        ImmutableStatExt parsed = parse(0.9999, null, null, null);
        assertEquals(0.9999, parsed.reloadTimeScale());
        assertFalse(parsed.isPassThrough());
    }

    @Test
    void scaleForMapsEachKind() {
        ImmutableStatExt parsed = parse(0.5, 0.6, 0.7, 0.8);
        assertEquals(0.5, parsed.scaleFor(ImmutableStatKind.RELOAD_TIME));
        assertEquals(0.6, parsed.scaleFor(ImmutableStatKind.BOLT_TIME));
        assertEquals(0.7, parsed.scaleFor(ImmutableStatKind.SPRINT_TIME));
        assertEquals(0.8, parsed.scaleFor(ImmutableStatKind.DRAW_TIME));
        assertEquals(1.0, parsed.scaleFor(null));
        assertEquals(1.0, ImmutableStatExt.NONE.scaleFor(ImmutableStatKind.RELOAD_TIME));
    }

    @Test
    void parsedDataIsImmutable() {
        assertTrue(Modifier.isFinal(ImmutableStatExt.class.getModifiers()));
        for (Field field : ImmutableStatExt.class.getDeclaredFields()) {
            assertTrue(Modifier.isFinal(field.getModifiers()), "Field must be final: " + field.getName());
        }
        Method[] methods = ImmutableStatExt.class.getDeclaredMethods();
        boolean hasSetter = Arrays.stream(methods)
                .anyMatch(m -> m.getName().startsWith("set") && m.getParameterCount() > 0);
        assertFalse(hasSetter, "ImmutableStatExt must not expose setters");
    }
}
