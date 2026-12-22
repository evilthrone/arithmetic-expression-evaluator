import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class Calculator {
    private static final Set<Character> OPERATORS = new HashSet<Character>(Set.of('+', '-', '*', '/'));

    public static int evaluate(String expression){
        String noSpaces = expression.replaceAll("\\s+", "");
        Deque<Integer> numbers = new ArrayDeque<>();
        Deque<Character> operators = new ArrayDeque<>();

        for (int i = 0; i < noSpaces.length();) {
            char current = noSpaces.charAt(i);

            if (Character.isDigit(current)) {
                int number = 0;

                while (i < noSpaces.length() && Character.isDigit(noSpaces.charAt(i))) {
                    number = number * 10 + (noSpaces.charAt(i) - '0');
                    i++;
                }
                numbers.push(number);
            } else if (OPERATORS.contains(current)) {
                while (!operators.isEmpty() && priority(operators.peek()) >= priority(current)) {
                    applyOperation(numbers, operators);
                }
                operators.push(current);
                i++;
            }
        }
        while (!operators.isEmpty()) {
            applyOperation(numbers, operators);
        }
        System.out.println(numbers);
        System.out.println(operators);

        return numbers.pop();
    }

    private static int priority(char operator) {
        return switch (operator) {
            case '+', '-' -> 1;
            case '*', '/' -> 2;
            default -> 0;
        };
    }

    private static void applyOperation(Deque<Integer> numbers, Deque<Character> operators) {
        char operator = operators.pop();
        int right = numbers.pop();
        int left = numbers.pop();

        switch (operator) {
            case '+' -> numbers.push(left + right);
            case '-' -> numbers.push(left - right);
            case '*' -> numbers.push(left * right);
            case '/' -> numbers.push(left / right);
            default -> throw new IllegalStateException("Unknown operator: " + operator);
        }
    }

    public static void main(String[] args) {
        evaluate("12+4*9");
    }
}
