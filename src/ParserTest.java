import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    // POSTFIX TESTS

    @Test
    public void testPostfixSingleNumber() {
        assertEquals(4.5, Parser.parsePostfix("4.5").eval(), 0.000001);
    }

    @Test
    public void testPostfixAddition() {
        assertEquals(5.0, Parser.parsePostfix("2 3 +").eval(), 0.000001);
    }

    @Test
    public void testPostfixNestedExpression() {
        assertEquals(14.0, Parser.parsePostfix("2 3 4 + *").eval(), 0.000001);
    }

    @Test
    public void testPostfixOperandOrder() {
        assertEquals(7.0, Parser.parsePostfix("10 3 -").eval(), 0.000001);
        assertEquals(4.0, Parser.parsePostfix("12 3 /").eval(), 0.000001);
    }

    @Test
    public void testPostfixEmptyInput() {
        assertPostfixError("", "empty input");
        assertPostfixError("   ", "empty input");
        assertPostfixError(null, "empty input");
    }

    @Test
    public void testPostfixInvalidToken() {
        assertPostfixError("2 a +", "invalid token");
    }

    @Test
    public void testPostfixInsufficientOperands() {
        assertPostfixError("2 +", "insufficient operands");
        assertPostfixError("+", "insufficient operands");
    }

    @Test
    public void testPostfixTooManyOperands() {
        assertPostfixError("2 3 4 +", "too many operands");
    }

    // INFIX TESTS

    @Test
    public void testInfixSingleNumber() {
        assertEquals(-3.5, Parser.parseInfix("-3.5").eval(), 0.000001);
    }

    @Test
    public void testInfixPrecedence() {
        assertEquals(14.0, Parser.parseInfix("2 + 3 * 4").eval(), 0.000001);
        assertEquals(10.0, Parser.parseInfix("2 * 3 + 4").eval(), 0.000001);
        assertEquals(128.0, Parser.parseInfix("2 * 4 ^ 3").eval(), 0.000001);
    }

    @Test
    public void testInfixParentheses() {
        assertEquals(
                14.0,
                Parser.parseInfix("2 * ( 3 + 4 )").eval(),
                0.000001
        );

        assertEquals(
                20.0,
                Parser.parseInfix("( 2 + 3 ) * 4").eval(),
                0.000001
        );

        assertEquals(
                14.0,
                Parser.parseInfix("( 2 * ( 3 + 4 ) )").eval(),
                0.000001
        );
    }

    @Test
    public void testInfixAssociativity() {
        assertEquals(3.0, Parser.parseInfix("8 - 3 - 2").eval(), 0.000001);
        assertEquals(1.5, Parser.parseInfix("2 * 3 / 4").eval(), 0.000001);
        assertEquals(512.0, Parser.parseInfix("2 ^ 3 ^ 2").eval(), 0.000001);
    }

    @Test
    public void testInfixRemainder() {
        assertEquals(1.0, Parser.parseInfix("10 % 3").eval(), 0.000001);
    }

    @Test
    public void testInfixExtraWhitespace() {
        assertEquals(5.0, Parser.parseInfix("  2   +  3  ").eval(), 0.000001);
    }

    @Test
    public void testInfixEmptyInput() {
        assertInfixError("", "empty input");
        assertInfixError("  ", "empty input");
    }

    @Test
    public void testInfixInvalidToken() {
        assertInfixError("2 + a", "invalid token");
        assertInfixError("2 a +", "invalid token");
    }

    @Test
    public void testInfixInsufficientOperands() {
        assertInfixError("2 +", "insufficient operands");
        assertInfixError("+ 2", "insufficient operands");
        assertInfixError("2 + * 3", "insufficient operands");
        assertInfixError("( )", "insufficient operands");
        assertInfixError("( 2 + )", "insufficient operands");
    }

    @Test
    public void testInfixTooManyOperands() {
        assertInfixError("2 3", "too many operands");
        assertInfixError("2 ( 3 )", "too many operands");
        assertInfixError("( 2 ) 3", "too many operands");
    }

    @Test
    public void testInfixMismatchedOpenParenthesis() {
        assertInfixError("( 2 + 3", "mismatched open paren");
    }

    @Test
    public void testInfixMismatchedCloseParenthesis() {
        assertInfixError("2 + 3 )", "mismatched close paren");
    }

    /*
     * Purpose: Check the exception message for an invalid postfix expression.
     * Input: A postfix expression and its expected error message
     * Output: None
     * @param input: String, the expression to test
     * @param message: String, the expected exception message
     * Example: an empty expression should have the message "empty input".
     */
    private void assertPostfixError(String input, String message) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Parser.parsePostfix(input)
        );

        assertEquals(message, exception.getMessage());
    }

    /*
     * Purpose: Check the exception message for an invalid infix expression.
     * Input: An infix expression and its expected error message
     * Output: None
     * @param input: String, the expression to test
     * @param message: String, the expected exception message
     * Example: an empty expression should have the message "empty input".
     */
    private void assertInfixError(String input, String message) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Parser.parseInfix(input)
        );

        assertEquals(message, exception.getMessage());
    }
}