package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.api.GunProperties;
import com.tacz.guns.api.modifier.IAttachmentModifier;
import com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams;
import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.core.AddonPresence;
import net.scorevi.tacz_innovations_kbhelper.core.DiagramRebase;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.nbt.KitbashTagReader;
import net.scorevi.tacz_innovations_kbhelper.stat.ImmutableStatBonuses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Mixin(value = GunPropertyDiagrams.class, remap = false)
public abstract class GunPropertyDiagramsMixin {

    private static final class RebaseFrame {
        private final ItemStack stack;
        private final GunData gunData;
        private final AttachmentCacheProperty cleanCache;

        private RebaseFrame(ItemStack stack, GunData gunData, AttachmentCacheProperty cleanCache) {
            this.stack = stack;
            this.gunData = gunData;
            this.cleanCache = cleanCache;
        }
    }

    private static RebaseFrame taczInnovationsKbHelper$diagramFrame;

    @ModifyExpressionValue(
            method = "lambda$draw$3(Lcom/tacz/guns/api/item/IGun;Lnet/minecraft/world/item/ItemStack;IILnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;Lcom/tacz/guns/resource/modifier/AttachmentCacheProperty;Lcom/tacz/guns/resource/index/CommonGunIndex;)V",
            at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getSprintTime()F"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleSprintTime(
            float original, @Local(argsOnly = true) ItemStack stack) {
        try {
            return ImmutableStatBonuses.scaleSeconds(stack, ImmutableStatKind.SPRINT_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }

    @Inject(method = "draw", at = @At("HEAD"), remap = false, require = 0, expect = 1)
    private static void taczInnovationsKbHelper$resetRebaseFrame(
            GuiGraphics graphics, Font font, int x, int y, CallbackInfo ci) {
        taczInnovationsKbHelper$diagramFrame = null;
    }

    @Inject(method = "draw", at = @At("RETURN"), remap = false, require = 0, expect = 1)
    private static void taczInnovationsKbHelper$clearRebaseFrame(
            GuiGraphics graphics, Font font, int x, int y, CallbackInfo ci) {
        taczInnovationsKbHelper$diagramFrame = null;
    }

    @WrapOperation(
            method = "lambda$draw$2",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/api/modifier/IAttachmentModifier;getPropertyDiagramsData(Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/resource/pojo/data/gun/GunData;Lcom/tacz/guns/resource/modifier/AttachmentCacheProperty;)Ljava/util/List;"
            ),
            remap = false,
            require = 0,
            expect = 1
    )
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List<IAttachmentModifier.DiagramsData> taczInnovationsKbHelper$rebasePropertyDiagrams(
            IAttachmentModifier modifier,
            ItemStack gunItem,
            GunData gunData,
            AttachmentCacheProperty cacheProperty,
            Operation<List<IAttachmentModifier.DiagramsData>> original) {
        List<IAttachmentModifier.DiagramsData> liveRows = original.call(modifier, gunItem, gunData, cacheProperty);
        try {
            if (!AddonPresence.isActive()
                    || liveRows == null
                    || liveRows.isEmpty()
                    || !KitbashTagReader.hasKitbashContext(gunItem)) {
                return liveRows;
            }
            AttachmentCacheProperty cleanCache = taczInnovationsKbHelper$cleanCache(gunItem, gunData);
            List<IAttachmentModifier.DiagramsData> cleanRows =
                    modifier.getPropertyDiagramsData(gunItem, gunData, cleanCache);
            if (cleanRows == null || cleanRows.size() != liveRows.size()) {
                return liveRows;
            }
            List<IAttachmentModifier.DiagramsData> rebased = new ArrayList<>(liveRows.size());
            for (int i = 0; i < liveRows.size(); i++) {
                IAttachmentModifier.DiagramsData live = liveRows.get(i);
                IAttachmentModifier.DiagramsData clean = cleanRows.get(i);
                if (live == null || clean == null || !Objects.equals(live.titleKey(), clean.titleKey())) {
                    rebased.add(live);
                    continue;
                }
                Double cleanOverride = taczInnovationsKbHelper$armorIgnoreCleanOverride(
                        modifier, clean, cacheProperty, cleanCache);
                DiagramRebase.Result result = DiagramRebase.rebase(
                        taczInnovationsKbHelper$toRow(clean),
                        taczInnovationsKbHelper$toRow(live),
                        cleanOverride);
                if (result == null) {
                    rebased.add(live);
                    continue;
                }
                rebased.add(new IAttachmentModifier.DiagramsData(
                        result.defaultPercent(),
                        result.modifierPercent(),
                        result.modifier(),
                        live.titleKey(),
                        result.positivelyString(),
                        result.negativeString(),
                        result.defaultString(),
                        live.positivelyBetter()));
            }
            return rebased;
        } catch (Throwable t) {
            return liveRows;
        }
    }

    private static AttachmentCacheProperty taczInnovationsKbHelper$cleanCache(ItemStack gunItem, GunData gunData) {
        RebaseFrame frame = taczInnovationsKbHelper$diagramFrame;
        if (frame != null && frame.stack == gunItem && frame.gunData == gunData) {
            return frame.cleanCache;
        }
        AttachmentCacheProperty clean = new AttachmentCacheProperty();
        clean.eval(gunItem, gunData);
        taczInnovationsKbHelper$diagramFrame = new RebaseFrame(gunItem, gunData, clean);
        return clean;
    }

    @SuppressWarnings("rawtypes")
    private static Double taczInnovationsKbHelper$armorIgnoreCleanOverride(
            IAttachmentModifier modifier,
            IAttachmentModifier.DiagramsData clean,
            AttachmentCacheProperty liveCache,
            AttachmentCacheProperty cleanCache) {
        try {
            if (!GunProperties.ARMOR_IGNORE.name().equals(modifier.getId())) {
                return null;
            }
            Double liveValue = taczInnovationsKbHelper$cacheDouble(liveCache, GunProperties.ARMOR_IGNORE.name());
            Double cleanValue = taczInnovationsKbHelper$cacheDouble(cleanCache, GunProperties.ARMOR_IGNORE.name());
            if (liveValue == null || cleanValue == null || liveValue.doubleValue() == cleanValue.doubleValue()) {
                return null;
            }
            double cleanModifier = clean.modifier() == null ? Double.NaN : clean.modifier().doubleValue();
            if (!Double.isFinite(cleanModifier)) {
                return null;
            }
            double clampedClean = Math.max(0.0, Math.min(1.0, cleanValue));
            return cleanModifier + (clampedClean - cleanValue);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Double taczInnovationsKbHelper$cacheDouble(AttachmentCacheProperty cache, String propertyName) {
        try {
            Object value = cache.getCache(propertyName);
            if (value instanceof Number number) {
                double result = number.doubleValue();
                return Double.isFinite(result) ? result : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static DiagramRebase.Row taczInnovationsKbHelper$toRow(IAttachmentModifier.DiagramsData data) {
        double modifier = data.modifier() == null ? Double.NaN : data.modifier().doubleValue();
        return new DiagramRebase.Row(
                data.defaultPercent(),
                data.modifierPercent(),
                modifier,
                data.positivelyString(),
                data.negativeString(),
                data.defaultString());
    }
}
