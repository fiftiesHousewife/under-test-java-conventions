package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.regex.Pattern;

import net.sourceforge.pmd.lang.java.ast.ASTLambdaParameter;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;

/**
 * A lambda parameter the lambda never uses, such as {@code key} in
 * {@code computeIfAbsent(name, key -> new ArrayList<>())}. The functional interface fixes the parameter, so it can't be
 * removed; named {@code _} (Java 22 and later), or a name starting {@code ignored} or {@code unused} before, it says it
 * is unused.
 */
public class UnusedLambdaParameterRule extends AbstractJavaRulechainRule {

    private static final Pattern SAYS_UNUSED = Pattern.compile("_|(ignored|unused).*", Pattern.CASE_INSENSITIVE);

    /** Visits each lambda parameter. */
    public UnusedLambdaParameterRule() {
        super(ASTLambdaParameter.class);
    }

    @Override
    public Object visit(final ASTLambdaParameter parameter, final Object data) {
        final ASTVariableId id = parameter.getVarId();
        if (!SAYS_UNUSED.matcher(id.getName()).matches() && id.getLocalUsages().isEmpty()) {
            asCtx(data).addViolation(parameter, id.getName());
        }
        return data;
    }
}
