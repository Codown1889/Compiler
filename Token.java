
/*	Parser 2
 *  @Author Chaoji Yang
 */

public class Token {

	// enum set up
	enum TokenType {
		WORD, NUMBER, SEPARATOR,
		// String
		STRINGLITERAL, PATTERN,
		// double symbol
		GREATER_EQUAL, PLUS_PLUS, MINUS_MINUS, LESSER_EQUAL, EQUAL_EQUAL, NOT_EQUAL, EXPONENT_EQUAL, MODULUS_EQUAL,
		TIME_EQUAL, DIVIDE_EQUAL, PLUS_EQUAL, MINUS_EQUAL, NOT_MATCH, AND, APPEND, OR, LINEFEED,
		// single symbol
		LEFT_CURLY, RIGHT_CURLY, LEFT_SQUARE, RIGHT_SQUARE, LEFT_ROUND, RIGHT_ROUND, DOLLAR, MATCH, EQUAL, LEFT_ANGLE,
		RIGHT_ANGLE, NOT, PLUS, EXPONENT, MINUS, WILDCARD, COLON, TIME, DIVIDE, MODULUS, SEMICOLON, BAR,
		COMMA,
		// java key
		WHILE, IF, DO, FOR, BREAK, CONTINUE, ELSE, RETURN,
		// awk key
		BEGIN, END, PRINT, PRINTF, NEXT, IN, DELETE, GETLINE, EXIT, NEXTFILE, FUNCTION
	}

	private TokenType type; // type of the token
	private String member; // the value of the token
	private int lineNumber; // the line number
	private int startPosition; // the character position of the start of the token

	// constructor for TokenType, line number and position
	Token(TokenType type, int line, int startPosition) {
		this.type = type;
		this.lineNumber = line;
		this.startPosition = startPosition;
	}

	// constructor for Everything
	Token(TokenType type, String value, int line, int position) {
		this.type = type;
		this.member = value;
		this.lineNumber = line;
		this.startPosition = position;
	}

	// toString
	public String toString() {
		return "\n - Token type: " + type.toString() + "\n - Value: " + member + "\n - Line number: " + lineNumber
				+ "\n - Start position: " + startPosition;
	}

	// getters for Junit test
	public TokenType getType() {
		return this.type;
	}

	// getters for Junit test
	public String getMember() {
		return this.member;
	}

	// getters for Junit test
	public int getLineNumber() {
		return this.lineNumber;
	}

	// getters for Junit test
	public int getStartPosition() {
		return this.startPosition;
	}

}