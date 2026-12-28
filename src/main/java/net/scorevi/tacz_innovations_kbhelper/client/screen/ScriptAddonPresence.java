package net.scorevi.tacz_innovations_kbhelper.client.screen;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.scorevi.tacz_innovations_kbhelper.core.AddonPresence;
import net.scorevi.tacz_innovations_kbhelper.core.CompanionContract;
import net.scorevi.tacz_innovations_kbhelper.core.ScriptContractHeader;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Client-safe detection of the KubeJS script addon.
 *
 * <p>While a server/connection is active, trusts the in-memory handshake flag set by KubeJS
 * (remote clients stay hidden because KubeJS runs server-side and server config editing is
 * disabled there). On the title screen, falls back to a bounded filesystem scan for the
 * compiled {@code tacz_central.js} banner, requiring the {@code kubejs} mod to be loaded and
 * the script's {@code KB_COMPANION_API_VERSION} to match {@link CompanionContract#API_VERSION}.
 * Intentionally uncached; callers evaluate once per screen instance.</p>
 */
public final class ScriptAddonPresence {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicBoolean ABSENCE_LOGGED = new AtomicBoolean(false);
    private static final String KUBEJS_MOD_ID = "kubejs";
    private static final String BUNDLE_FILE_NAME = "tacz_central.js";
    private static final int MAX_SCAN_DEPTH = 4;
    private static final int MAX_SCAN_FILES = 256;

    private ScriptAddonPresence() {
    }

    public static boolean isScriptAddonPresent() {
        boolean present;
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null && minecraft.getConnection() != null) {
                present = AddonPresence.isActive();
                logAbsenceOnce(present);
                return present;
            }
            if (ServerLifecycleHooks.getCurrentServer() != null) {
                present = AddonPresence.isActive();
                logAbsenceOnce(present);
                return present;
            }
        } catch (Throwable ignored) {
        }
        present = detectFromFilesystem();
        logAbsenceOnce(present);
        return present;
    }

    private static void logAbsenceOnce(boolean present) {
        if (present || !ABSENCE_LOGGED.compareAndSet(false, true)) {
            return;
        }
        LOGGER.info("TaCZ Innovations script addon not detected or its contract API does not match companion API v{}; script-only config sections stay hidden.",
                CompanionContract.API_VERSION);
    }

    static boolean detectFromFilesystem() {
        try {
            if (!ModList.get().isLoaded(KUBEJS_MOD_ID)) {
                return false;
            }
            Path serverScripts = FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("server_scripts");
            if (!Files.isDirectory(serverScripts)) {
                return false;
            }
            int[] remainingFiles = {MAX_SCAN_FILES};
            return scan(serverScripts, 0, remainingFiles);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean scan(Path dir, int depth, int[] remainingFiles) {
        if (depth > MAX_SCAN_DEPTH || remainingFiles[0] <= 0) {
            return false;
        }
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(dir)) {
            for (Path entry : entries) {
                if (remainingFiles[0]-- <= 0) {
                    return false;
                }
                try {
                    if (Files.isDirectory(entry)) {
                        if (scan(entry, depth + 1, remainingFiles)) {
                            return true;
                        }
                    } else if (Files.isRegularFile(entry)
                            && BUNDLE_FILE_NAME.equals(entry.getFileName().toString())
                            && hasCompatibleAddonHeader(entry)) {
                        return true;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return false;
    }

    private static boolean hasCompatibleAddonHeader(Path file) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<String> lines = new ArrayList<>();
            for (int i = 0; i < ScriptContractHeader.MAX_SCAN_LINES; i++) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                lines.add(line);
            }
            return ScriptContractHeader.matches(lines, CompanionContract.API_VERSION);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
