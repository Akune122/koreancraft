package koreancraft;

import java.util.List;

/** The text of the Hangul tab. */
final class HangulLessons {
	sealed interface Part permits Heading, Text, Letter, Example {
	}

	record Heading(String text) implements Part {
	}

	record Text(String text) implements Part {
	}

	/** One or more letters with their romanization and how they sound. */
	record Letter(String letters, String romanized, String sound) implements Part {
	}

	/** A word from the game, by translation key. "Said" respells it the way it sounds, or is null to show its letters. */
	record Example(String word, String said) implements Part {
	}

	record Chapter(String title, List<Part> parts) {
	}

	private HangulLessons() {
	}

	private static Example example(String word) {
		return new Example(word, null);
	}

	static final List<Chapter> CHAPTERS = List.of(
			new Chapter("1. Vowels", List.of(
					new Text("Hangul is an alphabet. Its letters are grouped into blocks, and each block is one syllable."),
					new Text("The Latin letters in yellow are the official romanization. They are only a rough guide, so try to remember the sound rather than the spelling."),
					new Heading("The basic vowels"),
					new Letter("ㅏ", "a", "like a in father"),
					new Letter("ㅓ", "eo", "between u in cut and aw in saw"),
					new Letter("ㅗ", "o", "like o in go, but short, with round lips"),
					new Letter("ㅜ", "u", "like oo in moon"),
					new Letter("ㅡ", "eu", "like oo in moon, but with the lips stretched flat"),
					new Letter("ㅣ", "i", "like ee in see"),
					new Letter("ㅐ", "ae", "like e in bed"),
					new Letter("ㅔ", "e", "like e in bed: most speakers say ㅐ and ㅔ the same way"),
					new Heading("One more stroke adds a y"),
					new Letter("ㅑ", "ya", "y + ㅏ"),
					new Letter("ㅕ", "yeo", "y + ㅓ"),
					new Letter("ㅛ", "yo", "y + ㅗ"),
					new Letter("ㅠ", "yu", "y + ㅜ, like you"),
					new Letter("ㅒ", "yae", "y + ㅐ, like ye in yes"),
					new Letter("ㅖ", "ye", "y + ㅔ, like ye in yes"),
					new Heading("Two vowels in one"),
					new Letter("ㅘ", "wa", "ㅗ + ㅏ, said quickly"),
					new Letter("ㅝ", "wo", "ㅜ + ㅓ, close to wo in won"),
					new Letter("ㅟ", "wi", "like we"),
					new Letter("ㅢ", "ui", "ㅡ + ㅣ, said quickly"),
					new Letter("ㅙ ㅚ ㅞ", "wae, oe, we", "like we in wet: most speakers say all three the same way"),
					new Heading("Try to read"),
					example("entity.minecraft.cow"),
					example("entity.minecraft.fox"),
					example("block.minecraft.anvil"),
					example("item.minecraft.shears"),
					example("item.minecraft.apple"))),
			new Chapter("2. Consonants", List.of(
					new Text("When two romanizations are given, the first is for the start of a syllable and the second for the end."),
					new Heading("The basic consonants"),
					new Letter("ㄱ", "g / k", "between g and k"),
					new Letter("ㄴ", "n", "like n in no"),
					new Letter("ㄷ", "d / t", "between d and t"),
					new Letter("ㄹ", "r / l", "a quick tap, like tt in the American water. At the end, like l"),
					new Letter("ㅁ", "m", "like m in moon"),
					new Letter("ㅂ", "b / p", "between b and p"),
					new Letter("ㅅ", "s / t", "like s in see. Before ㅣ, like sh"),
					new Letter("ㅇ", "- / ng", "silent at the start. At the end, like ng in sing"),
					new Letter("ㅈ", "j / t", "between j and ch"),
					new Letter("ㅎ", "h", "like h in house"),
					new Heading("With a puff of air"),
					new Letter("ㅋ", "k", "like k in key"),
					new Letter("ㅌ", "t", "like t in tea"),
					new Letter("ㅍ", "p", "like p in pie"),
					new Letter("ㅊ", "ch", "like ch in cheese"),
					new Heading("Tight, with no air at all"),
					new Letter("ㄲ", "kk", "like k in sky"),
					new Letter("ㄸ", "tt", "like t in stay"),
					new Letter("ㅃ", "pp", "like p in spy"),
					new Letter("ㅆ", "ss", "a strong, tight s"),
					new Letter("ㅉ", "jj", "a tight j: English has nothing like it"),
					new Heading("Try to read"),
					example("entity.minecraft.pig"),
					example("entity.minecraft.rabbit"),
					example("item.minecraft.bread"),
					example("entity.minecraft.sheep"),
					example("entity.minecraft.horse"))),
			new Chapter("3. Syllables", List.of(
					new Text("A block always starts with a consonant, then has a vowel. A last consonant can be added at the bottom. Read from left to right, then down."),
					new Heading("Where the vowel goes"),
					new Letter("나", "na", "tall vowels (ㅏ ㅑ ㅓ ㅕ ㅣ ㅐ ㅔ) go to the right: ㄴ + ㅏ"),
					new Letter("소", "so", "flat vowels (ㅗ ㅛ ㅜ ㅠ ㅡ) go below: ㅅ + ㅗ"),
					new Letter("과", "gwa", "double vowels wrap around: ㄱ + ㅘ"),
					new Heading("The silent ㅇ"),
					new Letter("아", "a", "a syllable that starts with a vowel sound is written with a silent ㅇ: ㅇ + ㅏ"),
					new Heading("The bottom consonant"),
					new Letter("돌", "dol", "ㄷ + ㅗ, then ㄹ underneath"),
					new Letter("양", "yang", "the first ㅇ is silent, the last one is ng: ㅇ + ㅑ + ㅇ"),
					new Heading("Try to read"),
					example("block.minecraft.stone"),
					example("item.minecraft.book"),
					example("item.minecraft.coal"),
					example("item.minecraft.clock"),
					example("entity.minecraft.wolf"))),
			new Chapter("4. Last letters", List.of(
					new Text("Many consonants can be written at the bottom of a block, but only seven sounds are possible there."),
					new Letter("ㄱ ㅋ ㄲ", "k", "stop the sound in the throat"),
					new Letter("ㄴ", "n", "like n in sun"),
					new Letter("ㄷ ㅌ ㅅ ㅆ ㅈ ㅊ ㅎ", "t", "stop the sound with the tongue"),
					new Letter("ㄹ", "l", "like l in light"),
					new Letter("ㅁ", "m", "like m in sum"),
					new Letter("ㅂ ㅍ", "p", "stop the sound with the lips"),
					new Letter("ㅇ", "ng", "like ng in sing"),
					new Text("For k, t and p, hold the sound and let no air out: 책 ends before you hear a real k."),
					new Heading("Two letters at the bottom"),
					new Text("At the end of a word, only one of the two is heard. In 흙 (heuk), the ㄹ is silent."),
					new Heading("Try to read"),
					example("block.minecraft.dirt"),
					example("item.minecraft.bow"),
					example("item.minecraft.iron_shovel"),
					example("item.minecraft.feather"),
					example("entity.minecraft.bee"))),
			new Chapter("5. Sound changes", List.of(
					new Text("Some letters change when syllables meet. The word is still written the same way. In brackets, you can see how it sounds."),
					new Heading("Sliding over"),
					new Text("Before a silent ㅇ, the bottom consonant moves to the next syllable."),
					new Example("block.minecraft.ice", "어름"),
					new Heading("Through the nose"),
					new Text("Before ㄴ or ㅁ, a final k becomes ng, t becomes n and p becomes m."),
					new Example("block.minecraft.birch_log", "자장나무 원목"),
					new Heading("ㄹ next to ㄴ"),
					new Text("Together they usually sound like a double l."),
					new Example("block.minecraft.jungle_log", "정글라무 원목"),
					new Heading("ㄹ after other consonants"),
					new Text("After most other final consonants, ㄹ sounds like n. A final p before it then becomes m."),
					new Example("block.minecraft.stone_pressure_plate", "돌 암녁판"),
					new Heading("ㅎ adds a puff of air"),
					new Text("ㄱ, ㄷ, ㅂ or ㅈ next to ㅎ becomes ㅋ, ㅌ, ㅍ or ㅊ."),
					new Example("block.minecraft.pointed_dripstone", "뾰조칸 점적썩"),
					new Heading("Tighter sounds"),
					new Text("After a final k, t or p, the letters ㄱ ㄷ ㅂ ㅅ ㅈ become tight. The romanization doesn't show it."),
					new Example("item.minecraft.brick", "벽똘"),
					new Heading("An extra n"),
					new Text("In some compound words, an n sound appears before a y sound. In 물약 (medicine, potion) it then becomes l because of the ㄹ. These words have to be learned one by one."),
					new Example("item.minecraft.potion.effect.healing", "치유의 물략"))));
}
