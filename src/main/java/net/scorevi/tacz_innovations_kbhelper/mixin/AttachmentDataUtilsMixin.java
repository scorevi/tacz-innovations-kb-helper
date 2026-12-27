package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.AmmoCapacityResolver;
import net.scorevi.tacz_innovations_kbhelper.core.KitbashExt;
import net.scorevi.tacz_innovations_kbhelper.core.MagazineCapacityEligibility;
import net.scorevi.tacz_innovations_kbhelper.core.MagazineCapacityExt;
import net.scorevi.tacz_innovations_kbhelper.core.MagazineTierResolver;
import net.scorevi.tacz_innovations_kbhelper.nbt.KitbashExtNbtReader;
import net.scorevi.tacz_innovations_kbhelper.nbt.MagazineCapacityExtNbtReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AttachmentDataUtils.class, remap = false)
public abstract class AttachmentDataUtilsMixin {

    private static final class MagazineExtCache {
        private CustomData customData;
        private double maxPercent;
        private MagazineCapacityExt ext = MagazineCapacityExt.NONE;
        private boolean valid;
    }

    private static final ThreadLocal<MagazineExtCache> MAGAZINE_EXT_CACHE = ThreadLocal.withInitial(MagazineExtCache::new);

    // TaCZ stores the mounted EXTENDED_MAG custom data inside the gun stack's custom-data
    // component; the component instance is replaced whenever NBT changes, so a one-entry
    // identity cache avoids per-call attachment-tag copies and parsing on the ammo-count path.
    private static MagazineCapacityExt readMagazineExtCached(ItemStack gunStack, IGun iGun, double maxPercent) {
        CustomData customData = gunStack.get(DataComponents.CUSTOM_DATA);
        MagazineExtCache cache = MAGAZINE_EXT_CACHE.get();
        if (customData != null && cache.valid && cache.customData == customData
                && Double.compare(cache.maxPercent, maxPercent) == 0) {
            return cache.ext;
        }
        CompoundTag attachmentCustom = iGun.getAttachmentTag(gunStack, AttachmentType.EXTENDED_MAG);
        MagazineCapacityExt ext = MagazineCapacityExtNbtReader.read(attachmentCustom, maxPercent);
        if (customData != null) {
            cache.customData = customData;
            cache.maxPercent = maxPercent;
            cache.ext = ext;
            cache.valid = true;
        }
        return ext;
    }

    @ModifyReturnValue(
            method = "getAmmoCountWithAttachment(Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/resource/pojo/data/gun/GunData;)I",
            at = @At("RETURN"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static int taczInnovationsKbHelper$applyAmmoCapacityBonus(int original, ItemStack stack, GunData gunData) {
        try {
            if (stack == null || gunData == null) {
                return original;
            }
            boolean gunBonusEnabled = Config.isAmmoCapacityBonusEnabled();
            boolean magazineBonusEnabled = Config.isMagazineCapacityBonusEnabled();
            double maxMagazinePercent = Config.getMaxMagazineCapacityBonusPercent();
            if (!magazineBonusEnabled || !(maxMagazinePercent > 0.0) || !Double.isFinite(maxMagazinePercent)) {
                magazineBonusEnabled = false;
                maxMagazinePercent = 0.0;
            }
            int maxBonusCap = Config.getMaxAmmoCapacityBonus();
            if (maxBonusCap <= 0) {
                gunBonusEnabled = false;
            }
            if (!gunBonusEnabled && !magazineBonusEnabled) {
                return original;
            }
            IGun iGun = IGun.getIGunOrNull(stack);
            if (iGun == null) {
                return original;
            }
            boolean useInventoryAmmo = iGun.useInventoryAmmo(stack);
            boolean isInfinite = gunData.getReloadData() != null && gunData.getReloadData().isInfinite();
            boolean useDummyAmmo = iGun.useDummyAmmo(stack);
            if (useInventoryAmmo || isInfinite || useDummyAmmo) {
                return original;
            }
            KitbashExt gunExt = gunBonusEnabled ? KitbashExtNbtReader.read(stack, maxBonusCap) : KitbashExt.NONE;
            MagazineCapacityExt magazineExt = MagazineCapacityExt.NONE;
            boolean hasExtendedMagTable = gunData.getExtendedMagAmmoAmount() != null;
            int magExtendLevel = hasExtendedMagTable ? AttachmentDataUtils.getMagExtendLevel(stack, gunData) : 0;
            if (MagazineCapacityEligibility.isEligible(true, magazineBonusEnabled, maxMagazinePercent,
                    true, useInventoryAmmo, isInfinite, useDummyAmmo, hasExtendedMagTable, magExtendLevel)) {
                magazineExt = readMagazineExtCached(stack, iGun, maxMagazinePercent);
            }
            return AmmoCapacityResolver.resolveCombined(original, gunExt, gunBonusEnabled,
                    magazineExt, magazineBonusEnabled, maxBonusCap, maxMagazinePercent);
        } catch (Throwable t) {
            return original;
        }
    }

    @ModifyReturnValue(
            method = "getMagExtendLevel(Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/resource/pojo/data/gun/GunData;)I",
            at = @At("RETURN"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static int taczInnovationsKbHelper$applyMagazineTierOverride(int original, ItemStack gunItem, GunData gunData) {
        try {
            if (gunItem == null || gunData == null) {
                return original;
            }
            // MagazineCapacityTier is independent of the magazine percent and gun ammo-cap
            // bonuses; only its own enable flag governs the read-time tier override.
            if (!Config.isMagazineTierOverrideEnabled()) {
                return original;
            }
            int[] extendedMagAmmoAmount = gunData.getExtendedMagAmmoAmount();
            if (extendedMagAmmoAmount == null || extendedMagAmmoAmount.length == 0) {
                return original;
            }
            IGun iGun = IGun.getIGunOrNull(gunItem);
            if (iGun == null) {
                return original;
            }
            boolean isInfinite = gunData.getReloadData() != null && gunData.getReloadData().isInfinite();
            if (iGun.useInventoryAmmo(gunItem) || isInfinite || iGun.useDummyAmmo(gunItem)) {
                return original;
            }
            MagazineCapacityExt ext = readMagazineExtCached(gunItem, iGun, Config.getMaxMagazineCapacityBonusPercent());
            Integer parsedTier = ext.capacityTier();
            if (parsedTier == null) {
                return original;
            }
            return MagazineTierResolver.resolve(original, parsedTier,
                    Config.getMaxMagazineTierOverride(), extendedMagAmmoAmount.length);
        } catch (Throwable t) {
            return original;
        }
    }
}
