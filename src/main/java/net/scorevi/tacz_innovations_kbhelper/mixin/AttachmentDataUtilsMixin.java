package net.scorevi.tacz_innovations_kbhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.AmmoCapacityResolver;
import net.scorevi.tacz_innovations_kbhelper.core.KitbashExt;
import net.scorevi.tacz_innovations_kbhelper.nbt.KitbashExtNbtReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AttachmentDataUtils.class, remap = false)
public abstract class AttachmentDataUtilsMixin {

    @ModifyReturnValue(
            method = "getAmmoCountWithAttachment(Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/resource/pojo/data/gun/GunData;)I",
            at = @At("RETURN"),
            remap = false,
            require = 0,
            expect = 1
    )
    private static int taczInnovationsKbHelper$applyAmmoCapacityBonus(int original, ItemStack stack, GunData gunData) {
        if (stack == null || gunData == null) {
            return original;
        }
        if (!Config.isAmmoCapacityBonusEnabled()) {
            return original;
        }
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return original;
        }
        boolean useInventoryAmmo = iGun.useInventoryAmmo(stack);
        boolean isInfinite = gunData.getReloadData() != null && gunData.getReloadData().isInfinite();
        boolean useDummyAmmo = iGun.useDummyAmmo(stack);
        boolean skipBonus = isInfinite || useDummyAmmo;
        int maxBonusCap = Config.getMaxAmmoCapacityBonus();
        KitbashExt ext = KitbashExtNbtReader.read(stack, maxBonusCap);
        return AmmoCapacityResolver.resolve(original, ext, maxBonusCap, useInventoryAmmo, skipBonus);
    }
}
