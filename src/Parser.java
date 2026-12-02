public class Parser {


    // Purpose: Convert a space-separated postfix expression into an AST.
    // Input: A postfix expression as a String
    // Output: The AST representing the expression
    // String, the postfix expression
    // Example: parsePostfix("2 3 +") creates a tree for 2 + 3.

    public static AST parsePostfix(String input) {
        String[] tokens = tokenize(input);
        ArrayStack<AST> expressions = new ArrayStack<>();

        for (String token : tokens) {
            if (isOperator(token)) {
                applyOperator(token, expressions);
            } else {
                expressions.push(parseNumber(token));
            }
        }

        return finishExpression(expressions);
    }

     // Purpose: Convert a space-separated infix expression into an AST.
     // Input: An infix expression as a String
     // Output: The AST representing the expression
     // input: String, the infix expression
     // Example: parseInfix("2 * ( 3 + 4 )") creates a tree that evaluates to 14.
    public static AST parseInfix(String input) {
        String[] tokens = tokenize(input);

        ArrayStack<AST> expressions = new ArrayStack<>();
        ArrayStack<String> operators = new ArrayStack<>();

        // Tracks whether the next valid item should be a number or "(".
        boolean expectingOperand = true;

        for (String token : tokens) {
            if (token.equals("(")) {
                if (!expectingOperand) {
                    throw new IllegalArgumentException("too many operands");
                }

                operators.push(token);

            } else if (token.equals(")")) {
                // Check for a matching opening parenthesis first.
                if (!hasOpenParen(operators)) {
                    throw new IllegalArgumentException("mismatched close paren");
                }

                if (expectingOperand) {
                    throw new IllegalArgumentException("insufficient operands");
                }

                while (!operators.peek().equals("(")) {
                    applyOperator(operators.pop(), expressions);
                }

                operators.pop();
                expectingOperand = false;

            } else if (isOperator(token)) {
                if (expectingOperand) {
                    throw new IllegalArgumentException("insufficient operands");
                }

                while (!operators.isEmpty()
                        && isOperator(operators.peek())
                        && shouldApply(operators.peek(), token)) {
                    applyOperator(operators.pop(), expressions);
                }

                operators.push(token);
                expectingOperand = true;

            } else {
                // Parse first so an unrecognized token is reported as invalid.
                AST number = parseNumber(token);

                if (!expectingOperand) {
                    throw new IllegalArgumentException("too many operands");
                }

                expressions.push(number);
                expectingOperand = false;
            }
        }

        // Check for unmatched opening parentheses before applying operators.
        if (hasOpenParen(operators)) {
            throw new IllegalArgumentException("mismatched open paren");
        }

        if (expectingOperand) {
            throw new IllegalArgumentException("insufficient operands");
        }

        while (!operators.isEmpty()) {
            applyOperator(operators.pop(), expressions);
        }

        return finishExpression(expressions);
    }


     // Purpose: Split an expression into tokens separated by whitespace.
     // Input: An expression as a String
     // Output: An array of tokens
     // input: String, the expression to split
     // Example: "2 3 +" becomes ["2", "3", "+"].

    private static String[] tokenize(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("empty input");
        }

        return input.trim().split("\\s+");
    }

     // Purpose: Turn a numeric token into a number node.
     // Input: A token as a String
     // Output: A NumNode containing the parsed double
     // token: String, the number to parse
     // Example: "2.5" becomes a NumNode containing 2.5.

    private static AST parseNumber(String token) {
        try {
            return new NumNode(Double.parseDouble(token));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("invalid token");
        }
    }

     // Purpose: Determine whether a token is a supported operator.
     // Input: A token as a String
     // Output: true if the token is an operator; otherwise, false
     // token: String, the token to check
     // Example: isOperator("+") returns true.

    private static boolean isOperator(String token) {
        return token.equals("+")
                || token.equals("-")
                || token.equals("*")
                || token.equals("/")
                || token.equals("^")
                || token.equals("%");
    }

     // Purpose: Return an operator's precedence level.
     // Input: A supported operator as a String
     // Output: An integer representing precedence
     // operator: String, the operator to check
     // Example: precedence("^") returns 3.

    private static int precedence(String operator) {
        if (operator.equals("^")) {
            return 3;
        }

        if (operator.equals("*")
                || operator.equals("/")
                || operator.equals("%")) {
            return 2;
        }

        return 1;
    }

     // Purpose: Decide whether the stacked operator should be applied before the incoming operator.
     // Input: Two supported operators
     // Output: true if the stacked operator should be applied first
     // stacked: String, the operator on top of the stack
     // incoming: String, the operator currently being processed
     // Example: shouldApply("*", "+") returns true.
 
    private static boolean shouldApply(String stacked, String incoming) {
        int stackedPrecedence = precedence(stacked);
        int incomingPrecedence = precedence(incoming);

        return stackedPrecedence > incomingPrecedence
                || (stackedPrecedence == incomingPrecedence
                && !incoming.equals("^"));
    }

    /*
     * Purpose: Build an operator node from the top two expressions.
     * Input: An operator and a stack of AST expressions
     * Output: None; pushes the new node onto the expression stack
     * @param operator: String, the operator to apply
     * @param expressions: ArrayStack<AST>, the stack of expressions
     * Example: applying "-" to a stack containing 10 and 3 creates 10 - 3.
     * Throws: IllegalArgumentException if fewer than two operands are present.
     */
    private static void applyOperator(
            String operator, ArrayStack<AST> expressions) {

        if (expressions.size() < 2) {
            throw new IllegalArgumentException("insufficient operands");
        }

        AST right = expressions.pop();
        AST left = expressions.pop();

        expressions.push(new BinopNode(operator, left, right));
    }

    /*
     * Purpose: Check whether an operator stack contains an opening parenthesis.
     * Input: A stack of operators
     * Output: true if an opening parenthesis exists; otherwise, false
     * @param operators: ArrayStack<String>, the operator stack
     * Example: a stack containing "(" returns true.
     */
    private static boolean hasOpenParen(ArrayStack<String> operators) {
        ArrayStack<String> temporary = new ArrayStack<>();
        boolean found = false;

        while (!operators.isEmpty()) {
            String token = operators.pop();
            temporary.push(token);

            if (token.equals("(")) {
                found = true;
            }
        }

        // Restore the original stack order.
        while (!temporary.isEmpty()) {
            operators.push(temporary.pop());
        }

        return found;
    }

    /*
     * Purpose: Return the final AST when exactly one expression remains.
     * Input: A stack of AST expressions
     * Output: The single remaining AST
     * @param expressions: ArrayStack<AST>, the expression stack
     * Example: a stack containing one NumNode returns that node.
     * Throws: IllegalArgumentException if the stack has too many or too few items.
     */
    private static AST finishExpression(ArrayStack<AST> expressions) {
        if (expressions.isEmpty()) {
            throw new IllegalArgumentException("insufficient operands");
        }

        if (expressions.size() > 1) {
            throw new IllegalArgumentException("too many operands");
        }

        return expressions.pop();
    }
}