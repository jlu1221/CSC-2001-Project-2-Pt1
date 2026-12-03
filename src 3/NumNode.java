public class NumNode implements AST {
    private double value;

    // Purpose: Create a node that stores a number
    // Input: A double value
    // Output: A new NumNode
    // Value: double, the number stored in this node
    // Example: new NumNode(3.0) stores 3.0

    public NumNode(double value) {
        this.value = value;
    }

    // Purpose: Evaluate this number node
    // Input: None
    // Output: The number stored in the node
    // Example: new NumNode(3).eval() -> 3.0

    @Override
    public double eval() {
        return value;
    }
}
