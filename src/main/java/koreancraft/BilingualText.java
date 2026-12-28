package koreancraft;

import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Korean text with the English beside it, scrambled until the key is held. */
public final class BilingualText {
	private BilingualText() {
	}

	/** Empty if the text has no Korean translation, for example a name typed by the player. */
	public static Optional<Component> of(Component english) {
		return of(english, english);
	}

	/**
	 * For the lines under an item's name: effects such as "Speed (3:00)", and what the item changes,
	 * such as "When in Main Hand:" and "7 Attack Damage". Numbers stay readable. Empty for any other line.
	 */
	public static Optional<Component> ofDetail(Component line) {
		return findName(line).flatMap(name -> of(line, name));
	}

	private static Optional<Component> findName(Component text) {
		if (text.getContents() instanceof TranslatableContents contents) {
			String key = contents.getKey();

			if (key.startsWith("effect.") || key.startsWith("attribute.name.") || key.startsWith("item.modifiers.") || key.equals("potion.whenDrank")) {
				return Optional.of(text);
			}

			for (Object arg : contents.getArgs()) {
				Optional<Component> name = arg instanceof Component component ? findName(component) : Optional.empty();

				if (name.isPresent()) {
					return name;
				}
			}
		}

		return text.getSiblings().stream().flatMap(sibling -> findName(sibling).stream()).findFirst();
	}

	private static Optional<Component> of(Component english, Component hidden) {
		return KoreanNames.translate(english).map(korean -> {
			var hint = Component.empty().append(hidden.getString()).withStyle(ChatFormatting.GRAY);

			if (!EnglishKey.isHeld()) {
				hint.withStyle(ChatFormatting.OBFUSCATED);
			}

			return Component.empty().append(korean).append("  ").append(hint);
		});
	}
}
