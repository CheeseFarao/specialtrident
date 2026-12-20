package dev.specialtrident.mixin;

import dev.specialtrident.SpecialTrident;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/**
	 * Vanilla blocks Riptide on land with `!player.isInWaterOrRain()`. While a special trident
	 * is being used, report "in water" for that one player so the check passes.
	 */
	@Inject(method = "isInWaterOrRain", at = @At("HEAD"), cancellable = true)
	private void specialtrident$forceWet(CallbackInfoReturnable<Boolean> cir) {
		if (SpecialTrident.isOverridden((Entity) (Object) this)) {
			cir.setReturnValue(true);
		}
	}
}
