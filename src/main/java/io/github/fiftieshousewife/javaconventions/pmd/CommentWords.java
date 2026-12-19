package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// The words of a comment, and of the names in code, compared to find a comment that says only what the code already
// does. A comment's words are those left once filler is dropped: articles, prepositions, and the words any comment on a
// declaration could use, such as "returns", "creates" and "given". A name's words are its camel-case parts, and `++`,
// `--`, `+=` and `-=` are "increment", "decrement", "add" and "subtract". Each word is lower-cased and loses a plural
// or verb ending, so "hooks" is "hook" and "counting" is "count". A comment says no more than its code when every one
// of its words is among the code's.
final class CommentWords {

    private static final Pattern WORD = Pattern.compile("[A-Za-z]+");
    private static final Pattern NAME = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    private static final Pattern NAME_PART = Pattern.compile("[A-Z]+(?=[A-Z][a-z])|[A-Z]?[a-z]+|[A-Z]+");
    private static final Pattern INLINE_TAG = Pattern.compile("\\{@\\w+\\s*([^}]*)}");
    private static final Pattern HTML_TAG = Pattern.compile("</?[a-zA-Z][^>]*>");
    private static final Pattern STRING = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"");
    private static final Set<String> FILLER = Set.of(
            "a",
            "an",
            "the",
            "this",
            "that",
            "these",
            "those",
            "its",
            "it",
            "is",
            "are",
            "be",
            "of",
            "to",
            "for",
            "in",
            "on",
            "at",
            "by",
            "with",
            "from",
            "into",
            "and",
            "or",
            "as",
            "one",
            "given",
            "specified",
            "new",
            "instance",
            "object",
            "class",
            "method",
            "constructor",
            "function",
            "field",
            "value",
            "return",
            "returns",
            "get",
            "gets",
            "set",
            "sets",
            "create",
            "creates",
            "construct",
            "constructs",
            "make",
            "makes");
    private static final Map<String, String> OPERATORS =
            Map.of("++", "increment", "--", "decrement", "+=", "add", "-=", "subtract");
    private static final int SHORTEST_STEM = 3;
    private static final String[] ENDINGS = {"ing", "ed", "es", "s"};

    private CommentWords() {}

    // A comment's words, its Javadoc inline tags read as their text, filler and HTML left out.
    static Set<String> ofComment(final CharSequence comment) {
        final String text =
                HTML_TAG.matcher(INLINE_TAG.matcher(comment).replaceAll("$1")).replaceAll(" ");
        return matches(WORD, text)
                .flatMap(CommentWords::parts)
                .map(word -> word.toLowerCase(Locale.ROOT))
                .filter(word -> !FILLER.contains(word))
                .map(CommentWords::stem)
                .filter(word -> !FILLER.contains(word))
                .collect(Collectors.toSet());
    }

    // The words of each name in some code, and of the operators that have one, its string literals left out.
    static Set<String> ofCode(final CharSequence code) {
        final String withoutStrings = STRING.matcher(code).replaceAll(" ");
        final Stream<String> operators = OPERATORS.entrySet().stream()
                .filter(operator -> withoutStrings.contains(operator.getKey()))
                .map(Map.Entry::getValue);
        return Stream.concat(matches(NAME, withoutStrings).flatMap(CommentWords::parts), operators)
                .map(CommentWords::stem)
                .collect(Collectors.toSet());
    }

    // The words of each of some names.
    static Set<String> ofNames(final String... names) {
        return Arrays.stream(names)
                .flatMap(CommentWords::parts)
                .map(CommentWords::stem)
                .collect(Collectors.toSet());
    }

    // Whether a comment with these words says no more than the code: the code has each of them, if it has any.
    static boolean saysNoMore(final Set<String> comment, final Collection<String> code) {
        return code.containsAll(comment);
    }

    private static Stream<String> matches(final Pattern pattern, final CharSequence text) {
        return pattern.matcher(text).results().map(MatchResult::group);
    }

    private static Stream<String> parts(final String name) {
        return matches(NAME_PART, name);
    }

    private static String stem(final String word) {
        final String lower = word.toLowerCase(Locale.ROOT);
        return Arrays.stream(ENDINGS)
                .filter(ending -> lower.endsWith(ending)
                        && lower.length() - ending.length() >= SHORTEST_STEM
                        && !lower.endsWith("ss"))
                .findFirst()
                .map(ending -> lower.substring(0, lower.length() - ending.length()))
                .orElse(lower);
    }
}
