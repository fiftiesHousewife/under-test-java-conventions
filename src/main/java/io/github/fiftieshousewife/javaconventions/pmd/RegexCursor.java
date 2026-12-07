package io.github.fiftieshousewife.javaconventions.pmd;

// A position in a regular expression's text, moved on as RegexReader reads it.
final class RegexCursor {

    private final String text;
    private int at;

    RegexCursor(final String text) {
        this.text = text;
    }

    boolean atEnd() {
        return at >= text.length();
    }

    int position() {
        return at;
    }

    char next() {
        return text.charAt(at++);
    }

    // Whether the next character is one of these.
    boolean nextIs(final String characters) {
        return !atEnd() && characters.indexOf(text.charAt(at)) >= 0;
    }

    boolean skipIf(final String prefix) {
        final boolean found = text.startsWith(prefix, at);
        if (found) {
            at += prefix.length();
        }
        return found;
    }

    void skipPast(final String end) {
        final int found = text.indexOf(end, at);
        at = found < 0 ? text.length() : found + end.length();
    }

    String since(final int start) {
        return text.substring(start, at);
    }
}
