package koreancraft;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.packs.resources.ResourceManager;

/** Korean names from the game's own ko_kr language file, whatever language the game is set to. */
public final class KoreanNames {
	private static volatile Language korean;

	private KoreanNames() {
	}

	static void reload(ResourceManager resources) {
		korean = ClientLanguage.loadFrom(resources, List.of("ko_kr"), false);

		if (get("block.minecraft.stone").isEmpty()) {
			KoreanCraft.LOGGER.warn("Korean language file (ko_kr) not found, Korean names are unavailable");
		}
	}

	/** Returns the Korean text for a translation key, or empty if the game has no Korean for it. */
	public static Optional<String> get(String translationKey) {
		Language language = korean;

		if (language == null || !language.has(translationKey)) {
			return Optional.empty();
		}

		return Optional.of(language.getOrDefault(translationKey));
	}

	/**
	 * Returns a Korean copy of a text, keeping its style. Empty if nothing in it could be translated,
	 * for example when the player has renamed the item.
	 */
	public static Optional<Component> translate(Component text) {
		boolean translated = false;
		MutableComponent result;

		if (text.getContents() instanceof TranslatableContents contents && get(contents.getKey()).isPresent()) {
			Object[] args = Arrays.stream(contents.getArgs())
					.map(arg -> arg instanceof Component component ? translate(component).orElse(component) : arg)
					.toArray();
			// This key exists in no language file, so the game formats the Korean fallback with the arguments.
			result = Component.translatableWithFallback("koreancraft.korean_text", get(contents.getKey()).get(), args);
			translated = true;
		} else {
			result = MutableComponent.create(text.getContents());
		}

		result.setStyle(text.getStyle());

		for (Component sibling : text.getSiblings()) {
			Optional<Component> korean = translate(sibling);
			translated |= korean.isPresent();
			result.append(korean.orElse(sibling));
		}

		return translated ? Optional.of(result) : Optional.empty();
	}
}
