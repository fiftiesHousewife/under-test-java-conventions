package io.github.fiftieshousewife.javaconventions.pmd;

import net.sourceforge.pmd.lang.java.ast.ASTForeachStatement;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;

/**
 * Advice: a for-each loop that would read better as a stream or a {@code forEach} call. A loop is left out when it
 * is clearer as it is: it returns, breaks, continues or throws; it assigns to a local declared before it (a running
 * value); its body calls something that throws a checked exception; it only appends to one builder; or it adds to
 * more than one collection.
 */
public class PreferStreamsToForEachLoopsRule extends AbstractJavaRulechainRule {

    /** Visits each for-each loop. */
    public PreferStreamsToForEachLoopsRule() {
        super(ASTForeachStatement.class);
    }

    @Override
    public Object visit(final ASTForeachStatement loop, final Object data) {
        if (!LoopBodies.staysALoop(loop)) {
            asCtx(data).addViolation(loop);
        }
        return data;
    }
}
