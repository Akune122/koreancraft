package koreancraft;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** What all tabs share: the tab buttons, the list on the left and the key that closes the screen. */
abstract class TabScreen extends Screen {
	protected static final int MARGIN = 8;
	protected static final int LIST_TOP = 32;
	protected static final int FOOTER_HEIGHT = 20;
	protected static final int WHITE = 0xFFFFFFFF;
	protected static final int GRAY = 0xFFA0A0A0;
	protected static final int YELLOW = 0xFFFFFF55;
	private static final int TAB_WIDTH = 70;

	protected final Words catalog;
	protected int contentLeft;

	TabScreen(Component title, Words catalog) {
		super(title);
		this.catalog = catalog;
	}

	protected abstract List<SideEntry> sideEntries();

	@Override
	protected void init() {
		addTab("koreancraft.words.title", 0, this instanceof WordListScreen, () -> new WordListScreen(catalog, null));
		addTab("koreancraft.progress.title", 1, this instanceof ProgressScreen, () -> new ProgressScreen(catalog, null));
		addTab("koreancraft.hangul.title", 2, this instanceof HangulScreen, () -> new HangulScreen(catalog));

		int sideWidth = Math.clamp(width / 3, 100, 150);
		contentLeft = MARGIN + sideWidth + MARGIN;

		EntryList<SideEntry> sideList = addRenderableWidget(new EntryList<>(minecraft, MARGIN, LIST_TOP, sideWidth, height - LIST_TOP - FOOTER_HEIGHT, 20));
		sideList.replaceEntries(sideEntries());
	}

	private void addTab(String title, int position, boolean active, Supplier<Screen> screen) {
		Button button = addRenderableWidget(Button.builder(Component.translatable(title), pressed -> minecraft.gui.setScreen(screen.get()))
				.bounds(MARGIN + position * (TAB_WIDTH + 4), 8, TAB_WIDTH, 16).build());
		button.active = !active;
	}

	protected boolean isTyping() {
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!isTyping() && KoreanCraft.WORD_LIST_KEY.matches(event)) {
			onClose();
			return true;
		}

		return super.keyPressed(event);
	}

	protected static final class EntryList<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {
		EntryList(Minecraft minecraft, int x, int y, int width, int height, int entryHeight) {
			super(minecraft, width, height, y, entryHeight);
			setX(x);
		}

		/** Adds an entry with its own height. */
		void add(E entry, int entryHeight) {
			addEntry(entry, entryHeight);
		}

		@Override
		public int getRowWidth() {
			return width - 12;
		}

		@Override
		public int getRowLeft() {
			return getX() + 2;
		}

		@Override
		protected int scrollBarX() {
			return getX() + width - 6;
		}

		@Override
		protected void extractSelection(GuiGraphicsExtractor graphics, E entry, int color) {
			// Entries show their own state.
		}
	}

	protected final class SideEntry extends ObjectSelectionList.Entry<SideEntry> {
		private final Component label;
		private final ItemStack icon;
		private final BooleanSupplier selected;
		private final Runnable onClick;

		/** The icon can be empty. */
		SideEntry(Component label, ItemStack icon, BooleanSupplier selected, Runnable onClick) {
			this.label = label;
			this.icon = icon;
			this.selected = selected;
			this.onClick = onClick;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			graphics.fakeItem(icon, getContentX(), getContentYMiddle() - 8);
			int textLeft = getContentX() + (icon.isEmpty() ? 2 : 20);
			graphics.text(font, label, textLeft, getContentYMiddle() - 4, selected.getAsBoolean() ? YELLOW : hovered ? WHITE : GRAY);
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			onClick.run();
			return true;
		}

		@Override
		public Component getNarration() {
			return label;
		}
	}
}
