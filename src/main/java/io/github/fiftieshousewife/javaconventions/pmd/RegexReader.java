package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.ArrayList;
import java.util.List;

// Reads a regular expression into its alternatives, each a list of atoms, noting as it goes each character escaped that
// needs no escape there (RegexEscapes). It reads an invalid expression as far as it can.
final class RegexReader {

    private final RegexCursor cursor;
    private final RegexEscapes escapes;

    private RegexReader(final String regex, final boolean comments, final List<String> findings) {
        this.cursor = new RegexCursor(regex);
        this.escapes = new RegexEscapes(cursor, comments, findings);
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
            case '\\' -> escapes.read(false);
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
            escapes.read(true);
            return depth;
        }
        if (next == '[') {
            return depth + 1;
        }
        return next == ']' ? depth - 1 : depth;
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
