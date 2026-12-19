package io.github.fiftieshousewife.javaconventions.pmd;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRulechainRule;
import net.sourceforge.pmd.lang.java.types.TypeTestUtil;

/**
 * A regular expression that can be written more simply: an escape it doesn't need, such as {@code \]} outside a
 * class; a class of one member, such as {@code [\w]}; a non-capturing group that groups nothing, such as
 * {@code (?:x)}; a choice of single characters, such as {@code (a|b)}, which a class says more simply; and spaces in a
 * row, which a count says more plainly. Read where the expression is known as the code compiles: a string constant,
 * or constants joined, passed to {@code Pattern.compile} or {@code Pattern.matches}, or to String's {@code matches},
 * {@code split}, {@code replaceAll} or {@code replaceFirst}.
 */
public class RegularExpressionCanBeSimplerRule extends AbstractJavaRulechainRule {

    private static final Set<String> STRING_METHODS = Set.of("matches", "split", "replaceAll", "replaceFirst");
    private static final Set<String> PATTERN_METHODS = Set.of("compile", "matches");
    private static final Pattern COMMENTS_FLAG = Pattern.compile("\\(\\?[a-zA-Z-]*x");

    /** Visits each method call. */
    public RegularExpressionCanBeSimplerRule() {
        super(ASTMethodCall.class);
    }

    @Override
    public Object visit(final ASTMethodCall call, final Object data) {
        final List<ASTExpression> arguments = call.getArguments().toList();
        if (takesARegex(call) && !arguments.isEmpty() && arguments.getFirst().getConstValue() instanceof String regex) {
            RegexChecks.of(regex, mayIgnoreSpaces(call, regex))
                    .forEach(finding -> asCtx(data).addViolation(arguments.getFirst(), finding));
        }
        return data;
    }

    private static boolean takesARegex(final ASTMethodCall call) {
        final String name = call.getMethodName();
        final ASTExpression receiver = call.getQualifier();
        return STRING_METHODS.contains(name) && TypeTestUtil.isA(String.class, receiver)
                || PATTERN_METHODS.contains(name) && TypeTestUtil.isA(Pattern.class, receiver);
    }

    // Whether Pattern.COMMENTS may be set, in the expression or by flags not known to leave it out.
    private static boolean mayIgnoreSpaces(final ASTMethodCall call, final String regex) {
        return COMMENTS_FLAG.matcher(regex).find() || "compile".equals(call.getMethodName()) && mayBeComments(call);
    }

    private static boolean mayBeComments(final ASTMethodCall call) {
        final List<ASTExpression> arguments = call.getArguments().toList();
        return arguments.size() > 1
                && !(arguments.get(1).getConstValue() instanceof Integer flags && (flags & Pattern.COMMENTS) == 0);
    }
}
