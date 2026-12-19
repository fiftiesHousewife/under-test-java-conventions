package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// What in a regular expression can be written more simply: an escape it doesn't need (found by RegexReader), a class of
// one member, a non-capturing group that groups nothing, alternatives that are each one character, and spaces in a row.
final class RegexChecks {

    private static final Pattern ONE_MEMBER = Pattern.compile("\\[(\\\\[dDsSwWhHvV]|\\\\[pP]\\{\\w+}|\\w)]");

    private final boolean comments;
    private final List<String> findings = new ArrayList<>();

    private RegexChecks(final boolean comments) {
        this.comments = comments;
    }

    // comments: whether the expression may be read with Pattern.COMMENTS, which ignores spaces.
    static List<String> of(final String regex, final boolean comments) {
        final RegexChecks checks = new RegexChecks(comments);
        final List<List<RegexAtom>> whole = RegexReader.read(regex, comments, checks.findings);
        checks.alternatives(whole);
        if (whole.size() == 1 && whole.getFirst().size() == 1) {
            checks.wholeGroup(whole.getFirst().getFirst());
        }
        return checks.findings;
    }

    private void alternatives(final List<List<RegexAtom>> branches) {
        if (branches.size() > 1 && branches.stream().allMatch(RegexChecks::isOneCharacter)) {
            findings.add(join(branches) + " can be the class " + asClass(branches));
        }
        branches.forEach(this::branch);
    }

    private void branch(final List<RegexAtom> atoms) {
        int spaces = 0;
        for (final RegexAtom atom : atoms) {
            spaces = " ".equals(atom.text()) && !atom.quantified() ? spaces + 1 : spaces(spaces);
            atom(atom);
        }
        spaces(spaces);
    }

    private void atom(final RegexAtom atom) {
        if (atom.isClass() && ONE_MEMBER.matcher(atom.text()).matches()) {
            findings.add(atom.text() + " can be "
                    + atom.text().substring(1, atom.text().length() - 1));
        }
        if (atom.isNonCapturingGroup() && groupsNothing(atom)) {
            findings.add(atom.text() + " needs no group");
        }
        alternatives(atom.branches());
    }

    // A group that is the whole expression needs none for its alternatives; one reported already isn't reported again.
    private void wholeGroup(final RegexAtom atom) {
        if (atom.isNonCapturingGroup() && !atom.quantified() && !groupsNothing(atom)) {
            findings.add(atom.text() + " needs no group");
        }
    }

    // A group of one piece, unless that piece has its own quantifier, or of no alternatives, unless the group has one.
    private static boolean groupsNothing(final RegexAtom group) {
        final List<List<RegexAtom>> inside = group.branches();
        final boolean onePiece = inside.size() == 1
                && inside.getFirst().size() == 1
                && !inside.getFirst().getFirst().quantified();
        return onePiece || !group.quantified() && inside.size() == 1;
    }

    private int spaces(final int count) {
        if (count > 1 && !comments) {
            findings.add(count + " spaces in a row can be \" {" + count + "}\"");
        }
        return 0;
    }

    private static boolean isOneCharacter(final List<RegexAtom> branch) {
        return branch.size() == 1 && branch.getFirst().isOneCharacter();
    }

    private static String join(final List<List<RegexAtom>> branches) {
        return branches.stream().map(branch -> branch.getFirst().text()).collect(Collectors.joining("|"));
    }

    // Each character as a class needs it: escaped only if it means something there.
    private static String asClass(final List<List<RegexAtom>> branches) {
        return branches.stream()
                .map(branch -> branch.getFirst().text())
                .map(text -> text.substring(text.length() - 1))
                .map(character -> "\\[]^-&".contains(character) ? "\\" + character : character)
                .collect(Collectors.joining("", "[", "]"));
    }
}
