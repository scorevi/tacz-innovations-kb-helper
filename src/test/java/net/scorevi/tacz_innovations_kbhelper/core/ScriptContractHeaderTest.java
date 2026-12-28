package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ScriptContractHeaderTest {

    private static List<String> scriptHeader(int apiVersion) {
        List<String> lines = new ArrayList<>();
        lines.add("// [TaCZ Innovations] 2.0.0-dev.140 | tacz_central.js (compiled from 49 modules)");
        lines.add("(() => {");
        lines.add("const VERSION = \"2.0.0-dev.140\"");
        lines.add("const KB_COMPANION_MOD_ID = \"tacz_innovations_kbhelper\"");
        lines.add("const KB_COMPANION_API_VERSION = " + apiVersion);
        lines.add("function kbCompanionIsLoaded() {");
        return lines;
    }

    @Test
    void matchesHeaderAndApiVersion() {
        assertTrue(ScriptContractHeader.matches(scriptHeader(1), 1));
        assertEquals(1, ScriptContractHeader.findApiVersion(scriptHeader(1)));
    }

    @Test
    void rejectsMismatchedApiVersion() {
        assertFalse(ScriptContractHeader.matches(scriptHeader(2), 1));
        assertEquals(2, ScriptContractHeader.findApiVersion(scriptHeader(2)));
    }

    @Test
    void rejectsMissingHeader() {
        List<String> lines = scriptHeader(1);
        lines.set(0, "// not the addon");
        assertFalse(ScriptContractHeader.matches(lines, 1));
    }

    @Test
    void rejectsMissingOrMalformedConstant() {
        List<String> noConstant = new ArrayList<>();
        noConstant.add("// [TaCZ Innovations] bundle");
        noConstant.add("const OTHER = 1");
        assertFalse(ScriptContractHeader.matches(noConstant, 1));
        assertEquals(-1, ScriptContractHeader.findApiVersion(noConstant));

        List<String> malformed = new ArrayList<>();
        malformed.add("// [TaCZ Innovations] bundle");
        malformed.add("const KB_COMPANION_API_VERSION = nope");
        assertFalse(ScriptContractHeader.matches(malformed, 1));
        assertEquals(-1, ScriptContractHeader.findApiVersion(malformed));
    }

    @Test
    void ignoresConstantBeyondScanWindow() {
        List<String> lines = new ArrayList<>();
        lines.add("// [TaCZ Innovations] bundle");
        for (int i = 0; i < ScriptContractHeader.MAX_SCAN_LINES; i++) {
            lines.add("// padding " + i);
        }
        lines.add("const KB_COMPANION_API_VERSION = 1");
        assertFalse(ScriptContractHeader.matches(lines, 1));
    }

    @Test
    void rejectsNullAndEmptyInputs() {
        assertFalse(ScriptContractHeader.matches(null, 1));
        assertFalse(ScriptContractHeader.matches(List.of(), 1));
        assertFalse(ScriptContractHeader.matches(scriptHeader(1), 0));
        assertEquals(-1, ScriptContractHeader.findApiVersion(null));
    }
}
