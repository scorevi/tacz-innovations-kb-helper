package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.scorevi.tacz_innovations_kbhelper.wildcard.WildcardContainerInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LootTable.class)
public abstract class LootTableWildcardMixin {

    @Unique
    @Inject(
            method = "fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V",
            at = @At("TAIL"),
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$injectWildcardLoot(Container container, LootParams params, long seed, CallbackInfo ci) {
        WildcardContainerInjector.inject((LootTable) (Object) this, container, params, seed);
    }
}
