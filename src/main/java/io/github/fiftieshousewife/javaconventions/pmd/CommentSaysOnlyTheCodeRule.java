package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.JavaComment;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;

/**
 * A {@code //} comment that says no more than the code it is about, such as {@code // increment the count} above
 * {@code count++;}: its words, once filler is dropped, are all words of the names on the next line of code, or of the
 * code before it on its own line. Consecutive {@code //} lines are one comment. A comment that marks something for a
 * tool (NOPMD, CHECKSTYLE, a TODO) is left alone.
 */
public class CommentSaysOnlyTheCodeRule extends AbstractJavaRulechainRule {

    private static final Pattern LINE = Pattern.compile("\\r\\n|\\r|\\n");
    private static final Pattern MARKER =
            Pattern.compile("NOPMD|CHECKSTYLE|TODO|FIXME|NON-NLS|noinspection|@formatter");
    private static final Pattern LETTER = Pattern.compile("[A-Za-z]");

    /** Visits each source file. */
    public CommentSaysOnlyTheCodeRule() {
        super(ASTCompilationUnit.class);
    }

    @Override
    public Object visit(final ASTCompilationUnit file, final Object data) {
        final String[] lines = LINE.split(file.getTextDocument().getText(), -1);
        for (final List<JavaComment> comment : lineComments(file.getComments(), lines)) {
            if (saysOnlyTheCode(comment, lines)) {
                final int first = comment.getFirst().getReportLocation().getStartLine();
                asCtx(data).addViolationWithPosition(file, first, lastLine(comment), getMessage());
            }
        }
        return data;
    }

    private static boolean saysOnlyTheCode(final List<JavaComment> comment, final String[] lines) {
        final String text = String.join(
                        " ",
                        comment.stream().map(line -> line.getText().toString()).toList())
                .replace("//", " ");
        final String code = isOnItsOwnLine(comment.getFirst(), lines)
                ? nextCode(lines, lastLine(comment))
                : before(comment.getFirst(), lines);
        return !MARKER.matcher(text).find()
                && LETTER.matcher(text).find()
                && CommentWords.saysNoMore(CommentWords.ofComment(text), CommentWords.ofCode(code));
    }

    private static int lastLine(final List<JavaComment> comment) {
        return comment.getLast().getReportLocation().getStartLine();
    }

    // The // comments, each run of them on consecutive lines of their own taken as one comment.
    private static List<List<JavaComment>> lineComments(final List<JavaComment> comments, final String[] lines) {
        final List<List<JavaComment>> grouped = new ArrayList<>();
        for (final JavaComment comment :
                comments.stream().filter(it -> it.getText().startsWith("//")).toList()) {
            if (!grouped.isEmpty() && continues(grouped.getLast().getLast(), comment, lines)) {
                grouped.getLast().add(comment);
            } else {
                grouped.add(new ArrayList<>(List.of(comment)));
            }
        }
        return grouped;
    }

    // Whether a comment is on the line after the previous one, both on lines of their own.
    private static boolean continues(final JavaComment previous, final JavaComment comment, final String[] lines) {
        return isOnItsOwnLine(previous, lines)
                && isOnItsOwnLine(comment, lines)
                && previous.getReportLocation().getStartLine()
                        == comment.getReportLocation().getStartLine() - 1;
    }

    private static boolean isOnItsOwnLine(final JavaComment comment, final String[] lines) {
        return before(comment, lines).isBlank();
    }

    // The code before a // comment on its line. A // comment runs to the end of its line, its text with the line's end;
    // its column can't be used, as PMD counts a tab as several.
    private static String before(final JavaComment comment, final String[] lines) {
        final String line = lines[comment.getReportLocation().getStartLine() - 1];
        final int at = line.lastIndexOf(comment.getText().toString().strip());
        return at < 0 ? "" : line.substring(0, at);
    }

    private static String nextCode(final String[] lines, final int after) {
        for (int index = after; index < lines.length; index++) {
            final String line = lines[index].strip();
            if (!line.isEmpty() && !line.startsWith("//")) {
                return line;
            }
        }
        return "";
    }
}
