package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class DiagramRebaseTest {

    @Test
    void damageRowUsesAttachmentTotalAsBaseAndAddonDeltaOnly() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.98, 1.0, 53.0,
                "102.00 §a(+53.00)", "102.00 §c(53.00)", "102.00");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.98, 1.0, 55.03,
                "104.03 §a(+55.03)", "104.03 §c(55.03)", "104.03");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, null);

        assertEquals(1.0, result.defaultPercent());
        assertEquals(0.0, result.modifierPercent());
        assertEquals(2.03, result.modifier(), 0.001);
        assertEquals("104.03 §a(+2.03)", result.positivelyString());
        assertEquals("104.03 §c(2.03)", result.negativeString());
        assertEquals("104.03", result.defaultString());
    }

    @Test
    void damageRowBelowSaturationKeepsScaledDeltaBar() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.6, 0.2, 10.0,
                "40.00 §a(+10.00)", "40.00 §c(10.00)", "40.00");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.6, 0.2406, 12.03,
                "42.03 §a(+12.03)", "42.03 §c(12.03)", "42.03");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, null);

        assertEquals(0.8, result.defaultPercent());
        assertEquals(0.0406, result.modifierPercent(), 1e-9);
        assertEquals(2.03, result.modifier(), 0.001);
        assertEquals("42.03 §a(+2.03)", result.positivelyString());
    }

    @Test
    void armorIgnoreClampOverrideProducesZeroAddonDelta() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.75, 1.0, 1.25,
                "200.0% §a(+125.0%)", "200.0% §c(125.0%)", "200.0%");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.75, 0.25, 0.25,
                "100.0% §a(+25.0%)", "100.0% §c(25.0%)", "100.0%");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, 0.25);

        assertEquals(1.0, result.defaultPercent());
        assertEquals(0.0, result.modifierPercent());
        assertEquals(0.0, result.modifier());
        assertEquals("100.0%", result.defaultString());
        assertEquals("100.0% §a(+25.0%)", result.positivelyString());
        assertEquals("100.0% §c(25.0%)", result.negativeString());
    }

    @Test
    void armorIgnorePercentDeltaFormatsWithPercentSuffix() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.75, 0.1, 0.1,
                "85.0% §a(+10.0%)", "85.0% §c(10.0%)", "85.0%");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.75, 0.2, 0.2,
                "95.0% §a(+20.0%)", "95.0% §c(20.0%)", "95.0%");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, null);

        assertEquals(0.85, result.defaultPercent());
        assertEquals(0.1, result.modifierPercent(), 1e-9);
        assertEquals(0.1, result.modifier(), 1e-9);
        assertEquals("95.0% §a(+10.0%)", result.positivelyString());
        assertEquals("95.0% §c(10.0%)", result.negativeString());
    }

    @Test
    void negativeWeightDeltaUsesImprovementTemplate() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.13, 0.145905, 2.9181,
                "5.52kg §c(+2.92)", "5.52kg §a(2.92)", "5.52kg");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.13, 0.1425, 2.85,
                "5.45kg §c(+2.85)", "5.45kg §a(2.85)", "5.45kg");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, null);

        assertEquals(0.275905, result.defaultPercent(), 1e-9);
        assertEquals(-0.003405, result.modifierPercent(), 1e-9);
        assertEquals(-0.0681, result.modifier(), 1e-9);
        assertEquals("5.45kg §c(-0.07)", result.positivelyString());
        assertEquals("5.45kg §a(-0.07)", result.negativeString());
    }

    @Test
    void templateWithUnusedPlusMinusCombinationStillParses() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.5, -0.1, -0.05,
                "unused", "unused", "0.20s");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.5, -0.06, -0.02,
                "0.22s §c(+-0.03)", "0.22s §a(-0.03)", "0.22s");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, null);

        assertEquals(0.03, result.modifier(), 1e-9);
        assertEquals("0.22s §c(+0.03)", result.positivelyString());
        assertEquals("0.22s §a(0.03)", result.negativeString());
    }

    @Test
    void subPrecisionDeltaCollapsesToDefaultString() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.4, 0.2, 1.0,
                "x2.00 §a(+1.00)", "x2.00 §c(1.00)", "x2.00");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.4, 0.2008, 1.004,
                "x2.00 §a(+1.00)", "x2.00 §c(1.00)", "x2.00");

        DiagramRebase.Result result = DiagramRebase.rebase(clean, live, null);

        assertEquals(0.6, result.defaultPercent(), 1e-9);
        assertEquals(0.0, result.modifierPercent());
        assertEquals(0.0, result.modifier());
        assertEquals("x2.00", result.defaultString());
    }

    @Test
    void invalidTemplatesFallBackToNull() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.5, 0.1, 5.0, "clean", "clean", "20.00");
        DiagramRebase.Row liveNoParens = new DiagramRebase.Row(
                0.5, 0.2, 10.0, "20.00", "20.00", "20.00");
        DiagramRebase.Row liveNullTemplate = new DiagramRebase.Row(
                0.5, 0.2, 10.0, null, "20.00 §c(10.00)", "20.00");

        assertNull(DiagramRebase.rebase(clean, liveNoParens, null));
        assertNull(DiagramRebase.rebase(clean, liveNullTemplate, null));
    }

    @Test
    void nonFiniteInputsReturnNull() {
        DiagramRebase.Row clean = new DiagramRebase.Row(
                0.5, 0.1, 5.0, "20.00 §a(+5.00)", "20.00 §c(5.00)", "20.00");
        DiagramRebase.Row live = new DiagramRebase.Row(
                0.5, Double.NaN, 10.0, "20.00 §a(+10.00)", "20.00 §c(10.00)", "20.00");

        assertNull(DiagramRebase.rebase(clean, live, null));
    }
}
