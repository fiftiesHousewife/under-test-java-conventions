package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import net.sourceforge.pmd.lang.java.ast.ASTAssignableExpr.ASTNamedReferenceExpr;
import net.sourceforge.pmd.lang.java.ast.ASTAssignmentExpression;
import net.sourceforge.pmd.lang.java.ast.ASTBlock;
import net.sourceforge.pmd.lang.java.ast.ASTBreakStatement;
import net.sourceforge.pmd.lang.java.ast.ASTContinueStatement;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTExpressionStatement;
import net.sourceforge.pmd.lang.java.ast.ASTForeachStatement;
import net.sourceforge.pmd.lang.java.ast.ASTLambdaExpression;
import net.sourceforge.pmd.lang.java.ast.ASTLoopStatement;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTReturnStatement;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTThrowStatement;
import net.sourceforge.pmd.lang.java.ast.ASTTypeBody;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTUnaryExpression;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.InvocationNode;
import net.sourceforge.pmd.lang.java.ast.JavaNode;
import net.sourceforge.pmd.lang.java.symbols.JVariableSymbol;
import net.sourceforge.pmd.lang.java.types.JTypeMirror;
import net.sourceforge.pmd.lang.java.types.TypeTestUtil;

// What a for-each loop's body does, read from the code in it, leaving out lambdas and classes declared in it: their
// returns, assignments and calls belong to them, not to the loop.
final class LoopBodies {

    private static final Set<String> ADDING = Set.of("add", "addAll", "put", "putAll", "offer", "push");
    private static final int MOST_STATEMENTS = 2;

    private LoopBodies() {
    }

    // Whether the loop is clearer as a loop than as a stream, for one of the reasons the advice leaves out. A loop with
    // no body yet, as while the code is being written, is left alone.
    static boolean staysALoop(final ASTForeachStatement loop) {
        final ASTStatement statement = loop.getBody();
        if (statement == null) {
            return true;
        }
        final List<JavaNode> body = nodesOf(statement);
        return exitsEarly(body) || keepsARunningValue(loop, body) || throwsChecked(body)
            || readsBetterAsALoop(statement, body);
    }

    // A loop that builds one string, fills several collections, holds another loop or does more than two things
    // reads no more plainly as a stream.
    private static boolean readsBetterAsALoop(final ASTStatement statement, final List<JavaNode> body) {
        return buildsOneString(statement) || addsToSeveral(body) || nestsALoop(body) || isLong(statement);
    }

    private static boolean nestsALoop(final List<JavaNode> body) {
        return body.stream().skip(1).anyMatch(ASTLoopStatement.class::isInstance);
    }

    private static boolean isLong(final ASTStatement statement) {
        return statement instanceof final ASTBlock block
            && block.children(ASTStatement.class).count() > MOST_STATEMENTS;
    }

    private static List<JavaNode> nodesOf(final JavaNode root) {
        final List<JavaNode> nodes = new ArrayList<>();
        nodes.add(root);
        collect(root, nodes);
        return nodes;
    }

    private static void collect(final JavaNode node, final List<JavaNode> nodes) {
        for (final JavaNode child : node.children()) {
            if (!(child instanceof ASTLambdaExpression || child instanceof ASTTypeBody
                || child instanceof ASTTypeDeclaration)) {
                nodes.add(child);
                collect(child, nodes);
            }
        }
    }

    private static boolean exitsEarly(final List<JavaNode> body) {
        return body.stream().anyMatch(node -> node instanceof ASTReturnStatement || node instanceof ASTBreakStatement
            || node instanceof ASTContinueStatement || node instanceof ASTThrowStatement);
    }

    private static boolean keepsARunningValue(final ASTForeachStatement loop, final List<JavaNode> body) {
        return body.stream().map(LoopBodies::assignedTo).anyMatch(target -> declaredOutside(loop, target));
    }

    private static JavaNode assignedTo(final JavaNode node) {
        if (node instanceof final ASTAssignmentExpression assignment) {
            return assignment.getLeftOperand();
        }
        if (node instanceof final ASTUnaryExpression unary && !unary.getOperator().isPure()) {
            return unary.getOperand();
        }
        return null;
    }

    private static boolean declaredOutside(final ASTForeachStatement loop, final JavaNode target) {
        if (!(target instanceof final ASTNamedReferenceExpr reference)) {
            return false;
        }
        final JVariableSymbol symbol = reference.getReferencedSym();
        if (symbol == null || symbol.isField()) {
            return false;
        }
        final ASTVariableId declaration = symbol.tryGetNode();
        return declaration != null && declaration.ancestors().none(ancestor -> ancestor == loop);
    }

    private static boolean throwsChecked(final List<JavaNode> body) {
        return body.stream().filter(InvocationNode.class::isInstance).map(InvocationNode.class::cast)
            .flatMap(call -> call.getMethodType().getThrownExceptions().stream())
            .anyMatch(LoopBodies::isChecked);
    }

    private static boolean isChecked(final JTypeMirror exception) {
        return TypeTestUtil.isA(Exception.class, exception) && !TypeTestUtil.isA(RuntimeException.class, exception);
    }

    private static boolean buildsOneString(final ASTStatement statement) {
        final List<ASTStatement> statements = statement instanceof final ASTBlock block
            ? block.children(ASTStatement.class).toList() : List.of(statement);
        final Set<String> builders = statements.stream().map(LoopBodies::appendedTo).collect(Collectors.toSet());
        return !statements.isEmpty() && builders.size() == 1 && !builders.contains("");
    }

    // The variable an `x.append(...)` statement, or a chain of them, appends to; "" for any other statement.
    private static String appendedTo(final ASTStatement statement) {
        return statement instanceof final ASTExpressionStatement expression
            && expression.getExpr() instanceof final ASTMethodCall call ? appendedTo(call) : "";
    }

    private static String appendedTo(final ASTMethodCall last) {
        ASTExpression receiver = last;
        while (receiver instanceof final ASTMethodCall call && "append".equals(call.getMethodName())) {
            receiver = call.getQualifier();
        }
        return receiver != last && receiver instanceof final ASTNamedReferenceExpr reference ? reference.getName() : "";
    }

    private static boolean addsToSeveral(final List<JavaNode> body) {
        return body.stream().filter(ASTMethodCall.class::isInstance).map(ASTMethodCall.class::cast)
            .filter(call -> ADDING.contains(call.getMethodName())).map(ASTMethodCall::getQualifier)
            .filter(Objects::nonNull).map(receiver -> receiver.getText().toString()).distinct().count() > 1;
    }
}
