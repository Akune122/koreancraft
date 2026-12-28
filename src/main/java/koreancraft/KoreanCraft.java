package koreancraft;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KoreanCraft implements ClientModInitializer {
	public static final String MOD_ID = "koreancraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(id("main"));
	static final KeyMapping WORD_LIST_KEY = new KeyMapping("key.koreancraft.word_list", InputConstants.KEY_K, KEY_CATEGORY);

	@Override
	public void onInitializeClient() {
		ResourceManagerReloadListener reloadNames = KoreanNames::reload;
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("korean_names"), reloadNames);

		EnglishKey.register();
		KeyMappingHelper.registerKeyMapping(WORD_LIST_KEY);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (WORD_LIST_KEY.consumeClick()) {
				if (client.level != null && client.gui.screen() == null) {
					client.gui.setScreen(new WordListScreen(Words.in(client.level), null));
				}
			}
		});
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (!lines.isEmpty()) {
				BilingualText.of(lines.getFirst()).ifPresent(name -> lines.set(0, name));
			}

			lines.replaceAll(line -> BilingualText.ofDetail(line).orElse(line));
		});
		HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, id("target_name"), TargetHud::draw);
		Discoveries.register();

		LOGGER.info("KoreanCraft loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
