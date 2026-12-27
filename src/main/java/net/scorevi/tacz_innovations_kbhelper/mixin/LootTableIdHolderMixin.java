package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.scorevi.tacz_innovations_kbhelper.wildcard.WildcardContainerInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.server.ReloadableServerRegistries$Holder")
public abstract class LootTableIdHolderMixin {

    @Unique
    @Inject(method = "getLootTable", at = @At("RETURN"), cancellable = true, require = 0, expect = 1)
    private void taczInnovationsKbHelper$rememberLootTableKey(ResourceKey<LootTable> key, CallbackInfoReturnable<LootTable> cir) {
        try {
            if (key == null) {
                return;
            }
            LootTable override = WildcardContainerInjector.getRuntimeOverrideFor(key);
            if (override != null) {
                cir.setReturnValue(override);
            }
            WildcardContainerInjector.rememberLootTableKey(cir.getReturnValue(), key);
        } catch (Throwable ignored) {
        }
    }
}
