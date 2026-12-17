package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

class MagazineCapacityExtParserTest {

    private static MagazineCapacityExt parsed(double percent) {
        return MagazineCapacityExtParser.parse(1, percent, 1.0);
    }

    @Test
    void absentVersionReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(null, 0.15, 1.0));
    }

    @Test
    void versionZeroReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(0, 0.15, 1.0));
    }

    @Test
    void versionTwoReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(2, 0.15, 1.0));
    }

    @Test
    void negativeVersionReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(-1, 0.15, 1.0));
    }

    @Test
    void absentPercentReturnsPassThrough() {
        MagazineCapacityExt parsed = MagazineCapacityExtParser.parse(1, null, 1.0);
        assertSame(MagazineCapacityExt.NONE, parsed);
        assertTrue(parsed.isPassThrough());
        assertNull(parsed.capacityPercent());
    }

    @Test
    void zeroPercentReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, 0.0, 1.0));
    }

    @Test
    void negativePercentReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, -0.15, 1.0));
    }

    @Test
    void nanPercentReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, Double.NaN, 1.0));
    }

    @Test
    void infinitePercentReturnsPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, Double.POSITIVE_INFINITY, 1.0));
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, Double.NEGATIVE_INFINITY, 1.0));
    }

    @Test
    void positivePercentIsPreserved() {
        MagazineCapacityExt parsed = parsed(0.15);
        assertEquals(1, parsed.version());
        assertEquals(0.15, parsed.capacityPercent());
        assertFalse(parsed.isPassThrough());
        assertTrue(parsed.hasCapacityPercent());
    }

    @Test
    void percentEqualCapIsPreserved() {
        MagazineCapacityExt parsed = MagazineCapacityExtParser.parse(1, 1.0, 1.0);
        assertEquals(1.0, parsed.capacityPercent());
    }

    @Test
    void percentAboveCapIsClampedToCap() {
        MagazineCapacityExt parsed = MagazineCapacityExtParser.parse(1, 2.5, 1.0);
        assertEquals(1.0, parsed.capacityPercent());
    }

    @Test
    void hugeFinitePercentClampsToCapWithoutOverflow() {
        MagazineCapacityExt parsed = MagazineCapacityExtParser.parse(1, Double.MAX_VALUE, 10.0);
        assertEquals(10.0, parsed.capacityPercent());
    }

    @Test
    void zeroCapResolvesToPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, 0.15, 0.0));
    }

    @Test
    void negativeCapResolvesToPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, 0.15, -1.0));
    }

    @Test
    void nanCapResolvesToPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, 0.15, Double.NaN));
    }

    @Test
    void infiniteCapResolvesToPassThrough() {
        assertSame(MagazineCapacityExt.NONE, MagazineCapacityExtParser.parse(1, 0.15, Double.POSITIVE_INFINITY));
    }

    @Test
    void parsedDataIsImmutable() {
        assertTrue(Modifier.isFinal(MagazineCapacityExt.class.getModifiers()));
        for (Field field : MagazineCapacityExt.class.getDeclaredFields()) {
            assertTrue(Modifier.isFinal(field.getModifiers()), "Field must be final: " + field.getName());
        }
        Method[] methods = MagazineCapacityExt.class.getDeclaredMethods();
        boolean hasSetter = Arrays.stream(methods)
                .anyMatch(m -> m.getName().startsWith("set") && m.getParameterCount() > 0);
        assertFalse(hasSetter, "MagazineCapacityExt must not expose setters");
    }
}
