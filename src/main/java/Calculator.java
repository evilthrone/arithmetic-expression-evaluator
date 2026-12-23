import java.util.ArrayDeque;
import java.util.Deque;

public class Calculator {
    public static int evaluate(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Expression is empty");
        }
        Deque<Integer> numbers = new ArrayDeque<>();
        Deque<String> operators = new ArrayDeque<>();
        boolean expectOperand = true;

        for (int i = 0; i < expression.length();) {
            char current = expression.charAt(i);
            if (Character.isWhitespace(current)) {
                i++;
                continue;
            }
            if (expectOperand) {
                boolean negative = current == '-';
                if (negative || current == '+') {
                    i++;
                    while (i < expression.length() && Character.isWhitespace(expression.charAt(i))) {
                        i++;
                    }
                    if (i == expression.length()) {
                        throw new IllegalArgumentException("Missing operand after sign");
                    }
                    current = expression.charAt(i);
                }
                if (current == '(') {
                    operators.push(negative ? "-(" : "(");
                    i++;
                    continue;
                }
                if (!Character.isDigit(current)) {
                    throw new IllegalArgumentException("Expected a number or '(' at position " + (i + 1));
                }
                int start = i;
                while (i < expression.length() && Character.isDigit(expression.charAt(i))) {
                    i++;
                }
                numbers.push(parseNumber(expression, start, i, negative));
                expectOperand = false;
            } else if (current == ')') {
                while (!operators.isEmpty() && !operators.peek().endsWith("(")) {
                    applyOperation(numbers, operators.pop());
                }
                if (operators.isEmpty()) {
                    throw new IllegalArgumentException("Unmatched ')' at position " + (i + 1));
                }
                String opening = operators.pop();
                if (opening.equals("-(")) {
                    numbers.push(checkedInt(-(long) numbers.pop()));
                }
                i++;
            } else {
                String operator = String.valueOf(current);
                if (priority(operator) == 0) {
                    throw new IllegalArgumentException("Expected an operator or ')' at position " + (i + 1));
                }
                // Благодаря этой проверке операторы с более высоким приоритетом оказываются выше в стеке
                // При равном приоритете выполняем операции слева направо (именно >=, потому что при > и входе 10 - 3 - 2 к примеру, будет выполняться так 3 - 2 = 1, а потом уже 10 - 1 = 9, что неверно)
                while (!operators.isEmpty() && priority(operators.peek()) >= priority(operator)) {
                    applyOperation(numbers, operators.pop());
                }
                operators.push(operator);
                expectOperand = true;
                i++;
            }
        }

        if (expectOperand) {
            throw new IllegalArgumentException("Missing operand at end of expression");
        }
        // Выполняем оставшиеся операции
        while (!operators.isEmpty()) {
            String operator = operators.pop();
            if (operator.endsWith("(")) {
                throw new IllegalArgumentException("Missing closing parenthesis");
            }
            applyOperation(numbers, operator);
        }
        return numbers.pop();
    }

    private static int parseNumber(String expression, int start, int end, boolean negative) {
        String digits = expression.substring(start, end);
        try {
            return Integer.parseInt(negative ? "-" + digits : digits);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Number out of int range: " + digits, e);
        }
    }

    private static int priority(String operator) {
        return switch (operator) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            default -> 0;
        };
    }

    private static void applyOperation(Deque<Integer> numbers, String operator) {
        long right = numbers.pop();
        long left = numbers.pop();
        if (operator.equals("/") && right == 0) {
            throw new IllegalArgumentException("Division by zero");
        }
        long result = switch (operator) {
            case "+" -> left + right;
            case "-" -> left - right;
            case "*" -> left * right;
            case "/" -> left / right;
            default -> throw new IllegalStateException("Unknown operator: " + operator);
        };
        numbers.push(checkedInt(result));
    }

    private static int checkedInt(long value) {
        if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Integer overflow");
        }
        return (int) value;
    }

    public static void main(String[] args) {
        System.out.println(evaluate("(2+4 )*5"));
        System.out.println(evaluate("2+4+3"));
    }
}
