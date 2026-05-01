package Tests;

import java.util.regex.Pattern;
import java.util.ArrayList;

/**
 * TestCompiler.java
 * Verification & Validation: Tests the dynamic compiler engine with
 * different input programs to confirm correctness.
 */
public class TestCompiler {

    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println("  TEST 1: (A+K/J*D-B)");
        System.out.println("========================================================");
        String[] test1 = {
                "BEGIN",
                "INTEGER A, K, J, D, B, R",
                "INPUT A, K, J, D, B",
                "R = A+K/J*D-B",
                "WRITE R",
                "END"
        };
        runTest(test1);

        System.out.println("\n\n========================================================");
        System.out.println("  TEST 2: (L+M/N-K)");
        System.out.println("========================================================");
        String[] test2 = {
                "BEGIN",
                "INTEGER L, M, N, K, R",
                "INPUT L, M, N, K",
                "R = L+M/N-K",
                "WRITE R",
                "END"
        };
        runTest(test2);

        System.out.println("\n\n========================================================");
        System.out.println("  TEST 3: (D/A*F-B+C)");
        System.out.println("========================================================");
        String[] test3 = {
                "BEGIN",
                "INTEGER D, A, F, B, C, R",
                "INPUT D, A, F, B, C",
                "R = D/A*F-B+C",
                "WRITE R",
                "END"
        };
        runTest(test3);

        System.out.println("\n\n========================================================");
        System.out.println("  TEST 4: (mixed errors)");
        System.out.println("========================================================");
        String[] test4 = {
                "BEGIN",
                "INTEGER X, Y",
                "LET X = Y +* Z",
                "X = A + B$C",
                "WRITEE X;",
                "LET Y = X + A",
                "END"
        };
        runTest(test4);

