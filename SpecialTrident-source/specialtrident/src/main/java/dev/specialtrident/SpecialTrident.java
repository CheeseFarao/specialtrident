package dev.specialtrident;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Helpers for the "special trident": a vanilla trident with Riptide III that carries
 * an invisible custom_data flag. Nothing here needs to exist on other players' clients.
 */
public final class SpecialTrident {
	public static final String TAG = "special_trident";

	/**
	 * The entity (if any) currently running TridentItem.use / releaseUsing with a special trident
	 * on this thread. While set, that entity's isInWaterOrRain() answers true, which is the only
	 * check vanilla uses to block Riptide on land.
	 */
	private static final ThreadLocal<Entity> OVERRIDE = new ThreadLocal<>();

	private SpecialTrident() {}

	public static boolean isSpecial(ItemStack stack) {
		if (stack == null || !stack.is(Items.TRIDENT)) return false;
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
	return data != null && data.copyTag().contains(TAG);
	}

	public static ItemStack create(MinecraftServer server) {
		ItemStack stack = new ItemStack(Items.TRIDENT);
		Holder<Enchantment> riptide = server.registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.RIPTIDE);
		stack.enchant(riptide, 3);

		CompoundTag tag = new CompoundTag();
		tag.putBoolean(TAG, true);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		return stack;
	}

	/** Called at the start of TridentItem.use / releaseUsing. */
	public static void begin(Entity user, ItemStack stack) {
		if (isSpecial(stack)) {
			OVERRIDE.set(user);
		} else {
			OVERRIDE.remove();
		}
	}

	/** Called when TridentItem.use / releaseUsing returns. */
	public static void end() {
		OVERRIDE.remove();
	}

	public static boolean isOverridden(Entity entity) {
		return OVERRIDE.get() == entity;
	}
}
