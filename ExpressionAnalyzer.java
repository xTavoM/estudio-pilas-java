import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ExpressionAnalyzer {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
           System.out.println();
        System.out.println("===== MENU =====");
        System.out.println("1) Verificar balance de parentesis");
        System.out.println("2) Convertir infix a postfix (mostrar pasos)");
        System.out.println("3) Evaluar expresion");
        System.out.println("4) Demo ejemplo");
        System.out.println("5) Salir");
        System.out.print("Seleccione una opcion: ");

            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1":
                    ejecutarCheckBalance();
                    break;
                case "2":
                    ejecutarConvertWithSteps();
                    break;
                case "3":
                    ejecutarEvaluate();
                    break;
                case "4":
                    demo();
                    break;
                case "5":
                    running = false;
                    System.out.println("Saliendo.");
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    private static void ejecutarCheckBalance() {
        System.out.print("Ingrese la expresión: ");
        String expr = scanner.nextLine();
        System.out.println(isBalanced(expr) ? "Balanceado" : "No balanceado");
    }

    private static void ejecutarConvertWithSteps() {
        System.out.print("Ingrese la expresión infija: ");
        String expr = scanner.nextLine();
        String postfix = infixToPostfixWithSteps(expr);
        if (postfix == null) System.out.println("Expresión inválida.");
        else System.out.println("Postfix: " + postfix);
    }

    private static void ejecutarEvaluate() {
        System.out.print("Ingrese la expresión infija: ");
        String expr = scanner.nextLine();
        String postfix = infixToPostfixSilent(expr);
        if (postfix == null) {
            System.out.println("Expresión inválida (no se pudo convertir).");
            return;
        }
        try {
            long r = evaluatePostfix(postfix);
            System.out.println("Postfix: " + postfix);
            System.out.println("Resultado: " + r);
        } catch (ArithmeticException ae) {
            System.out.println("Error aritmético: " + ae.getMessage());
        } catch (Exception e) {
            System.out.println("Error al evaluar: " + e.getMessage());
        }
    }

    private static void demo() {
        String expr = "3 + 4 * (2 - 1) ^ 2 - 6 / 3";
        System.out.println("Expresión de demo: " + expr);
        System.out.println("Balance: " + (isBalanced(expr) ? "OK" : "NO"));
        System.out.println("\nConversión (pasos):\n");
        String postfix = infixToPostfixWithSteps(expr);
        if (postfix != null) {
            System.out.println("\nPostfix resultante: " + postfix);
            try {
                long r = evaluatePostfix(postfix);
                System.out.println("Resultado demo: " + r);
            } catch (Exception e) {
                System.out.println("Error en evaluación demo: " + e.getMessage());
            }
        } else {
            System.out.println("Demo: expresión inválida.");
        }
    }

    public static boolean isBalanced(String expr) {
        if (expr == null) return true;
        Stack s = new Stack();
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') s.push("(");
            else if (c == ')') {
                if (s.isEmpty()) return false;
                s.pop();
            }
        }
        return s.isEmpty();
    }

    public static String infixToPostfixWithSteps(String expr) {
        if (expr == null) return null;
        List<String> tokens = tokenize(expr);
        if (tokens.isEmpty()) return null;
        Stack opStack = new Stack();
        StringBuilder output = new StringBuilder();
        System.out.println("Tokens: " + tokens);
        for (String token : tokens) {
            if (isNumber(token)) {
                output.append(token).append(" ");
                System.out.println("Añadir número a salida: " + token);
            } else if (isOperator(token)) {
                System.out.println("Procesando operador: " + token);
                while (!opStack.isEmpty() && isOperator(opStack.peek()) &&
                        ((isLeftAssociative(token) && precedence(token) <= precedence(opStack.peek())) ||
                                (!isLeftAssociative(token) && precedence(token) < precedence(opStack.peek())))) {
                    String popped = opStack.pop();
                    output.append(popped).append(" ");
                    System.out.println(" Pop operador de pila: " + popped + " | Pila: " + opStack);
                }
                opStack.push(token);
                System.out.println(" Push operador: " + token + " | Pila: " + opStack);
            } else if ("(".equals(token)) {
                opStack.push(token);
                System.out.println(" Push '(': Pila: " + opStack);
            } else if (")".equals(token)) {
                System.out.println(" Procesando ')'");
                boolean found = false;
                while (!opStack.isEmpty()) {
                    String top = opStack.peek();
                    if ("(".equals(top)) {
                        opStack.pop();
                        found = true;
                        System.out.println(" Pop '(': Pila: " + opStack);
                        break;
                    } else {
                        output.append(opStack.pop()).append(" ");
                        System.out.println(" Pop operador hasta '(': Pila: " + opStack);
                    }
                }
                if (!found) {
                    System.out.println("Paréntesis desbalanceados.");
                    return null;
                }
            } else {
                System.out.println("Token desconocido: " + token);
                return null;
            }
        }

        while (!opStack.isEmpty()) {
            String t = opStack.pop();
            if ("(".equals(t) || ")".equals(t)) {
                System.out.println("Paréntesis sobrante.");
                return null;
            }
            output.append(t).append(" ");
            System.out.println(" Pop final: " + t + " | Pila: " + opStack);
        }

        return output.toString().trim();
    }

    public static String infixToPostfixSilent(String expr) {
        if (expr == null) return null;
        List<String> tokens = tokenize(expr);
        if (tokens.isEmpty()) return null;
        Stack opStack = new Stack();
        StringBuilder output = new StringBuilder();
        for (String token : tokens) {
            if (isNumber(token)) {
                output.append(token).append(" ");
            } else if (isOperator(token)) {
                while (!opStack.isEmpty() && isOperator(opStack.peek()) &&
                        ((isLeftAssociative(token) && precedence(token) <= precedence(opStack.peek())) ||
                                (!isLeftAssociative(token) && precedence(token) < precedence(opStack.peek())))) {
                    output.append(opStack.pop()).append(" ");
                }
                opStack.push(token);
            } else if ("(".equals(token)) {
                opStack.push(token);
            } else if (")".equals(token)) {
                boolean found = false;
                while (!opStack.isEmpty()) {
                    String top = opStack.peek();
                    if ("(".equals(top)) {
                        opStack.pop();
                        found = true;
                        break;
                    } else {
                        output.append(opStack.pop()).append(" ");
                    }
                }
                if (!found) return null;
            } else {
                return null;
            }
        }

        while (!opStack.isEmpty()) {
            String t = opStack.pop();
            if ("(".equals(t) || ")".equals(t)) return null;
            output.append(t).append(" ");
        }

        return output.toString().trim();
    }

    public static long evaluatePostfix(String postfix) throws Exception {
        if (postfix == null) throw new Exception("Postfix nulo");
        List<String> tokens = tokenize(postfix);
        Stack valueStack = new Stack();
        for (String token : tokens) {
            if (isNumber(token)) {
                valueStack.push(token);
            } else if (isOperator(token)) {
                String bStr = valueStack.pop();
                String aStr = valueStack.pop();
                if (aStr == null || bStr == null) throw new Exception("Operandos insuficientes");
                long a = parseLongSafe(aStr);
                long b = parseLongSafe(bStr);
                long res = applyOperator(a, b, token);
                valueStack.push(String.valueOf(res));
            } else {
                throw new Exception("Token inválido en postfix: " + token);
            }
        }
        String finalVal = valueStack.pop();
        if (finalVal == null) throw new Exception("No hay resultado");
        if (!valueStack.isEmpty()) throw new Exception("Valores sobrantes en la pila");
        return parseLongSafe(finalVal);
    }

    private static long parseLongSafe(String s) throws Exception {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new Exception("Número inválido: " + s);
        }
    }

    private static long applyOperator(long a, long b, String op) throws ArithmeticException {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("División por cero");
                return a / b;
            case "^":
                if (b < 0) throw new ArithmeticException("Exponente negativo no soportado");
                long res = 1;
                for (long i = 0; i < b; i++) res = res * a;
                return res;
            default:
                throw new ArithmeticException("Operador desconocido: " + op);
        }
    }

    private static boolean isNumber(String tok) {
        if (tok == null) return false;
        if (tok.length() == 0) return false;
        int start = (tok.charAt(0) == '-' && tok.length() > 1) ? 1 : 0;
        for (int i = start; i < tok.length(); i++) if (!Character.isDigit(tok.charAt(i))) return false;
        return true;
    }

    private static boolean isOperator(String tok) {
        return tok != null && (tok.equals("+") || tok.equals("-") || tok.equals("*") || tok.equals("/") || tok.equals("^"));
    }

    private static int precedence(String op) {
        if (op.equals("+") || op.equals("-")) return 1;
        if (op.equals("*") || op.equals("/")) return 2;
        if (op.equals("^")) return 3;
        return 0;
    }

    private static boolean isLeftAssociative(String op) {
        return !("^".equals(op));
    }

    private static List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        if (expr == null) return tokens;
        expr = expr.trim();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (c == '(' || c == ')' || c == '+' || c == '*' || c == '/' || c == '^') {
                tokens.add(String.valueOf(c));
                i++;
                continue;
            }
            if (c == '-') {
                boolean unary = false;
                if (tokens.isEmpty()) unary = true;
                else {
                    String prev = tokens.get(tokens.size() - 1);
                    if (prev.equals("(") || isOperator(prev)) unary = true;
                }
                if (unary) {
                    int j = i + 1;
                    while (j < expr.length() && Character.isWhitespace(expr.charAt(j))) j++;
                    StringBuilder num = new StringBuilder();
                    num.append('-');
                    boolean foundDigit = false;
                    while (j < expr.length() && Character.isDigit(expr.charAt(j))) {
                        num.append(expr.charAt(j));
                        j++;
                        foundDigit = true;
                    }
                    if (!foundDigit) {
                        tokens.add("-");
                        i++;
                    } else {
                        tokens.add(num.toString());
                        i = j;
                    }
                } else {
                    tokens.add("-");
                    i++;
                }
                continue;
            }
            if (Character.isDigit(c)) {
                int j = i;
                StringBuilder num = new StringBuilder();
                while (j < expr.length() && Character.isDigit(expr.charAt(j))) {
                    num.append(expr.charAt(j));
                    j++;
                }
                tokens.add(num.toString());
                i = j;
                continue;
            }
            return new ArrayList<>();
        }
        return tokens;
    }
}