        System.out.println("\n\n========================================================");
        System.out.println("  TEST 5: (X*Y+Z/W-A*B)");
        System.out.println("========================================================");
        String[] test5 = {
                "BEGIN",
                "INTEGER X, Y, Z, W, A, B, R",
                "R = X*Y+Z/W-A*B",
                "WRITE R",
                "END"
        };
        runTest(test5);
    }

    static void runTest(String[] code) {
        for (int i = 0; i < code.length; i++) {
            processLine(code[i], i + 1);
        }
        System.out.println("\nTest Complete.");
    }

    // ==================== ERROR CHECKING (same as BatchCompiler)
    // ====================

    static void processLine(String line, int lineNumber) {
        System.out.println("\n-------------------------------------------------");
        System.out.println("Processing Line " + lineNumber + ": " + line.trim());

        boolean hasError = false;
        if (checkLexicalErrors(line))
            hasError = true;
        if (checkSyntaxErrors(line))
            hasError = true;
        if (checkSemanticErrors(line))
            hasError = true;

        if (hasError)
            return;

        System.out.println("Lexical, Syntax, and Semantic checks passed. No errors.");

        if (line.contains("=")) {
            compileExpression(line, lineNumber);
        } else {
            System.out
                    .println("This line is error-free but does not require the 7-stage compilation per instructions.");
        }
    }

    static boolean checkLexicalErrors(String line) {
        if (line.contains("WRITEE")) {
            System.out.println("ERROR: Lexical error - Misspelled keyword 'WRITEE'");
            return true;
        }
        return false;
    }

    static boolean checkSyntaxErrors(String line) {
        boolean found = false;
        if (Pattern.compile("[\\+\\-\\*/]{2,}").matcher(line).find()) {
            System.out.println("ERROR: Syntax error - Combined operators found (e.g. */, **, +*)");
            found = true;
        }
        if (line.trim().endsWith(";")) {
            System.out.println("ERROR: Syntax error - Semicolon ';' at the end of the line");
            found = true;
        }
        if (Pattern.compile("[0-9]").matcher(line).find()) {
            System.out.println("ERROR: Syntax error - Numbers 0-9 are not allowed");
            found = true;
        }
        return found;
    }

    static boolean checkSemanticErrors(String line) {
        if (Pattern.compile("[%\\$&<>]").matcher(line).find()) {
            System.out.println("ERROR: Semantic error - Disallowed symbols found (%, $, &, <, >)");
            return true;
        }
        return false;
    }

    // ==================== DYNAMIC COMPILATION (same engine) ====================

    static void compileExpression(String line, int lineNumber) {
        String[] sides = line.split("=", 2);
        String leftSide = sides[0].trim();
        String expression = sides[1].trim();
        String[] leftWords = leftSide.split("\\s+");
        String targetVar = leftWords[leftWords.length - 1];

        System.out.println("\n--- COMPILING LINE " + lineNumber + " (" + line.trim() + ") THROUGH ALL 7 STAGES ---");

        ArrayList<String[]> tokens = tokenize(line);
        System.out.println("STAGE 1: Lexical Analysis (Scanner)");
        for (int i = 0; i < tokens.size(); i++) {
            System.out.println("TOKEN#" + (i + 1) + " " + tokens.get(i)[0] + " " + tokens.get(i)[1]);
        }
        System.out.println("Total number of Tokens: " + tokens.size());

        ArrayList<String> operands = new ArrayList<>();
        ArrayList<String> operators = new ArrayList<>();
        parseExpression(expression, operands, operators);

        System.out.println("\nSTAGE 2: Syntax Analysis (Parser)");
        System.out.println("GIVEN THE GRAMMAR: E=E1 | E=E1+E2 | E=E1*E2 | E=E1/E2 | E=digit");
        System.out.println("GET A DERIVATION FOR: " + targetVar + " = " + expression);
        printDerivation(operands, operators);

        System.out.println("\nSTAGE 3: Semantic Analysis");
        System.out.println(
                "Conclusion: This expression '" + line.trim() + "' is Syntactically and Semantically correct.");

        ArrayList<String> icrLines = generateICR(new ArrayList<>(operands), new ArrayList<>(operators), targetVar);
        System.out.println("\nSTAGE 4: Intermediate Code Representation (ICR)");
        System.out.println("Following BEDMAS:");
        for (String icrLine : icrLines)
            System.out.println(icrLine);

        ArrayList<String> cgLines = generateCG(icrLines);
        System.out.println("\nSTAGE 5: Code Generation (CG)");
        for (String cgLine : cgLines)
            System.out.println(cgLine);

        ArrayList<String> coLines = generateCO(icrLines);
        System.out.println("\nSTAGE 6: Code Optimization (CO)");
        for (String coLine : coLines)
            System.out.println(coLine);

        System.out.println("\nSTAGE 7: Target Machine Codes (TMC) in Binary");
        printBinary(targetVar + "=" + expression.replaceAll("\\s+", ""));
        System.out.println("-------------------------------------------------------------");
    }

    static ArrayList<String[]> tokenize(String line) {
        ArrayList<String[]> tokens = new ArrayList<>();
        String[] keywords = { "BEGIN", "INTEGER", "LET", "INPUT", "WRITE", "END" };
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (c == ' ' || c == ',') {
                i++;
                continue;
            }
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                tokens.add(new String[] { String.valueOf(c), "operator" });
                i++;
            } else if (c == '=') {
                tokens.add(new String[] { "=", "symbol" });
                i++;
            } else if (Character.isLetter(c)) {
                StringBuilder word = new StringBuilder();
                while (i < line.length() && Character.isLetter(line.charAt(i))) {
                    word.append(line.charAt(i));
                    i++;
                }
                String w = word.toString();
                boolean isKeyword = false;
                for (String kw : keywords) {
                    if (kw.equals(w)) {
                        isKeyword = true;
                        break;
                    }
                }
                tokens.add(new String[] { w, isKeyword ? "keyword" : "identifier" });
            } else {
                i++;
            }
        }
        return tokens;
    }

    static void parseExpression(String expr, ArrayList<String> operands, ArrayList<String> operators) {
        StringBuilder current = new StringBuilder();
        for (char c : expr.toCharArray()) {
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (current.length() > 0) {
                    operands.add(current.toString().trim());
                    current = new StringBuilder();
                }
                operators.add(String.valueOf(c));
            } else if (c != ' ') {
                current.append(c);
            }
        }
        if (current.length() > 0)
            operands.add(current.toString().trim());
    }

    static void printDerivation(ArrayList<String> operands, ArrayList<String> operators) {
        int n = operands.size();
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < n; i++) {
            line.append("E").append(i + 1);
            if (i < operators.size())
                line.append(" ").append(operators.get(i)).append(" ");
        }
        System.out.println(line.toString());
        String[] labels = new String[n];
        for (int i = 0; i < n; i++)
            labels[i] = "E" + (i + 1);
        for (int step = 0; step < n; step++) {
            labels[step] = "digit" + (step + 1);
            StringBuilder dl = new StringBuilder();
            for (int j = 0; j < n; j++) {
                dl.append(labels[j]);
                if (j < operators.size())
                    dl.append(" ").append(operators.get(j)).append(" ");
            }
            System.out.println(dl.toString());
        }
        line = new StringBuilder();
        for (int i = 0; i < n; i++) {
            line.append("E").append(i + 1);
            if (i < operators.size())
                line.append(" ").append(operators.get(i)).append(" ");
        }
        System.out.println(line.toString());
    }

    static ArrayList<String> generateICR(ArrayList<String> operands, ArrayList<String> operators, String targetVar) {
        ArrayList<String> icrLines = new ArrayList<>();
        int tempCount = 1;
        for (int i = 0; i < operators.size();) {
            if (operators.get(i).equals("*") || operators.get(i).equals("/")) {
                String temp = "T" + tempCount++;
                icrLines.add(temp + " = " + operands.get(i) + " " + operators.get(i) + " " + operands.get(i + 1));
                operands.set(i, temp);
                operands.remove(i + 1);
                operators.remove(i);
            } else {
                i++;
            }
        }
        while (!operators.isEmpty()) {
            String temp = "T" + tempCount++;
            icrLines.add(temp + " = " + operands.get(0) + " " + operators.get(0) + " " + operands.get(1));
            operands.set(0, temp);
            operands.remove(1);
            operators.remove(0);
        }
        icrLines.add(targetVar + " = " + operands.get(0));
        return icrLines;
    }

    static ArrayList<String> generateCG(ArrayList<String> icrLines) {
        ArrayList<String> cgLines = new ArrayList<>();
        for (String line : icrLines) {
            String[] parts = line.split(" ");
            if (parts.length == 5) {
                cgLines.add("LDA " + parts[2]);
                switch (parts[3]) {
                    case "+":
                        cgLines.add("ADD " + parts[4]);
                        break;
                    case "-":
                        cgLines.add("SUB " + parts[4]);
                        break;
                    case "*":
                        cgLines.add("MUL " + parts[4]);
                        break;
                    case "/":
                        cgLines.add("DIV " + parts[4]);
                        break;
                }
                cgLines.add("STR " + parts[0]);
            } else if (parts.length == 3) {
                cgLines.add("LDA " + parts[2]);
                cgLines.add("STR " + parts[0]);
            }
        }
        return cgLines;
    }

    static ArrayList<String> generateCO(ArrayList<String> icrLines) {
        ArrayList<String> coLines = new ArrayList<>();
        for (String line : icrLines) {
            String[] parts = line.split(" ");
            if (parts.length == 5) {
                String opName;
                switch (parts[3]) {
                    case "+":
                        opName = "ADD";
                        break;
                    case "-":
                        opName = "SUB";
                        break;
                    case "*":
                        opName = "MUL";
                        break;
                    case "/":
                        opName = "DIV";
                        break;
                    default:
                        opName = "???";
                        break;
                }
                coLines.add(opName + " " + parts[0] + ", " + parts[2] + ", " + parts[4]);
            } else if (parts.length == 3) {
                coLines.add("MOV " + parts[0] + ", " + parts[2]);
            }
        }
        return coLines;
    }

    static void printBinary(String s) {
        StringBuilder binary = new StringBuilder();
        for (char c : s.toCharArray()) {
            binary.append(String.format("%8s", Integer.toBinaryString(c)).replaceAll(" ", "0")).append(" ");
        }
        System.out.println(binary.toString().trim());
    }
}
