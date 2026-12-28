package koreancraft;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import org.lwjgl.glfw.GLFW;

/** The key held to reveal English names. */
final class EnglishKey {
	private static final KeyMapping MAPPING = new KeyMapping("key.koreancraft.show_english", InputConstants.KEY_LALT,
			KoreanCraft.KEY_CATEGORY);

	private EnglishKey() {
	}

	static void register() {
		KeyMappingHelper.registerKeyMapping(MAPPING);
	}

	static Component displayName() {
		return MAPPING.getTranslatedKeyMessage();
	}

	/** Reads the key directly, because KeyMapping.isDown() stays false while a screen is open. */
	static boolean isHeld() {
		// The game also builds tooltips on worker threads for its search index, where input can't be read.
		if (MAPPING.isUnbound() || !RenderSystem.isOnRenderThread()) {
			return false;
		}

		var window = Minecraft.getInstance().getWindow();
		InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(MAPPING);

		return switch (key.getType()) {
			case KEYSYM -> InputConstants.isKeyDown(window, key.getValue());
			case MOUSE -> GLFW.glfwGetMouseButton(window.handle(), key.getValue()) == GLFW.GLFW_PRESS;
			default -> MAPPING.isDown();
		};
	}
}
