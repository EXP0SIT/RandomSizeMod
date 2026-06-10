package me.randomsize;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.minecraft.server.command.CommandManager.literal;

public class RandomSize implements ModInitializer {
	public static final String MOD_ID = "randomsize";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final Identifier HEIGHT_MODIFIER_ID = Identifier.of(MOD_ID, "random_height");

	@Override
	public void onInitialize() {
		LOGGER.info("RandomSize 1.21.11 initialization started!");
		ModConfig.load();

		// Assign a random scale when a player connects to the server
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			assignRandomHeight(handler.getPlayer());
		});

		// Maintain the player's scale modifier across death and respawn events
		net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			EntityAttributeInstance oldScale = oldPlayer.getAttributeInstance(EntityAttributes.SCALE);
			EntityAttributeInstance newScale = newPlayer.getAttributeInstance(EntityAttributes.SCALE);

			if (oldScale != null && newScale != null) {
				EntityAttributeModifier oldModifier = oldScale.getModifier(HEIGHT_MODIFIER_ID);

				if (oldModifier != null) {
					// Replicate the exact scale modifier onto the fresh player instance
					EntityAttributeModifier newModifier = new EntityAttributeModifier(
							HEIGHT_MODIFIER_ID,
							oldModifier.value(),
							oldModifier.operation()
					);
					newScale.addPersistentModifier(newModifier);
				}
			}
		});

		// Register the /myheight command for players to check their current scale value
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(literal("myheight")
					.executes(context -> {
						ServerPlayerEntity player = context.getSource().getPlayer();
						if (player != null) {
							sendHeightMessage(player);
						}
						return 1;
					})
			);
		});
	}

	private void assignRandomHeight(ServerPlayerEntity player) {
		EntityAttributeInstance scaleAttribute = player.getAttributeInstance(EntityAttributes.SCALE);

		if (scaleAttribute != null) {
			// Only apply a new modifier if the player doesn't already have one
			if (scaleAttribute.getModifier(HEIGHT_MODIFIER_ID) == null) {
				double min = ModConfig.minSize;
				double max = ModConfig.maxSize;
				double randomValue = min + (Math.random() * (max - min));
				randomValue = Math.round(randomValue * 100.0) / 100.0;
				double modifierValue = randomValue - 1.0;

				EntityAttributeModifier modifier = new EntityAttributeModifier(
						HEIGHT_MODIFIER_ID,
						modifierValue,
						EntityAttributeModifier.Operation.ADD_VALUE
				);

				scaleAttribute.addPersistentModifier(modifier);
			}
		}
	}

	private void sendHeightMessage(ServerPlayerEntity player) {
		EntityAttributeInstance scaleAttribute = player.getAttributeInstance(EntityAttributes.SCALE);
		if (scaleAttribute != null) {
			double currentScale = scaleAttribute.getValue();
			String formattedHeight = String.format(java.util.Locale.US, "%.2f", currentScale);

			player.sendMessage(Text.translatable("command.randomsize.myheight", formattedHeight), false);
		}
	}
}