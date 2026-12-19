package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.sourceforge.pmd.lang.java.ast.JavadocComment;
import net.sourceforge.pmd.lang.java.ast.JavadocCommentOwner;

// A declaration's Javadoc, read as text without its markup: its first sentence, and its `@param` tags.
final class JavadocText {

    private static final Pattern BLOCK_TAG = Pattern.compile("(?m)^\\s*@");
    private static final Pattern SENTENCE_END = Pattern.compile("\\.(\\s|$)");
    private static final Pattern PARAM = Pattern.compile("(?ms)^\\s*@param\\s+(\\S+)[ \\t]*(.*?)(?=^\\s*@|\\z)");

    private final String text;

    private JavadocText(final String text) {
        this.text = text;
    }

    // The Javadoc of a declaration, if it has any that is not inherited.
    static Optional<JavadocText> of(final JavadocCommentOwner owner) {
        final JavadocComment comment = owner.getJavadocComment();
        if (comment == null) {
            return Optional.empty();
        }
        final String text = StreamSupport.stream(comment.getFilteredLines().spliterator(), false)
                .map(CharSequence::toString)
                .collect(Collectors.joining("\n"));
        return text.contains("{@inheritDoc}") ? Optional.empty() : Optional.of(new JavadocText(text));
    }

    // The first sentence: the text before the first block tag, up to its first full stop.
    String firstSentence() {
        final String description = BLOCK_TAG.split(text, 2)[0];
        return SENTENCE_END.split(description, 2)[0].strip();
    }

    // Each `@param` tag's description, by the name it documents.
    Map<String, String> params() {
        return PARAM.matcher(text)
                .results()
                .collect(Collectors.toMap(
                        match -> match.group(1), match -> match.group(2).strip(), (first, ignoredNext) -> first));
    }
}
