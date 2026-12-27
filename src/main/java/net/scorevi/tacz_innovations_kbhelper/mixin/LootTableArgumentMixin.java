package net.scorevi.tacz_innovations_kbhelper.mixin;

import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootTable;
import net.scorevi.tacz_innovations_kbhelper.wildcard.WildcardContainerInjector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResourceOrIdArgument.class)
public abstract class LootTableArgumentMixin {

    @Inject(method = "getLootTable", at = @At("RETURN"), cancellable = true, require = 0, expect = 1)
    private static void taczInnovationsKbHelper$applyRuntimeAddonTable(
            com.mojang.brigadier.context.CommandContext<?> context, String name,
            CallbackInfoReturnable<Holder<LootTable>> cir) {
        try {
            Holder<LootTable> holder = cir.getReturnValue();
            if (holder == null) {
                return;
            }
            LootTable override = holder.unwrapKey()
                    .map(WildcardContainerInjector::getRuntimeOverrideFor)
                    .orElse(null);
            if (override != null) {
                cir.setReturnValue(Holder.direct(override));
            }
        } catch (Throwable ignored) {
        }
    }
}
