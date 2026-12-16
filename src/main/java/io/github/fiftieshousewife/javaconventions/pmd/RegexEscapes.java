package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.List;

// Reads an escape, past its backslash, noting one that needs no escape where it is: META is what has a meaning of its
// own outside a class, and CLASS_META inside one; escaped, any other punctuation is itself anyway. With comments, where
// the expression may be read with Pattern.COMMENTS, an escaped space or # is needed.
final class RegexEscapes {

    private static final String META = "\\^$.|?*+()[{";
    private static final String CLASS_META = "\\[]^-&";

    private final RegexCursor cursor;
    private final boolean comments;
    private final List<String> findings;

    RegexEscapes(final RegexCursor cursor, final boolean comments, final List<String> findings) {
        this.cursor = cursor;
        this.comments = comments;
        this.findings = findings;
    }

    void read(final boolean inClass) {
        if (cursor.atEnd()) {
            return;
        }
        final char escaped = cursor.next();
        if (Character.isLetterOrDigit(escaped)) {
            skipBody(escaped);
        } else if (needsNoEscape(escaped, inClass)) {
            findings.add("\\" + escaped + " needs no backslash" + (inClass ? " in a class" : ""));
        }
    }

    private boolean needsNoEscape(final char escaped, final boolean inClass) {
        if (comments && (Character.isWhitespace(escaped) || escaped == '#')) {
            return false;
        }
        return (inClass ? CLASS_META : META).indexOf(escaped) < 0;
    }

    private void skipBody(final char escaped) {
        if (escaped == 'Q') {
            cursor.skipPast("\\E");
        } else if (escaped == 'k') {
            cursor.skipPast(">");
        } else if ("pPxN".indexOf(escaped) >= 0 && cursor.nextIs("{")) {
            cursor.skipPast("}");
        }
    }
}
