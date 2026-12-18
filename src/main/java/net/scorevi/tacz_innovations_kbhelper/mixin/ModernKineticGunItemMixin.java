package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.item.ModernKineticGunItem;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.GunReloadData;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.core.ImmutableStatKind;
import net.scorevi.tacz_innovations_kbhelper.stat.ImmutableStatBonuses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ModernKineticGunItem.class, remap = false)
public abstract class ModernKineticGunItemMixin {

    private static final String DEFAULT_TICK_BOLT =
            "defaultTickBolt(Lcom/tacz/guns/item/ModernKineticGunScriptAPI;)Z";
    private static final String DEFAULT_TICK_RELOAD =
            "defaultTickReload(Lcom/tacz/guns/item/ModernKineticGunScriptAPI;)Lcom/tacz/guns/api/entity/ReloadState;";

    @ModifyExpressionValue(
            method = DEFAULT_TICK_BOLT,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getBoltActionTime()F"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleBoltActionTime(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleBolt(api, original);
    }

    @ModifyExpressionValue(
            method = DEFAULT_TICK_BOLT,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getBoltFeedTime()F",
                    ordinal = 0),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleBoltFeedTimeFirst(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleBolt(api, original);
    }

    @ModifyExpressionValue(
            method = DEFAULT_TICK_BOLT,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getBoltFeedTime()F",
                    ordinal = 1),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleBoltFeedTimeSecond(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleBolt(api, original);
    }

    @ModifyExpressionValue(
            method = DEFAULT_TICK_RELOAD,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunReloadTime;getEmptyTime()F",
                    ordinal = 0),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleReloadFeedEmptyTime(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleReload(api, original);
    }

    @ModifyExpressionValue(
            method = DEFAULT_TICK_RELOAD,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunReloadTime;getEmptyTime()F",
                    ordinal = 1),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleReloadCooldownEmptyTime(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleReload(api, original);
    }

    @ModifyExpressionValue(
            method = DEFAULT_TICK_RELOAD,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunReloadTime;getTacticalTime()F",
                    ordinal = 0),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleReloadFeedTacticalTime(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleReload(api, original);
    }

    @ModifyExpressionValue(
            method = DEFAULT_TICK_RELOAD,
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/gun/GunReloadTime;getTacticalTime()F",
                    ordinal = 1),
            remap = false,
            require = 0,
            expect = 1
    )
    private static float taczInnovationsKbHelper$scaleReloadCooldownTacticalTime(
            float original, @Local(argsOnly = true) ModernKineticGunScriptAPI api) {
        return taczInnovationsKbHelper$scaleReload(api, original);
    }

    private static float taczInnovationsKbHelper$scaleBolt(ModernKineticGunScriptAPI api, float original) {
        try {
            if (api == null) {
                return original;
            }
            ItemStack stack = api.getItemStack();
            return ImmutableStatBonuses.scaleSeconds(stack, ImmutableStatKind.BOLT_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }

    private static float taczInnovationsKbHelper$scaleReload(ModernKineticGunScriptAPI api, float original) {
        try {
            if (api == null) {
                return original;
            }
            if (taczInnovationsKbHelper$isInfiniteReload(api)) {
                return original;
            }
            ItemStack stack = api.getItemStack();
            return ImmutableStatBonuses.scaleSeconds(stack, ImmutableStatKind.RELOAD_TIME, original);
        } catch (Throwable t) {
            return original;
        }
    }

    private static boolean taczInnovationsKbHelper$isInfiniteReload(ModernKineticGunScriptAPI api) {
        CommonGunIndex index = api.getGunIndex();
        if (index == null) {
            return false;
        }
        GunData gunData = index.getGunData();
        if (gunData == null) {
            return false;
        }
        GunReloadData reloadData = gunData.getReloadData();
        return reloadData != null && reloadData.isInfinite();
    }
}
