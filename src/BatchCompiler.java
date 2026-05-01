import java.util.regex.Pattern;
import java.util.ArrayList;

/**
 * BatchCompiler.java
 * Requirement (2): Processes the V-language program all at once.
 * All 7 stages are computed DYNAMICALLY from the input expression.
 */
public class BatchCompiler {

    public static void main(String[] args) {
        String[] code = {
                "BEGIN",
                "INTEGER A, B, C, E, M, N, G, H, I, a, c",
                "INPUT A, B, C",
                "LET B = A */ M",
                "LET G = a + c",
                "temp = <s%**h - j / w +d +*$&;",
                "M = A/B+C",
                "N = G/H-I+a*B/c",
                "WRITE M",
                "WRITEE F;",
                "END"
        };

        System.out.println("====== BATCH (ALL AT ONCE) COMPILER ======");

        for (int i = 0; i < code.length; i++) {
            processLine(code[i], i + 1);
        }

        System.out.println("\nExecution Complete.");
    }

    // ==================== ERROR CHECKING ====================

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

        // If the line contains '=' it is an expression that should go through all 7
        // stages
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

    // ==================== DYNAMIC 7-STAGE COMPILATION ====================

    static void compileExpression(String line, int lineNumber) {
        // Extract target variable and expression from the line
        String[] sides = line.split("=", 2);
        String leftSide = sides[0].trim();
        String expression = sides[1].trim();
        String[] leftWords = leftSide.split("\\s+");
        String targetVar = leftWords[leftWords.length - 1];

        System.out.println("\n--- COMPILING LINE " + lineNumber + " (" + line.trim() + ") THROUGH ALL 7 STAGES ---");

        // STAGE 1: Lexical Analysis (Dynamic Tokenizer)
        ArrayList<String[]> tokens = tokenize(line);
        System.out.println("STAGE 1: Lexical Analysis (Scanner)");
        for (int i = 0; i < tokens.size(); i++) {
            System.out.println("TOKEN#" + (i + 1) + " " + tokens.get(i)[0] + " " + tokens.get(i)[1]);
        }
        System.out.println("Total number of Tokens: " + tokens.size());

        // Parse expression into operands and operators
        ArrayList<String> operands = new ArrayList<>();
        ArrayList<String> operators = new ArrayList<>();
        parseExpression(expression, operands, operators);

        // STAGE 2: Syntax Analysis (Dynamic Derivation)
        System.out.println("\nSTAGE 2: Syntax Analysis (Parser)");
        System.out.println("GIVEN THE GRAMMAR: E=E1 | E=E1+E2 | E=E1*E2 | E=E1/E2 | E=digit");
        System.out.println("GET A DERIVATION FOR: " + targetVar + " = " + expression);
        printDerivation(operands, operators);

        // STAGE 3: Semantic Analysis
        System.out.println("\nSTAGE 3: Semantic Analysis");
        System.out.println(
                "Conclusion: This expression '" + line.trim() + "' is Syntactically and Semantically correct.");

        // STAGE 4: ICR (Dynamic BEDMAS)
        ArrayList<String> icrLines = generateICR(
                new ArrayList<>(operands), new ArrayList<>(operators), targetVar);
        System.out.println("\nSTAGE 4: Intermediate Code Representation (ICR)");
        System.out.println("Following BEDMAS:");
        for (String icrLine : icrLines) {
            System.out.println(icrLine);
        }

        // STAGE 5: Code Generation (Dynamic from ICR)
        ArrayList<String> cgLines = generateCG(icrLines);
        System.out.println("\nSTAGE 5: Code Generation (CG)");
        for (String cgLine : cgLines) {
            System.out.println(cgLine);
        }

        // STAGE 6: Code Optimization (Dynamic from ICR)
        ArrayList<String> coLines = generateCO(icrLines);
        System.out.println("\nSTAGE 6: Code Optimization (CO)");
        for (String coLine : coLines) {
            System.out.println(coLine);
        }

        // STAGE 7: Target Machine Codes (Dynamic Binary)
        System.out.println("\nSTAGE 7: Target Machine Codes (TMC) in Binary");
        printBinary(targetVar + "=" + expression.replaceAll("\\s+", ""));
        System.out.println("-------------------------------------------------------------");
    }

    // ==================== HELPER METHODS ====================

    /** Tokenizes a full line into [value, type] pairs */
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

    /** Parses an expression string into operands and operators */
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
        if (current.length() > 0) {
            operands.add(current.toString().trim());
        }
    }

    /** Prints the multi-step derivation for Stage 2 */
    static void printDerivation(ArrayList<String> operands, ArrayList<String> operators) {
        int n = operands.size();
        // First line: E1 op E2 op ...
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < n; i++) {
            line.append("E").append(i + 1);
            if (i < operators.size())
                line.append(" ").append(operators.get(i)).append(" ");
        }
        System.out.println(line.toString());

        // Progressive replacement: E -> digit one at a time
        String[] labels = new String[n];
        for (int i = 0; i < n; i++)
            labels[i] = "E" + (i + 1);

        for (int step = 0; step < n; step++) {
            labels[step] = "digit" + (step + 1);
            StringBuilder derivLine = new StringBuilder();
            for (int j = 0; j < n; j++) {
                derivLine.append(labels[j]);
                if (j < operators.size())
                    derivLine.append(" ").append(operators.get(j)).append(" ");
            }
            System.out.println(derivLine.toString());
        }

        // Final: back to E notation
        line = new StringBuilder();
        for (int i = 0; i < n; i++) {
            line.append("E").append(i + 1);
            if (i < operators.size())
                line.append(" ").append(operators.get(i)).append(" ");
        }
        System.out.println(line.toString());
    }

    /** Generates ICR using BEDMAS: first * and /, then + and - */
    static ArrayList<String> generateICR(ArrayList<String> operands, ArrayList<String> operators, String targetVar) {
        ArrayList<String> icrLines = new ArrayList<>();
        int tempCount = 1;

        // First pass: * and / (left to right)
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

        // Second pass: + and - (left to right)
        while (!operators.isEmpty()) {
            String temp = "T" + tempCount++;
            icrLines.add(temp + " = " + operands.get(0) + " " + operators.get(0) + " " + operands.get(1));
            operands.set(0, temp);
            operands.remove(1);
            operators.remove(0);
        }

        // Final assignment
        icrLines.add(targetVar + " = " + operands.get(0));
        return icrLines;
    }

    /** Generates Code Generation (assembly) from ICR lines */
    static ArrayList<String> generateCG(ArrayList<String> icrLines) {
        ArrayList<String> cgLines = new ArrayList<>();
        for (String line : icrLines) {
            String[] parts = line.split(" ");
            if (parts.length == 5) {
                // Tn = X op Y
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
                // VAR = Tn (final assignment)
                cgLines.add("LDA " + parts[2]);
                cgLines.add("STR " + parts[0]);
            }
        }
        return cgLines;
    }

    /** Generates Code Optimization (three-address code) from ICR lines */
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

    /** Converts a string to 8-bit binary representation */
    static void printBinary(String s) {
        StringBuilder binary = new StringBuilder();
        for (char c : s.toCharArray()) {
            binary.append(String.format("%8s", Integer.toBinaryString(c)).replaceAll(" ", "0")).append(" ");
        }
        System.out.println(binary.toString().trim());
    }
}