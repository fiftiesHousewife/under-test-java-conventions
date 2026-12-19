package io.github.fiftieshousewife.javaconventions.pmd;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;
import net.sourceforge.pmd.lang.java.types.TypeTestUtil;

/**
 * A comparison whose answer is known before it runs, because what it compares is a call returning only values in a
 * known range: such as {@code value.signum() >= -1}, always true, or {@code text.indexOf(c) < -1}, always false. The
 * ranges known: {@code signum} of Integer, Long, BigDecimal and BigInteger, from -1 to 1; {@code indexOf} and
 * {@code lastIndexOf} of String, StringBuilder, StringBuffer and List, from -1; {@code size} of a Collection or Map,
 * and {@code length} of a CharSequence, from 0. SWAPPED gives each comparison with its sides swapped, and NEGATED the
 * comparison each other one negates.
 */
public class ComparisonAlwaysTheSameRule extends AbstractJavaRulechainRule {

    private static final List<Range> RANGES = List.of(
            new Range(
                    Set.of("signum"),
                    List.of(Integer.class, Long.class, BigDecimal.class, BigInteger.class),
                    new Values(-1, 1)),
            new Range(
                    Set.of("indexOf", "lastIndexOf"),
                    List.of(String.class, StringBuilder.class, StringBuffer.class, List.class),
                    new Values(-1, Long.MAX_VALUE)),
            new Range(Set.of("size"), List.of(Collection.class, Map.class), new Values(0, Long.MAX_VALUE)),
            new Range(Set.of("length"), List.of(CharSequence.class), new Values(0, Long.MAX_VALUE)));
    private static final Set<BinaryOp> COMPARISONS =
            Set.of(BinaryOp.LT, BinaryOp.LE, BinaryOp.GT, BinaryOp.GE, BinaryOp.EQ, BinaryOp.NE);
    private static final Map<BinaryOp, BinaryOp> SWAPPED = Map.of(
            BinaryOp.LT, BinaryOp.GT, BinaryOp.GT, BinaryOp.LT, BinaryOp.LE, BinaryOp.GE, BinaryOp.GE, BinaryOp.LE);
    private static final Map<BinaryOp, BinaryOp> NEGATED =
            Map.of(BinaryOp.NE, BinaryOp.EQ, BinaryOp.LT, BinaryOp.GE, BinaryOp.LE, BinaryOp.GT);

    /** Visits each infix expression; only comparisons are checked. */
    public ComparisonAlwaysTheSameRule() {
        super(ASTInfixExpression.class);
    }

    @Override
    public Object visit(final ASTInfixExpression comparison, final Object data) {
        final BinaryOp operator = comparison.getOperator();
        if (COMPARISONS.contains(operator)) {
            final ASTExpression left = comparison.getLeftOperand();
            final ASTExpression right = comparison.getRightOperand();
            answer(left, operator, right)
                    .or(() -> answer(right, SWAPPED.getOrDefault(operator, operator), left))
                    .ifPresent(always -> asCtx(data).addViolation(comparison, always));
        }
        return data;
    }

    // The answer of "call operator constant", and why, when the call's range decides it.
    private static Optional<String> answer(
            final ASTExpression side, final BinaryOp operator, final ASTExpression other) {
        final Object constant = other.getConstValue();
        if (!(side instanceof final ASTMethodCall call) || !isWhole(constant)) {
            return Optional.empty();
        }
        final long value = ((Number) constant).longValue();
        return RANGES.stream()
                .filter(range -> range.covers(call))
                .findFirst()
                .flatMap(range -> decided(range.values(), operator, value)
                        .map(always -> always + ": " + call.getMethodName() + " returns only "
                                + range.values().text()));
    }

    // "x >= v" holds for x from v; "x > v" from v + 1; "x == v" for v alone; the others are negations of those.
    private static Optional<Boolean> decided(final Values values, final BinaryOp operator, final long value) {
        final BinaryOp base = NEGATED.getOrDefault(operator, operator);
        final long from = base == BinaryOp.GT ? value + 1 : value;
        final long to = base == BinaryOp.EQ ? value : Long.MAX_VALUE;
        return values.within(new Values(from, to)).map(holds -> holds != NEGATED.containsKey(operator));
    }

    private static boolean isWhole(final Object constant) {
        return constant instanceof Integer
                || constant instanceof Long
                || constant instanceof Short
                || constant instanceof Byte;
    }

    private record Range(Set<String> methods, List<Class<?>> types, Values values) {

        boolean covers(final ASTMethodCall call) {
            return methods.contains(call.getMethodName())
                    && types.stream().anyMatch(type -> TypeTestUtil.isA(type, call.getQualifier()));
        }
    }

    private record Values(long lowest, long highest) {

        // Whether every value lies within those given (true), none does (false), or some do.
        Optional<Boolean> within(final Values given) {
            if (lowest >= given.lowest && highest <= given.highest) {
                return Optional.of(true);
            }
            return highest < given.lowest || lowest > given.highest ? Optional.of(false) : Optional.empty();
        }

        String text() {
            return highest == Long.MAX_VALUE ? lowest + " or more" : lowest + " to " + highest;
        }
    }
}
