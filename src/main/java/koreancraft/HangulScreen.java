package koreancraft;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Short lessons on reading Hangul. */
final class HangulScreen extends TabScreen {
	private static final int LINE = 10;
	private static final int PADDING = 4;
	private static final int EXAMPLE_HEIGHT = 28;

	private HangulLessons.Chapter chapter = HangulLessons.CHAPTERS.getFirst();
	private EntryList<PartEntry> page;

	HangulScreen(Words catalog) {
		super(Component.translatable("koreancraft.hangul.title"), catalog);
	}

	@Override
	protected List<SideEntry> sideEntries() {
		return HangulLessons.CHAPTERS.stream().map(candidate -> new SideEntry(Component.literal(candidate.title()), ItemStack.EMPTY,
				() -> chapter == candidate, () -> {
					chapter = candidate;
					showChapter();
				})).toList();
	}

	@Override
	protected void init() {
		super.init();
		page = addRenderableWidget(new EntryList<>(minecraft, contentLeft, LIST_TOP, width - contentLeft - MARGIN, height - LIST_TOP - FOOTER_HEIGHT, LINE));
		showChapter();
	}

	private void showChapter() {
		page.replaceEntries(List.of());

		for (HangulLessons.Part part : chapter.parts()) {
			PartEntry entry = switch (part) {
				case HangulLessons.Heading heading -> new TextEntry(heading.text(), YELLOW, 6);
				case HangulLessons.Text text -> new TextEntry(text.text(), WHITE, 0);
				case HangulLessons.Letter letter -> new LetterEntry(letter);
				case HangulLessons.Example example -> new ExampleEntry(example);
			};
			page.add(entry, entry.wantedHeight() + PADDING);
		}

		page.setScrollAmount(0);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(font, Component.translatable("koreancraft.hangul.help", EnglishKey.displayName()), width / 2, height - 14, GRAY);
	}

	private int textWidth() {
		return page.getRowWidth() - 2 * PADDING;
	}

	private abstract static class PartEntry extends ObjectSelectionList.Entry<PartEntry> {
		abstract int wantedHeight();
	}

	private final class TextEntry extends PartEntry {
		private final String text;
		private final List<FormattedCharSequence> lines;
		private final int color;
		private final int spaceAbove;

		TextEntry(String text, int color, int spaceAbove) {
			this.text = text;
			this.lines = font.split(Component.literal(text), textWidth());
			this.color = color;
			this.spaceAbove = spaceAbove;
		}

		@Override
		int wantedHeight() {
			return spaceAbove + lines.size() * LINE;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			for (int i = 0; i < lines.size(); i++) {
				graphics.text(font, lines.get(i), getContentX(), getContentY() + spaceAbove + i * LINE, color);
			}
		}

		@Override
		public Component getNarration() {
			return Component.literal(text);
		}
	}

	/** Large letters on the left, with the romanization and the sound beside them. */
	private final class LetterEntry extends PartEntry {
		private static final int MIN_LETTER_WIDTH = 28;

		private final HangulLessons.Letter letter;
		private final int scale;
		private final int textLeft;
		private final List<FormattedCharSequence> sound;

		LetterEntry(HangulLessons.Letter letter) {
			this.letter = letter;
			// Long groups of letters would leave no room for the text.
			this.scale = letter.letters().length() > 5 ? 1 : 2;
			this.textLeft = Math.max(MIN_LETTER_WIDTH, font.width(letter.letters()) * scale + 8);
			this.sound = font.split(Component.literal(letter.sound()), textWidth() - textLeft);
		}

		@Override
		int wantedHeight() {
			return Math.max(18, (1 + sound.size()) * LINE);
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(getContentX(), getContentY());
			graphics.pose().scale(scale, scale);
			graphics.text(font, letter.letters(), 0, 0, WHITE);
			graphics.pose().popMatrix();
			graphics.text(font, letter.romanized(), getContentX() + textLeft, getContentY(), YELLOW);

			for (int i = 0; i < sound.size(); i++) {
				graphics.text(font, sound.get(i), getContentX() + textLeft, getContentY() + (i + 1) * LINE, GRAY);
			}
		}

		@Override
		public Component getNarration() {
			return Component.literal(letter.letters() + ", " + letter.sound());
		}
	}

	private final class ExampleEntry extends PartEntry {
		private final Component name;
		private final ItemStack icon;
		private final String korean;
		private final String detail;

		ExampleEntry(HangulLessons.Example example) {
			this.name = Component.translatable(example.word());
			this.icon = catalog.info(example.word()).icon();
			this.korean = KoreanNames.get(example.word()).orElse("");
			this.detail = example.said() == null ? Romanizer.letters(korean) : "[" + example.said() + "]";
		}

		@Override
		int wantedHeight() {
			return EXAMPLE_HEIGHT;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			int textLeft = getContentX() + 24;
			graphics.fakeItem(icon, getContentX() + 2, getContentYMiddle() - 8);
			graphics.text(font, BilingualText.of(name).orElse(name), textLeft, getContentY(), WHITE);
			graphics.text(font, Romanizer.romanize(korean), textLeft, getContentY() + LINE, YELLOW);
			graphics.text(font, detail, textLeft, getContentY() + 2 * LINE, GRAY);
		}

		@Override
		public Component getNarration() {
			return Component.literal(korean);
		}
	}
}
