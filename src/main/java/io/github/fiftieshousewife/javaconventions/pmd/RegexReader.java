package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.ArrayList;
import java.util.List;

// Reads a regular expression into its alternatives, each a list of atoms, noting as it goes each character escaped that
// needs no escape there: META is what has a meaning of its own outside a class, and CLASS_META inside one; escaped, any
// other punctuation is itself anyway. It reads an invalid expression as far as it can.
final class RegexReader {

    private static final String META = "\\^$.|?*+()[{";
    private static final String CLASS_META = "\\[]^-&";

    private final RegexCursor cursor;
    private final boolean comments;
    private final List<String> findings;

    private RegexReader(final String regex, final boolean comments, final List<String> findings) {
        this.cursor = new RegexCursor(regex);
        this.comments = comments;
        this.findings = findings;
    }

    // comments: whether the expression may be read with Pattern.COMMENTS, where an escaped space or # is needed.
    static List<List<RegexAtom>> read(final String regex, final boolean comments, final List<String> findings) {
        return new RegexReader(regex, comments, findings).alternatives();
    }

    private List<List<RegexAtom>> alternatives() {
        final List<List<RegexAtom>> branches = new ArrayList<>();
        branches.add(new ArrayList<>());
        while (!cursor.atEnd() && !cursor.nextIs(")")) {
            if (cursor.skipIf("|")) {
                branches.add(new ArrayList<>());
            } else {
                branches.getLast().add(atom());
            }
        }
        return branches;
    }

    private RegexAtom atom() {
        final int start = cursor.position();
        List<List<RegexAtom>> branches = List.of();
        switch (cursor.next()) {
            case '(' -> branches = group();
            case '[' -> characterClass();
            case '\\' -> escape(false);
            default -> {
                // a character, or ^, $ or ., read whole already
            }
        }
        final String text = cursor.since(start);
        return new RegexAtom(text, quantifier(), branches);
    }

    private List<List<RegexAtom>> group() {
        if (!cursor.skipIf("?:") && cursor.nextIs("?")) {
            skipGroupHeader();
        }
        final List<List<RegexAtom>> branches = alternatives();
        cursor.skipIf(")");
        return branches;
    }

    // Past a group's header, such as ?<= or ?<name> or ?i: but not past the ) of flags alone, such as (?i).
    private void skipGroupHeader() {
        while (!cursor.atEnd() && !cursor.nextIs(":=!>)")) {
            cursor.next();
        }
        if (cursor.nextIs(":=!>")) {
            cursor.next();
        }
    }

    private void characterClass() {
        cursor.skipIf("^");
        cursor.skipIf("]");
        int depth = 0;
        while (!cursor.atEnd() && (depth > 0 || !cursor.nextIs("]"))) {
            depth = classMember(depth);
        }
        cursor.skipIf("]");
    }

    private int classMember(final int depth) {
        final char next = cursor.next();
        if (next == '\\') {
            escape(true);
            return depth;
        }
        if (next == '[') {
            return depth + 1;
        }
        return next == ']' ? depth - 1 : depth;
    }

    private void escape(final boolean inClass) {
        if (cursor.atEnd()) {
            return;
        }
        final char escaped = cursor.next();
        if (Character.isLetterOrDigit(escaped)) {
            skipEscapeBody(escaped);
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

    private void skipEscapeBody(final char escaped) {
        if (escaped == 'Q') {
            cursor.skipPast("\\E");
        } else if (escaped == 'k') {
            cursor.skipPast(">");
        } else if ("pPxN".indexOf(escaped) >= 0 && cursor.nextIs("{")) {
            cursor.skipPast("}");
        }
    }

    private boolean quantifier() {
        if (!cursor.nextIs("?*+{")) {
            return false;
        }
        if (cursor.nextIs("{")) {
            cursor.skipPast("}");
        } else {
            cursor.next();
        }
        cursor.skipIf("?");
        cursor.skipIf("+");
        return true;
    }
}
