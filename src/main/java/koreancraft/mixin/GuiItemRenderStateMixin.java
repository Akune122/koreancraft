package koreancraft.mixin;

import koreancraft.Silhouettes;

import net.minecraft.client.renderer.state.gui.GuiItemRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiItemRenderState.class)
abstract class GuiItemRenderStateMixin implements Silhouettes.Icon {
	@Unique
	private final boolean koreancraft$silhouette = Silhouettes.isDrawing();

	@Override
	public boolean koreancraft$isSilhouette() {
		return koreancraft$silhouette;
	}
}
