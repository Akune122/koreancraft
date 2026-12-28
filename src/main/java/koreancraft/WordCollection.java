package koreancraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * The words the player has discovered, shared by all worlds and saved in one file.
 * A word is identified by its translation key, such as "block.minecraft.stone".
 */
public final class WordCollection {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path file;
	private final Map<String, Instant> discovered = new LinkedHashMap<>();

	public WordCollection(Path file) {
		this.file = file;
		load();
	}

	public boolean contains(String word) {
		return discovered.containsKey(word);
	}

	/** Words in the order they were discovered, with the time of discovery. */
	public Map<String, Instant> words() {
		return Collections.unmodifiableMap(discovered);
	}

	/** Returns true if the word is new. Call save() afterwards. */
	public boolean add(String word) {
		return discovered.putIfAbsent(word, Instant.now().truncatedTo(ChronoUnit.SECONDS)) == null;
	}

	private void load() {
		if (!Files.exists(file)) {
			return;
		}

		try {
			JsonObject words = JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("words");
			Map<String, Instant> loaded = new LinkedHashMap<>();
			words.entrySet().forEach(entry -> loaded.put(entry.getKey(),
					Instant.parse(entry.getValue().getAsJsonObject().get("discovered").getAsString())));
			discovered.putAll(loaded);
		} catch (IOException | RuntimeException e) {
			KoreanCraft.LOGGER.error("Could not read the word collection {}", file, e);
			keepUnreadableFile();
		}
	}

	/** Moves an unreadable file aside, so that the next save doesn't destroy it. */
	private void keepUnreadableFile() {
		Path backup = file.resolveSibling(file.getFileName() + ".unreadable-" + System.currentTimeMillis());

		try {
			Files.move(file, backup);
			KoreanCraft.LOGGER.error("Kept the unreadable word collection as {}", backup);
		} catch (IOException e) {
			KoreanCraft.LOGGER.error("Could not back up the word collection", e);
		}
	}

	public void save() {
		JsonObject words = new JsonObject();
		discovered.forEach((word, time) -> {
			JsonObject details = new JsonObject();
			details.addProperty("discovered", time.toString());
			words.add(word, details);
		});

		JsonObject root = new JsonObject();
		root.addProperty("version", 1);
		root.add("words", words);

		try {
			// Write to a second file first, so that a crash can't leave a half-written collection.
			Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
			Files.createDirectories(file.getParent());
			Files.writeString(temporary, GSON.toJson(root));
			Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			KoreanCraft.LOGGER.error("Could not save the word collection {}", file, e);
		}
	}
}
