import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ASTTest {

    @Test
    public void testNumNode() {
        AST number = new NumNode(5.5);

        assertEquals(5.5, number.eval(), 0.000001);
    }

    @Test
    public void testAddition() {
        AST expression = new BinopNode("+", new NumNode(2), new NumNode(3));

        assertEquals(5.0, expression.eval(), 0.000001);
    }

    @Test
    public void testSubtraction() {
        AST expression = new BinopNode("-", new NumNode(10), new NumNode(3));

        assertEquals(7.0, expression.eval(), 0.000001);
    }

    @Test
    public void testMultiplication() {
        AST expression = new BinopNode("*", new NumNode(4), new NumNode(3));

        assertEquals(12.0, expression.eval(), 0.000001);
    }

    @Test
    public void testDivision() {
        AST expression = new BinopNode("/", new NumNode(9), new NumNode(2));

        assertEquals(4.5, expression.eval(), 0.000001);
    }

    @Test
    public void testExponent() {
        AST expression = new BinopNode("^", new NumNode(2), new NumNode(3));

        assertEquals(8.0, expression.eval(), 0.000001);
    }

    @Test
    public void testRemainder() {
        AST expression = new BinopNode("%", new NumNode(10), new NumNode(3));

        assertEquals(1.0, expression.eval(), 0.000001);
    }

    @Test
    public void testNestedExpression() {
        AST expression = new BinopNode(
                "*",
                new NumNode(2),
                new BinopNode("+", new NumNode(3), new NumNode(4))
        );

        assertEquals(14.0, expression.eval(), 0.000001);
    }

    @Test
    public void testInvalidOperator() {
        AST expression = new BinopNode(
                "?",
                new NumNode(2),
                new NumNode(3)
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> expression.eval()
        );

        assertEquals("invalid operator", exception.getMessage());
    }
}