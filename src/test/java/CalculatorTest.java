public class CalculatorTest {
    public static void main(String[] args) {
        // Basic arithmetic
        check("42", 42);
        check(" 2 + 2 ", 4);
        check("10/2-3", 2);

        // Operator precedence and left-to-right evaluation
        check("2+3*4", 14);
        check("20/5/2", 2);
        check("9-4-3", 2);

        // Parentheses
        check("(2+3)*4", 20);
        check("2*(3+4)-5", 9);
        check("2 * (10 - (3 + 2))", 10);
        check("10 - (2 + 3) * 2", 0);
        check("(((2)))", 2);

        // Unary minus
        check("-7/2", -3);
        check("-4 + 2", -2);
        check("2 * (-4)", -8);
        check("2 * ( -(3 + 4) )", -14);
        check("-(-(2 + 3))", 5);
        check("1 - (-2)", 3);
        check("2 * -4", -8);
        check("2 * - 4", -8);
        check("2 - -4", 6);
        check("2 + -4", -2);
        check("2/-4", 0);
        check("8/-4", -2);
        check("2 * -(3 + 4)", -14);

        // Unary plus
        check("+12", 12);
        check("2 + +4", 6);
        check("2 * +5", 10);
        check("2 * (+5)", 10);
        check("2 * +(3 + 4)", 14);
        check("8/+4", 2);
        check("2 - +4", -2);

        // Invalid expressions
        invalid(null);
        invalid("");
        invalid("   ");
        invalid("abc");
        invalid("2+a");
        invalid("2.5+3");
        invalid("1 2");
        invalid("2+");
        invalid("2 * +");
        invalid("2 * -");
        invalid("2 ** 3");
        invalid("2*/3");

        // Invalid parentheses and missing operators
        invalid("()");
        invalid("(2+3");
        invalid("2+3)");
        invalid(")2+3(");
        invalid("(1+)");
        invalid("2(3)");
        invalid("(2)3");

        // Division by zero
        invalid("10/0");
        invalid("5/(3-3)");

        // Integer limits and overflow
        check("-2147483648", Integer.MIN_VALUE);
        check("-(1073741824) * 2", Integer.MIN_VALUE);
        invalid("2147483648");
        invalid("2147483647+1");
        invalid("2147483647*2");
        invalid("-2147483648/-1");
        invalid("-(-2147483648) / 2");

        System.out.println("All checks passed");
    }

    private static void check(String expression, int expected) {
        int actual = Calculator.evaluate(expression);
        if (actual != expected) {
            throw new AssertionError(expression + " expected " + expected + ", got " + actual);
        }
    }

    private static void invalid(String expression) {
        try {
            Calculator.evaluate(expression);
        } catch (IllegalArgumentException e) {
            if (e.getMessage() == null || e.getMessage().isBlank()) {
                throw new AssertionError("Missing error message for " + expression);
            }
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException for " + expression);
    }
}
