package koreancraft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

/** Shows every word that can be found in survival, with the missing ones as silhouettes. */
final class ProgressScreen extends CollectionScreen {
	private static final int HEADER_HEIGHT = 24;
	private static final int BAR_HEIGHT = 5;
	private static final int CELL = 20;
	private static final int BAR_BACKGROUND = 0xFF303030;
	private static final int BAR_FILL = 0xFF55C24A;
	private static final int CELL_FOUND = 0xFF6F8F6A;
	private static final int CELL_MISSING = 0xFF5A5A5A;

	private EntryList<Row> grid;

	ProgressScreen(Words catalog, Words.Category category) {
		// A category can be in "My Words" but have nothing to find.
		super(Component.translatable("koreancraft.progress.title"), catalog, category != null && catalog.goals(category).isEmpty() ? null : category);
	}

	private List<String> goals(Words.Category candidate) {
		return candidate == null ? catalog.allGoals() : catalog.goals(candidate);
	}

	private static int found(List<String> goals) {
		return (int) goals.stream().filter(Discoveries.collection()::contains).count();
	}

	@Override
	protected Component categoryLabel(Words.Category candidate) {
		List<String> goals = goals(candidate);

		if (goals.isEmpty()) {
			return null;
		}

		Component name = candidate == null ? Component.translatable("koreancraft.category.all") : candidate.name();
		return Component.translatable("koreancraft.progress.category", name, 100 * found(goals) / goals.size());
	}

	@Override
	protected void init() {
		super.init();
		int top = LIST_TOP + HEADER_HEIGHT;
		grid = addRenderableWidget(new EntryList<>(minecraft, contentLeft, top, width - contentLeft - MARGIN, height - top - FOOTER_HEIGHT, CELL + 2));
		categoryChanged();
	}

	@Override
	protected void categoryChanged() {
		List<String> goals = goals(category);
		int columns = Math.max(1, (grid.getRowWidth() - 4) / CELL);
		List<Row> rows = new ArrayList<>();

		for (int start = 0; start < goals.size(); start += columns) {
			rows.add(new Row(goals.subList(start, Math.min(start + columns, goals.size()))));
		}

		grid.replaceEntries(rows);
		grid.setScrollAmount(0);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		List<String> goals = goals(category);
		int found = found(goals);
		int total = Math.max(1, goals.size());
		int right = width - MARGIN;
		Component name = category == null ? Component.translatable("koreancraft.category.all") : category.name();

		graphics.text(font, Component.translatable("koreancraft.progress.header", name, found, goals.size(), 100 * found / total), contentLeft, LIST_TOP, WHITE);
		int barTop = LIST_TOP + 12;
		graphics.fill(contentLeft, barTop, right, barTop + BAR_HEIGHT, BAR_BACKGROUND);
		graphics.fill(contentLeft, barTop, contentLeft + (right - contentLeft) * found / total, barTop + BAR_HEIGHT, BAR_FILL);
		graphics.centeredText(font, Component.translatable("koreancraft.progress.help", EnglishKey.displayName()), width / 2, height - 14, GRAY);
	}

	private final class Row extends ObjectSelectionList.Entry<Row> {
		private final List<String> words;

		Row(List<String> words) {
			this.words = words;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			for (int i = 0; i < words.size(); i++) {
				String word = words.get(i);
				boolean found = Discoveries.collection().contains(word);
				int x = getContentX() + i * CELL;
				int y = getContentY();
				graphics.fill(x, y, x + CELL - 2, y + CELL - 2, found ? CELL_FOUND : CELL_MISSING);

				if (found) {
					graphics.fakeItem(catalog.info(word).icon(), x + 1, y + 1);
				} else {
					Silhouettes.draw(graphics, catalog.info(word).icon(), x + 1, y + 1);
				}

				if (hovered && mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY < y + CELL) {
					Component name = Component.translatable(word);
					graphics.setTooltipForNextFrame(found ? BilingualText.of(name).orElse(name) : Component.literal("???"), mouseX, mouseY);
				}
			}
		}

		@Override
		public Component getNarration() {
			return Component.translatable("koreancraft.progress.row", found(words), words.size());
		}
	}
}
