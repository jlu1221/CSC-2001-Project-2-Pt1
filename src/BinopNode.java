public class BinopNode implements AST {
    private String operator;
    private AST left;
    private AST right;

    // Purpose: Create a node representing a binary operation
    // Input: An operator and two AST children
    // Output: A new BinopNode
    // left: AST, right: AST
    // Example: a "+" node with children 2 and 3 represent 2 + 3
    public BinopNode(String operator, AST left, AST right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    // Purpose: Evaluate both children and apply this node's operator
    // Input: None
    // Output: double
    // Example: a "+" node with children 2 and 3 evaluates to 5

    @Override
    public double eval() {
        double leftValue = left.eval();
        double  rightValue = right.eval();

        switch (operator) {
            case "+":
                return leftValue + rightValue;
            case "-":
                return leftValue - rightValue;
            case "*":
                return leftValue * rightValue;
            case "/":
                return leftValue / rightValue;
            case "^":
                return Math.pow(leftValue, rightValue);
            case "%":
                return leftValue % rightValue;
            default:
                throw new IllegalArgumentException("invalid operator");
        }
    }
}
