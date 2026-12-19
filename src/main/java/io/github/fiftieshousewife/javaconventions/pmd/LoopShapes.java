package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.sourceforge.pmd.lang.java.ast.ASTAssignableExpr.ASTNamedReferenceExpr;
import net.sourceforge.pmd.lang.java.ast.ASTBlock;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTExpressionStatement;
import net.sourceforge.pmd.lang.java.ast.ASTLoopStatement;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.JavaNode;

// The shapes of a for-each loop's body that read no more plainly as a stream: building one string, filling several
// collections, holding another loop, or doing more than two things.
final class LoopShapes {

    private static final Set<String> ADDING = Set.of("add", "addAll", "put", "putAll", "offer", "push");
    private static final int MOST_STATEMENTS = 2;

    private LoopShapes() {}

    // A loop that builds one string, fills several collections, holds another loop or does more than two things
    // reads no more plainly as a stream.
    static boolean readsBetterAsALoop(final ASTStatement statement, final List<JavaNode> body) {
        return buildsOneString(statement) || addsToSeveral(body) || nestsALoop(body) || isLong(statement);
    }

    private static boolean nestsALoop(final List<JavaNode> body) {
        return body.stream().skip(1).anyMatch(ASTLoopStatement.class::isInstance);
    }

    private static boolean isLong(final ASTStatement statement) {
        return statement instanceof final ASTBlock block
                && block.children(ASTStatement.class).count() > MOST_STATEMENTS;
    }

    private static boolean buildsOneString(final ASTStatement statement) {
        final List<ASTStatement> statements = statement instanceof final ASTBlock block
                ? block.children(ASTStatement.class).toList()
                : List.of(statement);
        final Set<String> builders =
                statements.stream().map(LoopShapes::appendedTo).collect(Collectors.toSet());
        return !statements.isEmpty() && builders.size() == 1 && !builders.contains("");
    }

    // The variable an `x.append(...)` statement, or a chain of them, appends to; "" for any other statement.
    private static String appendedTo(final ASTStatement statement) {
        return statement instanceof final ASTExpressionStatement expression
                        && expression.getExpr() instanceof final ASTMethodCall call
                ? appendedTo(call)
                : "";
    }

    private static String appendedTo(final ASTMethodCall last) {
        ASTExpression receiver = last;
        while (receiver instanceof final ASTMethodCall call && "append".equals(call.getMethodName())) {
            receiver = call.getQualifier();
        }
        return receiver != last && receiver instanceof final ASTNamedReferenceExpr reference ? reference.getName() : "";
    }

    private static boolean addsToSeveral(final List<JavaNode> body) {
        return body.stream()
                        .filter(ASTMethodCall.class::isInstance)
                        .map(ASTMethodCall.class::cast)
                        .filter(call -> ADDING.contains(call.getMethodName()))
                        .map(ASTMethodCall::getQualifier)
                        .filter(Objects::nonNull)
                        .map(receiver -> receiver.getText().toString())
                        .distinct()
                        .count()
                > 1;
    }
}
