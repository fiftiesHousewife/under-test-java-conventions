package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTAnnotationTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTEnumDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTExecutableDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTRecordDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.JavaNode;
import net.sourceforge.pmd.lang.java.ast.JavadocCommentOwner;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;

/**
 * A Javadoc comment whose first sentence says no more than the name it documents, such as "A decider." on the
 * constructor of {@code Decider}, or "Returns the name." on {@code getName()}. Its words, once filler is dropped, are
 * all words of the type's name, or of the method's name and the type it returns.
 */
public class JavadocSaysOnlyTheNameRule extends AbstractJavaRulechainRule {

    /** Visits each type, method and constructor. */
    public JavadocSaysOnlyTheNameRule() {
        super(
                ASTClassDeclaration.class,
                ASTEnumDeclaration.class,
                ASTRecordDeclaration.class,
                ASTAnnotationTypeDeclaration.class,
                ASTMethodDeclaration.class,
                ASTConstructorDeclaration.class);
    }

    @Override
    public Object visitJavaNode(final JavaNode node, final Object data) {
        if (node instanceof final ASTTypeDeclaration type) {
            report(type, CommentWords.ofNames(type.getSimpleName()), data);
        } else if (node instanceof final ASTExecutableDeclaration declaration) {
            report(declaration, namesOf(declaration), data);
        }
        return data;
    }

    private void report(final JavadocCommentOwner owner, final Set<String> names, final Object data) {
        JavadocText.of(owner)
                .map(JavadocText::firstSentence)
                .filter(sentence -> !sentence.isEmpty())
                .filter(sentence -> CommentWords.saysNoMore(CommentWords.ofComment(sentence), names))
                .ifPresent(ignoredSentence -> asCtx(data).addViolation(owner));
    }

    private static Set<String> namesOf(final ASTExecutableDeclaration declaration) {
        if (declaration instanceof final ASTMethodDeclaration method) {
            return CommentWords.ofNames(
                    method.getName(), method.getResultTypeNode().getText().toString());
        }
        return CommentWords.ofNames(declaration.getName());
    }
}
