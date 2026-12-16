package com.timestored.misc;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public final class TextWrapper {
    private final WrapStrategy strategy;
    private final Predicate<Character> delimiter;
    private final int width;

    TextWrapper(WrapStrategy strategy, Predicate<Character> delimiter, int width) {
        this.strategy = strategy;
        this.delimiter = delimiter;
        this.width = width;
    }

    public static TextWrapper forWidth(int i) {
        return new TextWrapper(Strategy.SOFT, Character::isWhitespace, i);
    }

    public TextWrapper hard() {
        return new TextWrapper(Strategy.HARD, this.delimiter, this.width);
    }

    public TextWrapper respectExistingBreaks() {
        return new TextWrapper(this.strategy, c -> c == ' ' || c == '\t', this.width);
    }

    public String wrap(String text) {
        return this.strategy.wrap(split(text, this.delimiter), this.width);
    }

    /**
     * Equivalent to Guava's Splitter.on(delimiter).split(text).
     * Splits on every matching character and retains empty tokens, exactly like Guava.
     */
    private static List<String> split(String text, Predicate<Character> delimiter) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (delimiter.test(c)) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }

    /**
     * Equivalent to Guava's Splitter.fixedLength(width).split(text).
     * Chunks the string into slices of at most `width` characters.
     */
    private static List<String> splitFixedLength(String text, int width) {
        if (width <= 0) {
            throw new IllegalArgumentException("width must be positive: " + width);
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i < text.length(); i += width) {
            result.add(text.substring(i, Math.min(i + width, text.length())));
        }
        return result;
    }

    enum Strategy implements WrapStrategy {
        HARD {
            public String wrap(Iterable<String> words, int width) {
                // Joiner.on('\n').join(Splitter.fixedLength(width).split(Joiner.on(' ').join(words)))
                return String.join("\n", splitFixedLength(String.join(" ", words), width));
            }
        },

        SOFT {
            public String wrap(Iterable<String> words, int width) {
                StringBuilder sb = new StringBuilder();
                int lineLength;
                Iterator<String> iterator = words.iterator();
                if (iterator.hasNext()) {
                    sb.append(iterator.next());
                    lineLength = sb.length();
                    while (iterator.hasNext()) {
                        String word = iterator.next();
                        if (word.length() + 1 + lineLength > width) {
                            sb.append('\n');
                            lineLength = 0;
                        } else {
                            lineLength++;
                            sb.append(' ');
                        }
                        sb.append(word);
                        lineLength += word.length();
                    }
                }
                return sb.toString();
            }
        }
    }

    interface WrapStrategy {
        String wrap(Iterable<String> param1Iterable, int param1Int);
    }
}