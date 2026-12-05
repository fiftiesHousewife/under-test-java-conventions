package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import net.sourceforge.pmd.lang.java.ast.ASTArgumentList;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTExecutableDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTFieldAccess;
import net.sourceforge.pmd.lang.java.ast.ASTLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTThisExpression;
import net.sourceforge.pmd.lang.java.ast.ASTTypeExpression;
import net.sourceforge.pmd.lang.java.ast.ASTVariableAccess;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;

/**
 * Advice: the same lookup, on the same receiver with the same arguments, made more than once in one method or
 * constructor, such as one map lookup written four times. A lookup is a call named like one ({@code get...},
 * {@code is...}, {@code has...}, {@code contains...}, {@code find...}, {@code lookup...}, {@code resolve...}) taking
 * at least one argument, on a variable, field, {@code this} or class, with only variables, fields and literals as
 * arguments. Reported at its second appearance.
 */
public class RepeatedLookupRule extends AbstractJavaRulechainRule {

    private static final Pattern LOOKUP = Pattern.compile("(get|is|has|contains|find|lookup|resolve)([A-Z].*)?");
    private static final Pattern SPACE = Pattern.compile("\\s+");
    private static final List<Class<? extends ASTExpression>> PLAIN =
        List.of(ASTVariableAccess.class, ASTThisExpression.class, ASTTypeExpression.class, ASTLiteral.class);

    /** Visits each method and constructor. */
    public RepeatedLookupRule() {
        super(ASTMethodDeclaration.class, ASTConstructorDeclaration.class);
    }

    @Override
    public Object visit(final ASTMethodDeclaration method, final Object data) {
        report(method, data);
        return data;
    }

    @Override
    public Object visit(final ASTConstructorDeclaration constructor, final Object data) {
        report(constructor, data);
        return data;
    }

    private void report(final ASTExecutableDeclaration declaration, final Object data) {
        final Set<String> seen = new HashSet<>();
        final Set<String> reported = new HashSet<>();
        final List<ASTMethodCall> lookups = declaration.descendants(ASTMethodCall.class)
            .filter(RepeatedLookupRule::isLookup).toList();
        for (final ASTMethodCall call : lookups) {
            final String text = SPACE.matcher(call.getText()).replaceAll("");
            if (!seen.add(text) && reported.add(text)) {
                asCtx(data).addViolation(call);
            }
        }
    }

    private static boolean isLookup(final ASTMethodCall call) {
        final ASTArgumentList arguments = call.getArguments();
        return LOOKUP.matcher(call.getMethodName()).matches() && isPlain(call.getQualifier())
            && !arguments.isEmpty() && arguments.toStream().all(RepeatedLookupRule::isPlain);
    }

    private static boolean isPlain(final ASTExpression expression) {
        return PLAIN.stream().anyMatch(type -> type.isInstance(expression))
            || expression instanceof final ASTFieldAccess field && isPlain(field.getQualifier());
    }
}
