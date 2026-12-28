package koreancraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;

/** Links things in the game to words, and gives each word an icon and a category. */
public final class Words {
	public record Category(Component name, ItemStack icon) {
	}

	public record Info(ItemStack icon, Category category) {
	}

	private static final Set<Item> UNOBTAINABLE = Set.of(Items.BEDROCK, Items.END_PORTAL_FRAME, Items.PLAYER_HEAD, Items.PETRIFIED_OAK_SLAB);

	private static Words current;
	private static ClientLevel currentLevel;

	private final List<Category> categories = new ArrayList<>();
	private final Map<String, Info> infos = new HashMap<>();
	private final Info unknown;
	/** Words that can be found in survival, by category. They make up the progress. */
	private final Map<Category, List<String>> goals = new LinkedHashMap<>();
	private final List<String> allGoals = new ArrayList<>();

	/** The word for an item. Each potion is its own word, because its name includes the effect. */
	static String of(ItemStack stack) {
		if (stack.has(DataComponents.POTION_CONTENTS) && stack.getItemName().getContents() instanceof TranslatableContents name
				&& KoreanNames.get(name.getKey()).isPresent()) {
			return name.getKey();
		}

		return stack.getItem().getDescriptionId();
	}

	static String of(Entity entity) {
		return nameOf(entity).getContents() instanceof TranslatableContents name ? name.getKey() : entity.getType().getDescriptionId();
	}

	/** What the entity is, such as "Farmer" for a villager, even if it has a name tag or is a player. */
	static Component nameOf(Entity entity) {
		return entity.hasCustomName() || entity instanceof Player ? entity.getType().getDescription() : entity.getName();
	}

	/** Categories can depend on the world's data, so they are read again for each world. */
	public static Words in(ClientLevel level) {
		if (current == null || currentLevel != level) {
			current = new Words(level);
			currentLevel = level;
		}

		return current;
	}

	private Words(ClientLevel level) {
		var parameters = new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess());

		// The game's own categories come from the creative inventory.
		for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
			var key = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElse(null);

			if (tab.getType() != CreativeModeTab.Type.CATEGORY || key == CreativeModeTabs.OP_BLOCKS || key == CreativeModeTabs.SPAWN_EGGS) {
				continue;
			}

			if (tab.getDisplayItems().isEmpty()) {
				tab.buildContents(parameters);
			}

			Category category = addCategory(tab.getDisplayName(), tab.getIconItem());

			for (ItemStack stack : tab.getDisplayItems()) {
				String word = of(stack);

				if (infos.putIfAbsent(word, new Info(stack.copyWithCount(1), category)) == null && isObtainable(stack, word)) {
					addGoal(category, word);
				}
			}
		}

		Category creatures = addCategory(Component.translatable("koreancraft.category.creatures"), new ItemStack(Items.CREEPER_HEAD));
		Category other = addCategory(Component.translatable("koreancraft.category.other"), new ItemStack(Items.NAME_TAG));
		unknown = new Info(new ItemStack(Items.PAPER), other);

		for (Item item : BuiltInRegistries.ITEM) {
			infos.putIfAbsent(item.getDescriptionId(), new Info(new ItemStack(item), other));
		}

		// Blocks named differently from their item, such as wheat crops and wheat seeds.
		for (Block block : BuiltInRegistries.BLOCK) {
			Info item = block.asItem() == Items.AIR ? unknown : infos.get(block.asItem().getDescriptionId());
			infos.putIfAbsent(block.getDescriptionId(), item);
		}

		for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
			Info info = SpawnEggItem.byId(type).map(egg -> new Info(new ItemStack(egg), creatures)).orElseGet(() -> {
				Item sameName = BuiltInRegistries.ITEM.getValue(BuiltInRegistries.ENTITY_TYPE.getKey(type));
				return sameName == Items.AIR ? unknown : new Info(new ItemStack(sameName), other);
			});
			infos.putIfAbsent(type.getDescriptionId(), info);

			// Villagers are named after their job, see below.
			if (info.category() == creatures && type != EntityTypes.VILLAGER) {
				addGoal(creatures, type.getDescriptionId());
			}
		}

		for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
			if (profession.name().getContents() instanceof TranslatableContents name) {
				addGoal(creatures, name.getKey());
			}
		}
	}

	private void addGoal(Category category, String word) {
		if (KoreanNames.get(word).isPresent()) {
			goals.computeIfAbsent(category, key -> new ArrayList<>()).add(word);
			allGoals.add(word);
		}
	}

	/** False for what survival players can neither get nor mine. Checked against the loot, trades and recipes of 26.2. */
	private static boolean isObtainable(ItemStack stack, String word) {
		return !UNOBTAINABLE.contains(stack.getItem()) && !(Block.byItem(stack.getItem()) instanceof InfestedBlock)
				&& !word.endsWith(".effect.luck");
	}

	public List<String> goals(Category category) {
		return goals.getOrDefault(category, List.of());
	}

	public List<String> allGoals() {
		return allGoals;
	}

	public boolean isComplete(Category category) {
		return !goals(category).isEmpty() && goals(category).stream().allMatch(Discoveries.collection()::contains);
	}

	private Category addCategory(Component name, ItemStack icon) {
		Category category = new Category(name, icon);
		categories.add(category);
		return category;
	}

	public List<Category> categories() {
		return categories;
	}

	public Info info(String word) {
		Info info = infos.get(word);

		// Variants such as "entity.minecraft.villager.farmer" use the creature they belong to.
		for (String key = word; info == null && key.startsWith("entity.") && key.lastIndexOf('.') > "entity.".length();) {
			key = key.substring(0, key.lastIndexOf('.'));
			info = infos.get(key);
		}

		return info == null ? unknown : info;
	}
}
