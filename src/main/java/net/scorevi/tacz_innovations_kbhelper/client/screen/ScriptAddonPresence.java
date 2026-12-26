package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.scorevi.tacz_innovations_kbhelper.core.AddonPresence;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client-safe detection of the KubeJS script addon.
 *
 * <p>While a server/connection is active, trusts the in-memory handshake flag set by KubeJS
 * (remote clients stay hidden because KubeJS runs server-side and server config editing is
 * disabled there). On the title screen, falls back to a bounded filesystem scan for the
 * compiled {@code tacz_central.js} banner, requiring the {@code kubejs} mod to be loaded.
 * Intentionally uncached; callers evaluate once per screen instance.</p>
 */
public final class ScriptAddonPresence {

    private static final String KUBEJS_MOD_ID = "kubejs";
    private static final String BUNDLE_FILE_NAME = "tacz_central.js";
    private static final String ADDON_HEADER_PREFIX = "// [TaCZ Innovations]";
    private static final int MAX_SCAN_DEPTH = 4;
    private static final int MAX_SCAN_FILES = 256;

    private ScriptAddonPresence() {
    }

    public static boolean isScriptAddonPresent() {
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null && minecraft.getConnection() != null) {
                return AddonPresence.isActive();
            }
            if (ServerLifecycleHooks.getCurrentServer() != null) {
                return AddonPresence.isActive();
            }
        } catch (Throwable ignored) {
        }
        return detectFromFilesystem();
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
                            && hasAddonHeader(entry)) {
                        return true;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return false;
    }

    private static boolean hasAddonHeader(Path file) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String firstLine = reader.readLine();
            return firstLine != null && firstLine.startsWith(ADDON_HEADER_PREFIX);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
