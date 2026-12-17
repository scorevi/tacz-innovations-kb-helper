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

class KitbashExtParserTest {

    @Test
    void absentKitbashReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(null, null, 10);
        assertSame(KitbashExt.NONE, parsed);
        assertTrue(parsed.isPassThrough());
        assertNull(parsed.ammoCapacityBonus());
    }

    @Test
    void absentExtReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(null, 5, 10);
        assertSame(KitbashExt.NONE, parsed);
        assertTrue(parsed.isPassThrough());
        assertFalse(parsed.hasAmmoCapacityBonus());
    }

    @Test
    void emptyExtWithVersionOneAndNoBonusReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(1, null, 10);
        assertSame(KitbashExt.NONE, parsed);
        assertTrue(parsed.isPassThrough());
    }

    @Test
    void missingVersionReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(null, 25, 100);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void versionZeroReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(0, 25, 100);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void versionTwoReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(2, 25, 100);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void versionNinetyNineReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(99, 25, 100);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void negativeVersionReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(-1, 25, 100);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void absentBonusReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(1, null, 10);
        assertTrue(parsed.isPassThrough());
        assertNull(parsed.ammoCapacityBonus());
    }

    @Test
    void zeroBonusReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(1, 0, 10);
        assertSame(KitbashExt.NONE, parsed);
        assertFalse(parsed.hasAmmoCapacityBonus());
    }

    @Test
    void negativeBonusReturnsPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(1, -1, 10);
        assertSame(KitbashExt.NONE, parsed);
        assertFalse(parsed.hasAmmoCapacityBonus());
    }

    @Test
    void positiveBonusIsPreserved() {
        KitbashExt parsed = KitbashExtParser.parse(1, 5, 10);
        assertEquals(1, parsed.version());
        assertEquals(5, parsed.ammoCapacityBonus());
        assertFalse(parsed.isPassThrough());
        assertTrue(parsed.hasAmmoCapacityBonus());
    }

    @Test
    void bonusEqualToCapIsPreserved() {
        KitbashExt parsed = KitbashExtParser.parse(1, 10, 10);
        assertEquals(10, parsed.ammoCapacityBonus());
    }

    @Test
    void bonusAboveCapIsClampedToCap() {
        KitbashExt parsed = KitbashExtParser.parse(1, 11, 10);
        assertEquals(10, parsed.ammoCapacityBonus());
    }

    @Test
    void integerMaxBonusClampsToCap() {
        KitbashExt parsed = KitbashExtParser.parse(1, Integer.MAX_VALUE, 10);
        assertEquals(10, parsed.ammoCapacityBonus());
    }

    @Test
    void integerMaxBonusWithMaxCapIsPreserved() {
        KitbashExt parsed = KitbashExtParser.parse(1, Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, parsed.ammoCapacityBonus());
    }

    @Test
    void zeroCapResolvesBonusToPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(1, 5, 0);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void negativeCapResolvesBonusToPassThrough() {
        KitbashExt parsed = KitbashExtParser.parse(1, 5, -3);
        assertSame(KitbashExt.NONE, parsed);
    }

    @Test
    void parsedDataIsImmutable() {
        assertTrue(Modifier.isFinal(KitbashExt.class.getModifiers()));
        for (Field field : KitbashExt.class.getDeclaredFields()) {
            assertTrue(Modifier.isFinal(field.getModifiers()), "Field must be final: " + field.getName());
        }
        Method[] methods = KitbashExt.class.getDeclaredMethods();
        boolean hasSetter = Arrays.stream(methods)
                .anyMatch(m -> m.getName().startsWith("set") && m.getParameterCount() > 0);
        assertFalse(hasSetter, "KitbashExt must not expose setters");
        KitbashExt instance = new KitbashExt(1, 5);
        assertNull(KitbashExt.NONE.ammoCapacityBonus());
        assertEquals(5, instance.ammoCapacityBonus());
    }
}
