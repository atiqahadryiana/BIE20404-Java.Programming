package lab3assigment;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculatorLogic {

    public String evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "";
        }

        double result = new ExpressionParser(expression).parse();
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new ArithmeticException("Invalid result");
        }

        return formatResult(result);
    }

    private String formatResult(double value) {
        BigDecimal decimal = BigDecimal.valueOf(value)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        return decimal.toPlainString();
    }

    private static class ExpressionParser {
        private final String expression;
        private int position;

        ExpressionParser(String expression) {
            this.expression = expression.replaceAll("\\s+", "");
        }

        double parse() {
            double value = parseExpression();
            if (position != expression.length()) {
                throw new IllegalArgumentException("Unexpected input");
            }
            return value;
        }

        private double parseExpression() {
            double value = parseTerm();

            while (position < expression.length()) {
                char operator = expression.charAt(position);
                if (operator != '+' && operator != '-') {
                    break;
                }

                position++;
                double next = parseTerm();
                if (operator == '+') {
                    value += next;
                } else {
                    value -= next;
                }
            }

            return value;
        }

        private double parseTerm() {
            double value = parseFactor();

            while (position < expression.length()) {
                char operator = expression.charAt(position);
                if (operator != '*' && operator != '/') {
                    break;
                }

                position++;
                double next = parseFactor();
                if (operator == '*') {
                    value *= next;
                } else {
                    if (next == 0) {
                        throw new ArithmeticException("Cannot divide by zero");
                    }
                    value /= next;
                }
            }

            return value;
        }

        private double parseFactor() {
            if (position >= expression.length()) {
                throw new IllegalArgumentException("Missing number");
            }

            char current = expression.charAt(position);
            if (current == '+') {
                position++;
                return parseFactor();
            }

            if (current == '-') {
                position++;
                return -parseFactor();
            }

            if (current == '(') {
                position++;
                double value = parseExpression();
                if (position >= expression.length() || expression.charAt(position) != ')') {
                    throw new IllegalArgumentException("Missing closing parenthesis");
                }
                position++;
                return value;
            }

            return parseNumber();
        }

        private double parseNumber() {
            int start = position;

            while (position < expression.length()) {
                char current = expression.charAt(position);
                if (!Character.isDigit(current) && current != '.') {
                    break;
                }
                position++;
            }

            if (start == position) {
                throw new IllegalArgumentException("Missing number");
            }

            return Double.parseDouble(expression.substring(start, position));
        }
    }
}
