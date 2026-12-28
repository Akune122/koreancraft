package koreancraft;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Draws item icons as plain black shapes. The mixins on the item renderer do the coloring. */
public final class Silhouettes {
	private static boolean drawing;

	private Silhouettes() {
	}

	static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
		drawing = true;

		try {
			graphics.fakeItem(stack, x, y);
		} finally {
			drawing = false;
		}
	}

	public static boolean isDrawing() {
		return drawing;
	}

	/** Added to the game's item icons by a mixin. */
	public interface Icon {
		boolean koreancraft$isSilhouette();
	}
}
