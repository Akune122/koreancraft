package koreancraft;

import java.util.Map;
import java.util.Set;

/**
 * Writes Korean in Latin letters with the official Revised Romanization, which follows the pronunciation.
 * Sound changes between separate words are not applied.
 */
public final class Romanizer {
	private static final int FIRST_SYLLABLE = 0xAC00;
	private static final int LAST_SYLLABLE = 0xD7A3;

	private static final String INITIALS = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ";
	private static final String VOWELS = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ";
	private static final String FINALS = " ㄱㄲㄳㄴㄵㄶㄷㄹㄺㄻㄼㄽㄾㄿㅀㅁㅂㅄㅅㅆㅇㅈㅊㅋㅌㅍㅎ";
	private static final String[] INITIAL_LETTERS = {"g", "kk", "n", "d", "tt", "r", "m", "b", "pp", "s", "ss", "", "j", "jj", "ch", "k", "t", "p", "h"};
	private static final String[] VOWEL_LETTERS = {"a", "ae", "ya", "yae", "eo", "e", "yeo", "ye", "o", "wa", "wae", "oe", "yo", "u", "wo", "we", "wi", "yu", "eu", "ui", "i"};
	/** Final consonants at the end of a word or before another consonant. */
	private static final String[] FINAL_LETTERS = {"", "k", "k", "k", "n", "n", "n", "t", "l", "k", "m", "l", "l", "l", "p", "l", "m", "p", "p", "t", "t", "ng", "t", "t", "k", "t", "p", "t"};
	/** Final consonants that move to the next syllable because it starts with a vowel. */
	private static final String[] LINKED_LETTERS = {"", "g", "kk", "ks", "n", "nj", "n", "d", "r", "lg", "lm", "lb", "ls", "lt", "lp", "r", "m", "b", "ps", "s", "ss", "ng", "j", "ch", "k", "t", "p", ""};

	/** Words whose pronunciation the regular rules can't predict, respelled the way they sound. */
	private static final Map<String, String> IRREGULAR = Map.of(
			"색유리", "생뉴리",
			"꽃잎", "꼰닙",
			"수련잎", "수련닙",
			"흘림잎", "흘림닙",
			"물약", "물략",
			"투척용", "투청뇽",
			"긁개", "글개");

	/** Verb and adjective endings whose h merges with the consonant before it. In nouns the h is written. */
	private static final Set<Character> MERGING_H = Set.of('한', '함', '할', '해', '했', '혀', '히', '힌', '힘');

	private Romanizer() {
	}

	public static String romanize(String korean) {
		String text = korean;

		for (Map.Entry<String, String> word : IRREGULAR.entrySet()) {
			text = text.replace(word.getKey(), word.getValue());
		}

		StringBuilder result = new StringBuilder();
		String initial = null;

		for (int i = 0; i < text.length(); i++) {
			char syllable = text.charAt(i);

			if (!isSyllable(syllable)) {
				result.append(syllable);
				initial = null;
				continue;
			}

			int index = syllable - FIRST_SYLLABLE;
			result.append(initial != null ? initial : INITIAL_LETTERS[index / 588]);
			result.append(VOWEL_LETTERS[index % 588 / 28]);
			int last = index % 28;

			if (i + 1 < text.length() && isSyllable(text.charAt(i + 1))) {
				String[] joined = join(last, text.charAt(i + 1));
				result.append(joined[0]);
				initial = joined[1];
			} else {
				result.append(FINAL_LETTERS[last]);
				initial = null;
			}
		}

		return result.toString();
	}

	/** Splits Korean into its letters, such as "ㄷ+ㅗ+ㄹ". Syllables are separated by spaces. */
	public static String letters(String korean) {
		StringBuilder result = new StringBuilder();

		for (char syllable : korean.toCharArray()) {
			if (!isSyllable(syllable)) {
				continue;
			}

			int index = syllable - FIRST_SYLLABLE;
			result.append(result.isEmpty() ? "" : "  ").append(INITIALS.charAt(index / 588)).append('+').append(VOWELS.charAt(index % 588 / 28));

			if (index % 28 != 0) {
				result.append('+').append(FINALS.charAt(index % 28));
			}
		}

		return result.toString();
	}

	private static boolean isSyllable(char c) {
		return c >= FIRST_SYLLABLE && c <= LAST_SYLLABLE;
	}

	/** Returns how a final consonant and the start of the next syllable are written together. */
	private static String[] join(int last, char next) {
		int first = (next - FIRST_SYLLABLE) / 588;
		int vowel = (next - FIRST_SYLLABLE) % 588 / 28;
		char finalJamo = FINALS.charAt(last);
		char initialJamo = INITIALS.charAt(first);
		String end = FINAL_LETTERS[last];
		String start = INITIAL_LETTERS[first];

		if (last == 0) {
			return pair("", start);
		}

		if (initialJamo == 'ㅇ') {
			boolean beforeI = VOWEL_LETTERS[vowel].equals("i");

			if (beforeI && finalJamo == 'ㄷ') {
				return pair("", "j");
			} else if (beforeI && finalJamo == 'ㅌ') {
				return pair("", "ch");
			}

			return pair(LINKED_LETTERS[last], "");
		}

		if (finalJamo == 'ㅎ' || finalJamo == 'ㄶ' || finalJamo == 'ㅀ') {
			String rest = finalJamo == 'ㅎ' ? "" : end;

			switch (initialJamo) {
				case 'ㄱ': return pair(rest, "k");
				case 'ㄷ': return pair(rest, "t");
				case 'ㅈ': return pair(rest, "ch");
				case 'ㅅ': return pair(rest, "s");
				default: break;
			}
		}

		if (initialJamo == 'ㅎ' && MERGING_H.contains(next)) {
			switch (end) {
				case "k": return pair("", "k");
				case "p": return pair("", "p");
				case "t": return pair("", finalJamo == 'ㅈ' || finalJamo == 'ㄷ' ? "ch" : "t");
				default: break;
			}
		}

		if (initialJamo == 'ㄴ' || initialJamo == 'ㅁ' || initialJamo == 'ㄹ') {
			if (end.equals("l")) {
				return pair("l", initialJamo == 'ㅁ' ? "m" : "l");
			} else if (end.equals("n") && initialJamo == 'ㄹ') {
				return pair("l", "l");
			}

			String nasal = switch (end) {
				case "k" -> "ng";
				case "t" -> "n";
				case "p" -> "m";
				default -> end;
			};
			return pair(nasal, initialJamo == 'ㅁ' ? "m" : "n");
		}

		return pair(end, start);
	}

	private static String[] pair(String end, String start) {
		return new String[] {end, start};
	}
}
