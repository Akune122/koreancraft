package koreancraft;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The notification shown in the top right corner for new words and for what they complete. */
final class NewWordToast implements Toast {
	private static final int DISPLAY_TIME = 5000;
	private static final int TEXT_LEFT = 30;
	private static final int TEXT_RIGHT = 8;
	private static final int BORDER = 0xFF8B8B8B;
	private static final int GOLD = 0xFFFFAA00;
	private static final int BACKGROUND = 0xFF212121;
	private static final int YELLOW = 0xFFFFFF00;
	private static final int WHITE = 0xFFFFFFFF;

	private final Component title;
	private final Supplier<Component> text;
	private final ItemStack icon;
	private final boolean special;
	private final int width;
	private Visibility visibility = Visibility.SHOW;

	private NewWordToast(Component title, Supplier<Component> text, ItemStack icon, boolean special) {
		this.title = title;
		this.text = text;
		this.icon = icon;
		this.special = special;
		Font font = Minecraft.getInstance().font;
		this.width = Math.max(DEFAULT_WIDTH, TEXT_LEFT + Math.max(font.width(title), font.width(text.get())) + TEXT_RIGHT);
	}

	static NewWordToast word(String word, ItemStack icon) {
		Component name = Component.translatable(word);
		// Built again for every frame, so that the key can reveal the English.
		return new NewWordToast(Component.translatable("koreancraft.toast.new_word"), () -> BilingualText.of(name).orElse(name), icon, false);
	}

	static NewWordToast summary(int count) {
		Component text = Component.translatable("koreancraft.toast.words_added", count);
		return new NewWordToast(Component.translatable("koreancraft.toast.new_words"), () -> text, new ItemStack(Items.WRITABLE_BOOK), false);
	}

	static NewWordToast milestone(int count) {
		Component text = Component.translatable("koreancraft.toast.words_discovered", count);
		return new NewWordToast(Component.translatable("koreancraft.toast.milestone"), () -> text, new ItemStack(Items.NETHER_STAR), true);
	}

	static NewWordToast categoryComplete(Words.Category category) {
		return new NewWordToast(Component.translatable("koreancraft.toast.category_complete"), category::name, category.icon(), true);
	}

	@Override
	public SoundEvent getSoundEvent() {
		return special ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : null;
	}

	@Override
	public int width() {
		return width;
	}

	@Override
	public Visibility getWantedVisibility() {
		return visibility;
	}

	@Override
	public void update(ToastManager toasts, long visibleTime) {
		visibility = visibleTime >= DISPLAY_TIME * toasts.getNotificationDisplayTimeMultiplier() ? Visibility.HIDE : Visibility.SHOW;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long visibleTime) {
		graphics.fill(0, 0, width, height(), special ? GOLD : BORDER);
		graphics.fill(1, 1, width - 1, height() - 1, BACKGROUND);
		graphics.text(font, title, TEXT_LEFT, 7, YELLOW, false);
		graphics.text(font, text.get(), TEXT_LEFT, 18, WHITE, false);
		graphics.fakeItem(icon, 8, 8);
	}
}
