package koreancraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import koreancraft.BilingualText;

import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
abstract class HudMixin {
	/** The item name shown above the hotbar when switching items. */
	@ModifyExpressionValue(method = "extractSelectedItemName",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"))
	private Component koreancraft$showKoreanName(Component name) {
		return BilingualText.of(name).orElse(name);
	}
}
