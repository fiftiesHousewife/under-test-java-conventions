package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.Map;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTExecutableDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFormalParameter;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;

/**
 * A {@code @param} tag that says no more than its parameter's name and type, such as {@code @param port the port}:
 * its description's words, once filler is dropped, are all words of the parameter's name or its type. Reported at the
 * parameter.
 */
public class ParamTagSaysOnlyTheNameRule extends AbstractJavaRulechainRule {

    /** Visits each method and constructor. */
    public ParamTagSaysOnlyTheNameRule() {
        super(ASTMethodDeclaration.class, ASTConstructorDeclaration.class);
    }

    @Override
    public Object visit(final ASTMethodDeclaration method, final Object data) {
        JavadocText.of(method).map(JavadocText::params).ifPresent(tags -> report(method, tags, data));
        return data;
    }

    @Override
    public Object visit(final ASTConstructorDeclaration constructor, final Object data) {
        JavadocText.of(constructor).map(JavadocText::params).ifPresent(tags -> report(constructor, tags, data));
        return data;
    }

    private void report(final ASTExecutableDeclaration declaration, final Map<String, String> tags, final Object data) {
        for (final ASTFormalParameter parameter : declaration.getFormalParameters()) {
            final String name = parameter.getVarId().getName();
            final String description = tags.get(name);
            if (description != null
                    && CommentWords.saysNoMore(
                            CommentWords.ofComment(description),
                            CommentWords.ofNames(
                                    name, parameter.getTypeNode().getText().toString()))) {
                asCtx(data).addViolation(parameter, name);
            }
        }
    }
}
