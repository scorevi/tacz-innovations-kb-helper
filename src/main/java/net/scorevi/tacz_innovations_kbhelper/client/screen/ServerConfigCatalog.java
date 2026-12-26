package net.scorevi.tacz_innovations_kbhelper.client.screen;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.ConfigDisplayNames;
import net.scorevi.tacz_innovations_kbhelper.core.ServerConfigSectionRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ServerConfigCatalog {

    public record Entry(String label, ModConfigSpec.ConfigValue<?> value, ModConfigSpec.ValueSpec spec,
                        Object defaultValue, String comment, Object min, Object max) {
    }

    public record Category(String label, List<Entry> entries) {
    }

    private ServerConfigCatalog() {
    }

    public static List<Category> build() {
        return build(true);
    }

    public static List<Category> build(boolean scriptAddonPresent) {
        List<Category> categories = new ArrayList<>();
        if (Config.SPEC == null) {
            return categories;
        }
        List<Entry> rootEntries = new ArrayList<>();
        List<Category> subCategories = new ArrayList<>();
        Map<String, Object> root = Config.SPEC.getValues().valueMap();
        for (Map.Entry<String, Object> mapEntry : root.entrySet()) {
            String key = mapEntry.getKey();
            Object value = mapEntry.getValue();
            if (value instanceof ModConfigSpec.ConfigValue<?> configValue) {
                rootEntries.add(buildEntry(friendlyLabel("", key), configValue));
            } else if (value instanceof UnmodifiableConfig subConfig) {
                String label = ConfigDisplayNames.prettifyKey(key);
                List<Entry> entries = new ArrayList<>();
                collectEntries(key, subConfig, entries, subCategories);
                if (!entries.isEmpty()) {
                    subCategories.add(new Category(label, entries));
                }
            }
        }
        if (!rootEntries.isEmpty()) {
            categories.add(new Category("General", rootEntries));
        }
        categories.addAll(subCategories);
        if (scriptAddonPresent) {
            return categories;
        }
        List<Category> filtered = new ArrayList<>();
        for (Category category : categories) {
            List<Entry> kept = new ArrayList<>();
            for (Entry entry : category.entries()) {
                if (!ServerConfigSectionRules.isScriptAddonPath(entry.value().getPath())) {
                    kept.add(entry);
                }
            }
            if (!kept.isEmpty()) {
                filtered.add(new Category(category.label(), kept));
            }
        }
        return filtered;
    }

    private static void collectEntries(String section, UnmodifiableConfig config, List<Entry> entries,
                                       List<Category> extraCategories) {
        for (Map.Entry<String, Object> mapEntry : config.valueMap().entrySet()) {
            String key = mapEntry.getKey();
            Object value = mapEntry.getValue();
            if (value instanceof ModConfigSpec.ConfigValue<?> configValue) {
                entries.add(buildEntry(friendlyLabel(section, key), configValue));
            } else if (value instanceof UnmodifiableConfig subConfig) {
                String nestedSection = section.isEmpty() ? key : section + "." + key;
                String label = ConfigDisplayNames.prettifyKey(key);
                List<Entry> subEntries = new ArrayList<>();
                collectEntries(nestedSection, subConfig, subEntries, extraCategories);
                if (!subEntries.isEmpty()) {
                    extraCategories.add(new Category(label, subEntries));
                }
            }
        }
    }

    private static String friendlyLabel(String section, String key) {
        return switch (section + "." + key) {
            case ".enableAmmoCapacityBonus" -> "Enable Ammo Capacity Bonus";
            case ".maxAmmoCapacityBonus" -> "Max Ammo Capacity Bonus";
            case ".enableMagazineCapacityBonus" -> "Enable Magazine Capacity Bonus";
            case ".maxMagazineCapacityBonusPercent" -> "Max Magazine Capacity Bonus";
            case ".enableMagazineTierOverride" -> "Enable Magazine Tier Override";
            case ".maxMagazineTierOverride" -> "Max Magazine Tier Override";
            case ".enableImmutableStatBonus" -> "Enable Handling Stat Bonus";
            case ".maxReloadTimeReduction" -> "Max Reload Time Reduction";
            case ".maxBoltTimeReduction" -> "Max Bolt Time Reduction";
            case ".maxSprintTimeReduction" -> "Max Sprint Time Reduction";
            case ".maxDrawTimeReduction" -> "Max Draw Time Reduction";
            case "unfusedGuns.enabled" -> "Enable Unfused (UF) Guns";
            case "unfusedGuns.markerPrefix" -> "UF Serial Prefix";
            case "unfusedGuns.bonusPercentMin" -> "UF Min Baked Bonus";
            case "unfusedGuns.bonusPercentMax" -> "UF Max Baked Bonus";
            case "prefusedGuns.enabled" -> "Enable Pre-Fused (PF) Guns";
            case "prefusedGuns.chance" -> "PF Roll Chance";
            case "prefusedGuns.markerPrefix" -> "PF Serial Prefix";
            case "prefusedGuns.maxFusionCap" -> "PF Max Fusion Level";
            case "prefusedGuns.dragonHeadXpCost" -> "Dragon Head XP Cost";
            case "prefusedGuns.bonusPercentMin" -> "PF Min Baked Bonus";
            case "prefusedGuns.bonusPercentMax" -> "PF Max Baked Bonus";
            default -> ConfigDisplayNames.prettifyKey(key);
        };
    }

    private static Entry buildEntry(String label, ModConfigSpec.ConfigValue<?> configValue) {
        ModConfigSpec.ValueSpec spec = configValue.getSpec();
        Object defaultValue = spec.getDefault();
        Object min = null;
        Object max = null;
        try {
            ModConfigSpec.Range<?> range = spec.getRange();
            if (range != null) {
                min = range.getMin();
                max = range.getMax();
            }
        } catch (Throwable ignored) {
        }
        String comment = spec.getComment();
        if (comment != null) {
            comment = comment.replace("\r\n", " ").replace('\n', ' ').trim();
        }
        return new Entry(label, configValue, spec, defaultValue, comment, min, max);
    }

    public static Object readValue(Entry entry) {
        if (Config.SPEC != null && Config.SPEC.isLoaded()) {
            try {
                Object value = entry.value().get();
                if (value != null) {
                    return value;
                }
            } catch (Throwable ignored) {
            }
        }
        return entry.defaultValue();
    }

    public static boolean isLootAffecting(Entry entry) {
        List<String> path = entry.value().getPath();
        if (path.size() < 2) {
            return false;
        }
        String section = path.get(0);
        String key = path.get(path.size() - 1);
        if (!"unfusedGuns".equals(section) && !"prefusedGuns".equals(section)) {
            return false;
        }
        return "enabled".equals(key)
                || "markerPrefix".equals(key)
                || "chance".equals(key)
                || "bonusPercentMin".equals(key)
                || "bonusPercentMax".equals(key);
    }
}
