package net.scorevi.tacz_innovations_kbhelper.client.screen;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.ConfigDisplayNames;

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
                rootEntries.add(buildEntry(ConfigDisplayNames.prettifyKey(key), configValue));
            } else if (value instanceof UnmodifiableConfig subConfig) {
                String label = ConfigDisplayNames.prettifyKey(key);
                List<Entry> entries = new ArrayList<>();
                collectEntries(subConfig, entries, subCategories);
                if (!entries.isEmpty()) {
                    subCategories.add(new Category(label, entries));
                }
            }
        }
        if (!rootEntries.isEmpty()) {
            categories.add(new Category("General", rootEntries));
        }
        categories.addAll(subCategories);
        return categories;
    }

    private static void collectEntries(UnmodifiableConfig config, List<Entry> entries,
                                       List<Category> extraCategories) {
        for (Map.Entry<String, Object> mapEntry : config.valueMap().entrySet()) {
            String key = mapEntry.getKey();
            Object value = mapEntry.getValue();
            if (value instanceof ModConfigSpec.ConfigValue<?> configValue) {
                entries.add(buildEntry(ConfigDisplayNames.prettifyKey(key), configValue));
            } else if (value instanceof UnmodifiableConfig subConfig) {
                String label = ConfigDisplayNames.prettifyKey(key);
                List<Entry> subEntries = new ArrayList<>();
                collectEntries(subConfig, subEntries, extraCategories);
                if (!subEntries.isEmpty()) {
                    extraCategories.add(new Category(label, subEntries));
                }
            }
        }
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
}
