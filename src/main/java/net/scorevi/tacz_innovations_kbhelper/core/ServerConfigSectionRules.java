package net.scorevi.tacz_innovations_kbhelper.core;

import java.util.List;

/**
 * Pure classification of companion server-config sections that are applied by the KubeJS
 * script addon. Used to hide script-dependent server categories/buttons when the addon is
 * absent while keeping companion-only root settings visible.
 */
public final class ServerConfigSectionRules {

    private ServerConfigSectionRules() {
    }

    public static boolean isScriptAddonSection(String pathFirst) {
        return "unfusedGuns".equals(pathFirst) || "prefusedGuns".equals(pathFirst);
    }

    public static boolean isScriptAddonPath(List<String> path) {
        return path != null && !path.isEmpty() && isScriptAddonSection(path.get(0));
    }
}
