package com.verity.mod;

import com.verity.mod.dialogue.VerityDialogue;
import com.verity.mod.entity.ModEntities;
import com.verity.mod.entity.VerityEntity;
import com.verity.mod.item.ModItems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemGroup;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VerityMod implements ModInitializer {

	public static final String MOD_ID = "verity";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** How close a Verity entity must be to a chatting player to "hear" them. */
	private static final double HEARING_RANGE = 64.0;

	public static final ItemGroup ITEM_GROUP = Registry.register(
			Registries.ITEM_GROUP,
			Identifier.of(MOD_ID, "verity"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(ModItems.VERITY_BOX))
					.displayName(Text.translatable("itemGroup.verity"))
					.entries((displayContext, entries) -> entries.add(ModItems.VERITY_BOX))
					.build()
	);

	@Override
	public void onInitialize() {
		LOGGER.info("Verity is watching...");

		ModEntities.register();
		ModItems.register();

		// Let players talk to Verity by starting a chat message with "verity".
		// e.g. typing "verity hello" in chat.
		ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
			String raw = message.getContent().getString();
			String lower = raw.toLowerCase(java.util.Locale.ROOT).trim();

			if (!lower.startsWith("verity")) {
				return;
			}

			String question = raw.length() > 6 ? raw.substring(6).trim() : "";

			Entity nearest = findNearestVerity(sender);
			if (nearest instanceof VerityEntity verity) {
				String reply = VerityDialogue.respond(question, verity.getStage().ordinal());
				sender.sendMessage(Text.literal("Verity: " + reply), false);
			}
		});
	}

	private static Entity findNearestVerity(ServerPlayerEntity player) {
		return player.getWorld().getEntitiesByClass(
				VerityEntity.class,
				player.getBoundingBox().expand(HEARING_RANGE),
				verity -> true
		).stream().min((a, b) -> Double.compare(a.squaredDistanceTo(player), b.squaredDistanceTo(player)))
				.orElse(null);
	}
}
