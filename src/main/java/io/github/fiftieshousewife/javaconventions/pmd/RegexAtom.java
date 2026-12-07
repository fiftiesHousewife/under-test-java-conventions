package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.List;

// One piece of a regular expression, as RegexReader reads it: its text without its quantifier, whether a quantifier
// follows it, and the alternatives inside it if it is a group. What kind of piece it is shows in its text.
record RegexAtom(String text, boolean quantified, List<List<RegexAtom>> branches) {

    private static final String NOT_CHARACTERS = "^$.[(\\";

    // One character, written plainly or escaped, with no quantifier: not \d, a class, a group, or ^, $ or .
    boolean isOneCharacter() {
        return !quantified && (isPlainCharacter() || isEscapedPunctuation());
    }

    boolean isClass() {
        return text.startsWith("[");
    }

    boolean isNonCapturingGroup() {
        return text.startsWith("(?:");
    }

    private boolean isPlainCharacter() {
        return text.length() == 1 && NOT_CHARACTERS.indexOf(text.charAt(0)) < 0;
    }

    private boolean isEscapedPunctuation() {
        return text.length() == 2 && text.charAt(0) == '\\' && !Character.isLetterOrDigit(text.charAt(1));
    }
}
