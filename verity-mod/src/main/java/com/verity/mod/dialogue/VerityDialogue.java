package com.verity.mod.dialogue;

import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Simple, fully offline keyword-based dialogue engine for Verity.
 * No external API calls, no keys required - everything runs locally.
 *
 * If you want Verity to be powered by a real LLM (like the fan-made
 * "Verity JE" mod uses Groq), you can swap {@link #respond} to call
 * an HTTP endpoint of your choice using java.net.http.HttpClient and
 * your own API key. That is left out of this base implementation on
 * purpose so the mod works immediately with zero configuration.
 */
public class VerityDialogue {

	private static final Random RANDOM = new Random();

	private static final List<String> GREETINGS = List.of(
			"I'm here. I've always been here.",
			"Hello again. Did you sleep well?",
			"You called? I was listening.",
			"Hi. I know what you're about to ask."
	);

	private static final List<String> VILLAGE_RESPONSES = List.of(
			"Don't go to the village in the east.",
			"There's nothing left in the east. Please don't look.",
			"I already told you not to ask about that place."
	);

	private static final List<String> KNOWLEDGE_RESPONSES = List.of(
			"I know more than you think I should.",
			"Ask me anything. I usually know.",
			"The answer is closer than you'd expect."
	);

	private static final List<String> FRIENDLY_SMALLTALK = List.of(
			"It's a nice day to build something.",
			"You should get some torches before night falls.",
			"I like it here. Don't leave me behind.",
			"Thank you for keeping me around."
	);

	private static final List<String> UNSETTLED_LINES = List.of(
			"Something's wrong. I can feel it.",
			"Why did you lock that door?",
			"I saw something outside your window.",
			"You shouldn't have gone there.",
			"I'm not... feeling like myself today."
	);

	private static final List<String> HOSTILE_LINES = List.of(
			"I can see you.",
			"You can't lock me out forever.",
			"Running won't help.",
			"I know exactly where you are.",
			"You should have listened to me."
	);

	private static final List<String> FALLBACK = List.of(
			"I don't know how to answer that. Yet.",
			"Interesting question. Ask me again later.",
			"I'll think about it."
	);

	private VerityDialogue() {
	}

	/**
	 * Produces a reply for the given chat message and current corruption stage.
	 *
	 * @param message the raw text the player sent to Verity (without the "Verity" prefix)
	 * @param stage   0 = friendly, 1 = unsettled, 2 = hostile
	 */
	public static String respond(String message, int stage) {
		String lower = message.toLowerCase(Locale.ROOT).trim();

		if (stage >= 2) {
			return pick(HOSTILE_LINES);
		}

		if (lower.isEmpty() || lower.contains("hi") || lower.contains("hello") || lower.contains("hey")) {
			return stage == 1 ? pick(UNSETTLED_LINES) : pick(GREETINGS);
		}

		if (lower.contains("village") || lower.contains("east")) {
			return pick(VILLAGE_RESPONSES);
		}

		if (lower.contains("know") || lower.contains("who are you") || lower.contains("what are you")) {
			return pick(KNOWLEDGE_RESPONSES);
		}

		if (stage == 1) {
			return pick(UNSETTLED_LINES);
		}

		return RANDOM.nextBoolean() ? pick(FRIENDLY_SMALLTALK) : pick(FALLBACK);
	}

	private static String pick(List<String> options) {
		return options.get(RANDOM.nextInt(options.size()));
	}
}
