package dev.specialtrident;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;

public class SpecialTridentMod implements ModInitializer {
	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				dispatcher.register(Commands.literal("specialtrident")
						.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						// /specialtrident  -> gives it to yourself
						.executes(ctx -> give(ctx, ctx.getSource().getPlayerOrException()))
						// /specialtrident <username>
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> give(ctx, EntityArgument.getPlayer(ctx, "player"))))));
	}

	private static int give(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
		ItemStack stack = SpecialTrident.create(ctx.getSource().getServer());
		if (!target.getInventory().add(stack)) {
			target.drop(stack, false);
		}
		ctx.getSource().sendSuccess(
				() -> Component.literal("Gave a special trident to " + target.getName().getString()), true);
		return 1;
	}
}
