package koreancraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import koreancraft.Silhouettes;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {
	/** The game tints item icons white, which changes nothing. Silhouettes are tinted black. */
	@ModifyExpressionValue(method = "submitBlitFromItemAtlas", at = @At(value = "CONSTANT", args = "intValue=-1"))
	private int koreancraft$tintSilhouette(int white, @Local(argsOnly = true) GuiItemRenderState item) {
		return ((Silhouettes.Icon) (Object) item).koreancraft$isSilhouette() ? 0xFF000000 : white;
	}
}
