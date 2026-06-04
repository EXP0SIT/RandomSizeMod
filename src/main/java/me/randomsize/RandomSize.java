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

		// 1. Когда игрок заходит на сервер, выдаем ему случайный рост (если его еще нет)
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			assignRandomHeight(handler.getPlayer());
		});

		// 2. ИСПРАВЛЕНИЕ: Переносим размер со старого тела на новое при смерти/респавне
		net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			// Находим атрибут масштаба у старого (умершего) игрока
			EntityAttributeInstance oldScale = oldPlayer.getAttributeInstance(EntityAttributes.SCALE);
			// Находим атрибут масштаба у нового (возродившегося) игрока
			EntityAttributeInstance newScale = newPlayer.getAttributeInstance(EntityAttributes.SCALE);

			if (oldScale != null && newScale != null) {
				// Ищем наш модификатор у старого игрока
				EntityAttributeModifier oldModifier = oldScale.getModifier(HEIGHT_MODIFIER_ID);

				if (oldModifier != null) {
					// Создаем точно такой же модификатор для нового игрока
					EntityAttributeModifier newModifier = new EntityAttributeModifier(
							HEIGHT_MODIFIER_ID,
							oldModifier.value(),
							oldModifier.operation()
					);
					// Применяем его к новому игроку, чтобы рост не сбросился
					newScale.addPersistentModifier(newModifier);
				}
			}
		});

		// 3. Регистрируем команду /myheight для проверки своего роста
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(literal("myheight")
					.executes(context -> {
						ServerPlayerEntity player = context.getSource().getPlayer(); // Исправлен вызов контекста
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
			// Проверяем, нет ли уже у игрока нашего модификатора роста
			if (scaleAttribute.getModifier(HEIGHT_MODIFIER_ID) == null) {
				double min = 0.65;
				double max = 1.13;
				double randomValue = min + (Math.random() * (max - min));
				randomValue = Math.round(randomValue * 100.0) / 100.0;
				double modifierValue = randomValue - 1.0;

				// Создаем правильный Fabric (Yarn) модификатор
				EntityAttributeModifier modifier = new EntityAttributeModifier(
						HEIGHT_MODIFIER_ID,
						modifierValue,
						EntityAttributeModifier.Operation.ADD_VALUE
				);

				// Применяем его к игроку
				scaleAttribute.addPersistentModifier(modifier);
			}
		}
	}

	private void sendHeightMessage(ServerPlayerEntity player) {
		EntityAttributeInstance scaleAttribute = player.getAttributeInstance(EntityAttributes.SCALE);
		if (scaleAttribute != null) {
			double currentScale = scaleAttribute.getValue();
			String formattedHeight = String.format(java.util.Locale.US, "%.2f", currentScale);

			// Отправляем сообщение, используя правильный класс Text
			player.sendMessage(Text.translatable("command.randomsize.myheight", formattedHeight), false);
		}
	}
}