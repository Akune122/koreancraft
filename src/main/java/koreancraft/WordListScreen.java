package koreancraft;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Lists the discovered words, newest first, by category and with a search box. */
final class WordListScreen extends CollectionScreen {
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH).withZone(ZoneId.systemDefault());
	private static final int SEARCH_WIDTH = 120;
	private record Word(Component name, String korean, String romanized, String searchText, String date, Words.Info info) {
	}

	private final List<Word> words = new ArrayList<>();
	private String query = "";
	private EditBox search;
	private EntryList<WordEntry> wordList;

	WordListScreen(Words catalog, Words.Category category) {
		super(Component.translatable("koreancraft.words.title"), catalog, category);
		Discoveries.collection().words().forEach((word, time) -> KoreanNames.get(word).ifPresent(korean -> words.add(createWord(word, korean, time))));
		Collections.reverse(words);
	}

	private Word createWord(String word, String korean, Instant time) {
		Component name = Component.translatable(word);
		String romanized = Romanizer.romanize(korean);
		String searchText = (korean + "\n" + name.getString() + "\n" + romanized).toLowerCase(Locale.ROOT);
		return new Word(name, korean, romanized, searchText, DATE.format(time), catalog.info(word));
	}

	@Override
	protected Component categoryLabel(Words.Category candidate) {
		int count = (int) words.stream().filter(word -> candidate == null || word.info().category() == candidate).count();

		if (candidate != null && count == 0) {
			return null;
		}

		return Component.translatable("koreancraft.words.category", candidate == null ? Component.translatable("koreancraft.category.all") : candidate.name(), count);
	}

	@Override
	protected void init() {
		super.init();

		search = addRenderableWidget(new EditBox(font, width - MARGIN - SEARCH_WIDTH, 8, SEARCH_WIDTH, 16, Component.translatable("koreancraft.words.search")));
		search.setHint(Component.translatable("koreancraft.words.search"));
		search.setValue(query);
		search.setResponder(text -> {
			query = text;
			categoryChanged();
		});

		wordList = addRenderableWidget(new EntryList<>(minecraft, contentLeft, LIST_TOP, width - contentLeft - MARGIN, height - LIST_TOP - FOOTER_HEIGHT, 26));
		categoryChanged();
	}

	@Override
	protected void categoryChanged() {
		String wanted = query.strip().toLowerCase(Locale.ROOT);
		wordList.replaceEntries(words.stream()
				.filter(word -> category == null || word.info().category() == category)
				.filter(word -> word.searchText().contains(wanted))
				.map(WordEntry::new).toList());
		wordList.setScrollAmount(0);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		Component help = Component.translatable("koreancraft.words.help", EnglishKey.displayName());
		graphics.centeredText(font, help, width / 2, height - 14, GRAY);

		if (wordList.children().isEmpty()) {
			Component message = Component.translatable(words.isEmpty() ? "koreancraft.words.empty" : "koreancraft.words.no_match");
			graphics.textWithWordWrap(font, message, wordList.getX() + MARGIN, LIST_TOP + MARGIN, wordList.getWidth() - 2 * MARGIN, GRAY);
		}
	}

	@Override
	protected boolean isTyping() {
		return search.isFocused();
	}

	private final class WordEntry extends ObjectSelectionList.Entry<WordEntry> {
		private final Word word;
		private boolean romanized;

		WordEntry(Word word) {
			this.word = word;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			if (hovered) {
				graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x30FFFFFF);
			}

			int textLeft = getContentX() + 24;
			graphics.fakeItem(word.info().icon(), getContentX() + 2, getContentYMiddle() - 8);
			graphics.text(font, BilingualText.of(word.name()).orElse(word.name()), textLeft, getContentYMiddle() - 10, WHITE);
			graphics.text(font, word.date(), textLeft, getContentYMiddle() + 2, GRAY);

			if (romanized) {
				graphics.text(font, word.romanized(), textLeft + font.width(word.date()) + 10, getContentYMiddle() + 2, YELLOW);
			}
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			romanized = !romanized;
			return true;
		}

		@Override
		public Component getNarration() {
			return Component.literal(word.korean());
		}
	}
}
