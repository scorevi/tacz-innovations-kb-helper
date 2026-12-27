package net.scorevi.tacz_innovations_kbhelper.tiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.network.DataType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.BufferedReader;
import java.util.Map;
import java.util.Optional;

/**
 * Read-only bridge that returns the raw JSON for a TaCZ attachment data file.
 *
 * <p>The KubeJS addon uses this to read special attachment modifiers (such as Explosion,
 * movement speed, and recoil push) that are not exposed through TaCZ's runtime getters.
 * The lookup reads TaCZ's already loaded network cache first, then falls back to the
 * server resource manager using TaCZ's own attachment data file path.</p>
 */
public final class AttachmentDataJsonReader {

    private static final FileToIdConverter ATTACHMENT_CONVERTER = FileToIdConverter.json("data/attachments");

    private AttachmentDataJsonReader() {
    }

    public static String readRawAttachmentDataJson(String attachmentId) {
        if (attachmentId == null || attachmentId.isBlank()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(attachmentId);
        if (id == null) {
            return null;
        }
        String cached = readNetworkCache(id);
        if (cached != null) {
            return cached;
        }
        return readResourceJson(id);
    }

    private static String readNetworkCache(ResourceLocation id) {
        try {
            CommonAssetsManager manager = CommonAssetsManager.getInstance();
            if (manager == null) {
                return null;
            }
            Map<ResourceLocation, String> dataMap = manager.getNetworkCache().get(DataType.ATTACHMENT_DATA);
            if (dataMap == null) {
                return null;
            }
            String raw = dataMap.get(id);
            if (raw != null) {
                return raw;
            }
            ResourceLocation dataId = dataId(id);
            if (dataId != null) {
                raw = dataMap.get(dataId);
            }
            return raw;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readResourceJson(ResourceLocation id) {
        try {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return null;
            }
            ResourceManager resourceManager = server.getResourceManager();
            ResourceLocation dataId = dataId(id);
            if (dataId != null) {
                String raw = readResource(resourceManager, ATTACHMENT_CONVERTER.idToFile(dataId));
                if (raw != null) {
                    return raw;
                }
            }
            return readResource(resourceManager, ATTACHMENT_CONVERTER.idToFile(id));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readResource(ResourceManager resourceManager, ResourceLocation fileId) {
        Optional<Resource> resource = resourceManager.getResource(fileId);
        if (resource.isEmpty()) {
            return null;
        }
        try (BufferedReader reader = resource.get().openAsReader()) {
            JsonReader jsonReader = new JsonReader(reader);
            jsonReader.setLenient(true);
            JsonElement element = JsonParser.parseReader(jsonReader);
            return element == null ? null : element.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ResourceLocation dataId(ResourceLocation id) {
        String path = id.getPath();
        if (path.endsWith("_data")) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path + "_data");
    }
}
