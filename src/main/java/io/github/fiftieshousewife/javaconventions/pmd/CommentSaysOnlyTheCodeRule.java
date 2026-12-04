package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import net.sourceforge.pmd.lang.document.FileLocation;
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
    private static final Pattern MARKER = Pattern.compile("NOPMD|CHECKSTYLE|TODO|FIXME|NON-NLS|noinspection|@formatter");
    private static final Pattern LETTER = Pattern.compile("[A-Za-z]");

    /** Visits each source file. */
    public CommentSaysOnlyTheCodeRule() {
        super(ASTCompilationUnit.class);
    }

    @Override
    public Object visit(final ASTCompilationUnit file, final Object data) {
        final String[] lines = LINE.split(file.getTextDocument().getText(), -1);
        for (final List<JavaComment> comment : lineComments(file.getComments(), lines)) {
            final FileLocation first = comment.getFirst().getReportLocation();
            final int last = comment.getLast().getReportLocation().getStartLine();
            final String text = String.join(" ", comment.stream().map(line -> line.getText().toString()).toList());
            final String code = isOnItsOwnLine(comment.getFirst(), lines) ? nextCode(lines, last)
                : before(comment.getFirst(), lines);
            if (!MARKER.matcher(text).find() && LETTER.matcher(text).find()
                && CommentWords.saysNoMore(CommentWords.ofComment(text.replace("//", " ")), CommentWords.ofCode(code))) {
                asCtx(data).addViolationWithPosition(file, first.getStartLine(), last, getMessage());
            }
        }
        return data;
    }

    // The // comments, each run of them on consecutive lines of their own taken as one comment.
    private static List<List<JavaComment>> lineComments(final List<JavaComment> comments, final String[] lines) {
        final List<List<JavaComment>> grouped = new ArrayList<>();
        for (final JavaComment comment : comments) {
            if (!comment.getText().startsWith("//")) {
                continue;
            }
            final List<JavaComment> previous = grouped.isEmpty() ? null : grouped.getLast();
            final boolean continues = previous != null && isOnItsOwnLine(comment, lines)
                && isOnItsOwnLine(previous.getLast(), lines) && previous.getLast().getReportLocation().getStartLine()
                == comment.getReportLocation().getStartLine() - 1;
            if (continues) {
                previous.add(comment);
            } else {
                grouped.add(new ArrayList<>(List.of(comment)));
            }
        }
        return grouped;
    }

    private static boolean isOnItsOwnLine(final JavaComment comment, final String[] lines) {
        return before(comment, lines).isBlank();
    }

    // The code before a // comment on its line. A // comment runs to the end of its line; its column can't be used, as
    // PMD counts a tab as several.
    private static String before(final JavaComment comment, final String[] lines) {
        final String line = lines[comment.getReportLocation().getStartLine() - 1];
        final int at = line.lastIndexOf(comment.getText().toString());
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
