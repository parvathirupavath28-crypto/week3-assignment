import java.util.Scanner;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class task3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter raw text input (end with an empty line):");
        StringBuilder rawTextBuilder = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if (line.trim().isEmpty()) {
                break;
            }
            rawTextBuilder.append(line).append("\n");
        }

        String rawText = rawTextBuilder.toString().trim();
        if (rawText.isEmpty()) {
            System.out.println("No text entered. Exiting.");
            scanner.close();
            return;
        }

        String normalizedText = rawText.replaceAll("[^a-zA-Z0-9\\s]", " ").toLowerCase();
        String[] words = normalizedText.trim().split("\\s+");

        Map<String, Integer> frequencyMap = buildWordFrequency(words);
        int wordCount = words.length;
        int sentenceCount = countSentences(rawText);
        int charCount = countCharacters(rawText);
        int syllableCount = countSyllables(words);
        double readability = calculateFleschScore(wordCount, sentenceCount, syllableCount);

        System.out.println("\n===== Text Analysis Toolkit Report =====");
        System.out.println("Original Text:\n" + rawText + "\n");
        System.out.println("Word count      : " + wordCount);
        System.out.println("Sentence count  : " + sentenceCount);
        System.out.println("Character count : " + charCount);
        System.out.println("Syllable count  : " + syllableCount);
        System.out.printf("Readability     : %.2f (Flesch Reading Ease)\n", readability);
        System.out.println("Top words       : " + topWords(frequencyMap, 5));
        System.out.println("\nTransformations:");
        System.out.println("  Uppercase     : " + rawText.toUpperCase());
        System.out.println("  Lowercase     : " + rawText.toLowerCase());
        System.out.println("  Title Case    : " + toTitleCase(rawText));
        System.out.println("  Reversed Text : " + reverseText(rawText));

        System.out.print("\nEnter shift for Caesar cipher (1-25): ");
        int shift = Integer.parseInt(scanner.nextLine().trim());
        shift = normalizeShift(shift);
        System.out.println("Caesar Cipher  : " + caesarCipher(rawText, shift));

        System.out.println("\n===== End of Report =====");
        scanner.close();
    }

    private static Map<String, Integer> buildWordFrequency(String[] words) {
        Map<String, Integer> frequencyMap = new HashMap<String, Integer>();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            Integer count = frequencyMap.get(word);
            if (count == null) {
                frequencyMap.put(word, 1);
            } else {
                frequencyMap.put(word, count + 1);
            }
        }
        return frequencyMap;
    }

    private static int countSentences(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '.' || c == '!' || c == '?') {
                count++;
            }
        }
        return Math.max(count, 1);
    }

    private static int countCharacters(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!Character.isWhitespace(c)) {
                count++;
            }
        }
        return count;
    }

    private static int countSyllables(String[] words) {
        int total = 0;
        for (String word : words) {
            total += estimateSyllables(word);
        }
        return Math.max(total, words.length);
    }

    private static int estimateSyllables(String word) {
        String lower = word.toLowerCase();
        int syllables = 0;
        boolean lastWasVowel = false;
        String vowels = "aeiouy";
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            boolean isVowel = vowels.indexOf(c) >= 0;
            if (isVowel && !lastWasVowel) {
                syllables++;
            }
            lastWasVowel = isVowel;
        }
        if (lower.endsWith("e") && syllables > 1) {
            syllables--;
        }
        return Math.max(syllables, 1);
    }

    private static double calculateFleschScore(int words, int sentences, int syllables) {
        double wordsPerSentence = words / (double) sentences;
        double syllablesPerWord = syllables / (double) words;
        return 206.835 - (1.015 * wordsPerSentence) - (84.6 * syllablesPerWord);
    }

    private static String topWords(Map<String, Integer> frequencyMap, int limit) {
        List<String> entries = new ArrayList<String>(frequencyMap.keySet());
        Collections.sort(entries, new java.util.Comparator<String>() {
            public int compare(String a, String b) {
                int diff = frequencyMap.get(b) - frequencyMap.get(a);
                if (diff == 0) {
                    return a.compareTo(b);
                }
                return diff;
            }
        });
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < Math.min(limit, entries.size()); i++) {
            String word = entries.get(i);
            if (i > 0) {
                result.append(", ");
            }
            result.append(word).append("(").append(frequencyMap.get(word)).append(")");
        }
        return result.toString();
    }

    private static String toTitleCase(String text) {
        StringBuilder builder = new StringBuilder();
        boolean capitalizeNext = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                capitalizeNext = true;
                builder.append(c);
            } else if (capitalizeNext) {
                builder.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                builder.append(Character.toLowerCase(c));
            }
        }
        return builder.toString();
    }

    private static String reverseText(String text) {
        StringBuilder builder = new StringBuilder(text);
        return builder.reverse().toString();
    }

    private static int normalizeShift(int shift) {
        if (shift < 0) {
            shift = 26 + (shift % 26);
        }
        shift = shift % 26;
        if (shift == 0) {
            shift = 1;
        }
        return shift;
    }

    private static String caesarCipher(String text, int shift) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isUpperCase(c)) {
                char shifted = (char) ('A' + (c - 'A' + shift) % 26);
                builder.append(shifted);
            } else if (Character.isLowerCase(c)) {
                char shifted = (char) ('a' + (c - 'a' + shift) % 26);
                builder.append(shifted);
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}

