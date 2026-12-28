package koreancraft;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** Adds a word when the player mines a block, gets an item by any means or looks at a creature, in survival or adventure mode. */
public final class Discoveries {
	/** Above this many new words at once, a single notification sums them up. */
	private static final int MAX_SEPARATE_TOASTS = 3;

	private static final List<Integer> MILESTONES = List.of(10, 50, 100, 250, 500);

	private static WordCollection collection;

	private Discoveries() {
	}

	static void register() {
		collection = new WordCollection(FabricLoader.getInstance().getConfigDir().resolve("koreancraft").resolve("words.json"));
		ClientTickEvents.END_CLIENT_TICK.register(Discoveries::checkSurroundings);
		ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) ->
				discover(Set.of(TargetHud.visibleBlock(state).getDescriptionId())));
	}

	public static WordCollection collection() {
		return collection;
	}

	private static void checkSurroundings(Minecraft client) {
		if (client.level == null || client.player == null) {
			return;
		}

		Inventory inventory = client.player.getInventory();
		Set<String> found = new LinkedHashSet<>();

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (!stack.isEmpty()) {
				found.add(Words.of(stack));
			}
		}

		// With a screen open, the player isn't looking at the world.
		Entity entity = client.gui.screen() == null ? TargetHud.targetEntity(client, 1) : null;

		if (entity != null) {
			found.add(Words.of(entity));
		}

		discover(found);
	}

	private static void discover(Set<String> found) {
		Minecraft client = Minecraft.getInstance();

		if (client.level == null || client.gameMode == null) {
			return;
		}

		GameType mode = client.gameMode.getPlayerMode();

		if (mode != GameType.SURVIVAL && mode != GameType.ADVENTURE) {
			return;
		}

		int before = collection.words().size();
		List<String> added = found.stream().filter(word -> KoreanNames.get(word).isPresent() && collection.add(word)).toList();

		if (added.isEmpty()) {
			return;
		}

		collection.save();
		var toasts = client.gui.toastManager();
		Words words = Words.in(client.level);

		if (added.size() > MAX_SEPARATE_TOASTS) {
			toasts.addToast(NewWordToast.summary(added.size()));
		} else {
			added.forEach(word -> toasts.addToast(NewWordToast.word(word, words.info(word).icon())));
		}

		// Only the highest one, if several are passed at once.
		int after = collection.words().size();
		MILESTONES.stream().filter(count -> before < count && count <= after).max(Integer::compare)
				.ifPresent(count -> toasts.addToast(NewWordToast.milestone(count)));

		added.stream().map(word -> words.info(word).category()).distinct()
				.filter(category -> words.isComplete(category) && !Collections.disjoint(words.goals(category), added))
				.forEach(category -> toasts.addToast(NewWordToast.categoryComplete(category)));
	}
}
