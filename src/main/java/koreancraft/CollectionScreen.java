package koreancraft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** What the "My Words" and "Progress" tabs share: the categories on the left. */
abstract class CollectionScreen extends TabScreen {
	/** Null when all categories are shown. */
	protected Words.Category category;

	CollectionScreen(Component title, Words catalog, Words.Category category) {
		super(title, catalog);
		this.category = category;
	}

	/** The text for a category, where null stands for all of them. Returns null to leave the category out. */
	protected abstract Component categoryLabel(Words.Category candidate);

	protected abstract void categoryChanged();

	@Override
	protected List<SideEntry> sideEntries() {
		List<SideEntry> entries = new ArrayList<>();
		addCategory(entries, null);
		catalog.categories().forEach(candidate -> addCategory(entries, candidate));
		return entries;
	}

	private void addCategory(List<SideEntry> entries, Words.Category candidate) {
		Component label = categoryLabel(candidate);

		if (label != null) {
			entries.add(new SideEntry(label, candidate == null ? ItemStack.EMPTY : candidate.icon(), () -> category == candidate, () -> {
				category = candidate;
				categoryChanged();
			}));
		}
	}
}
