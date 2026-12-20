package dev.specialtrident.mixin;

import dev.specialtrident.SpecialTrident;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {

	// Right-click start: vanilla refuses to start charging a Riptide trident on land.
	@Inject(method = "use", at = @At("HEAD"))
	private void specialtrident$useHead(Level level, Player player, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		SpecialTrident.begin(player, player.getItemInHand(hand));
	}

	@Inject(method = "use", at = @At("RETURN"))
	private void specialtrident$useReturn(Level level, Player player, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		SpecialTrident.end();
	}

	// Release: vanilla checks again here before launching the player.
	@Inject(method = "releaseUsing", at = @At("HEAD"))
	private void specialtrident$releaseHead(ItemStack stack, Level level, LivingEntity entity, int timeLeft,
			CallbackInfoReturnable<Boolean> cir) {
		SpecialTrident.begin(entity, stack);
	}

	@Inject(method = "releaseUsing", at = @At("RETURN"))
	private void specialtrident$releaseReturn(ItemStack stack, Level level, LivingEntity entity, int timeLeft,
			CallbackInfoReturnable<Boolean> cir) {
		SpecialTrident.end();
		// Players without the mod never run the launch code themselves, so make sure the
		// server pushes the new velocity to them explicitly.
		if (cir.getReturnValueZ() && SpecialTrident.isSpecial(stack) && entity instanceof ServerPlayer sp) {
			sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
		}
	}
}
