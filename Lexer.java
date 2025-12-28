import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class Lexer {

	private LinkedList<Token> tokenList = new LinkedList<Token>(); // list of tokens
	private HashMap<String, Token.TokenType> keyMap = new HashMap<>();
	private HashMap<String, Token.TokenType> singleSymbol = new HashMap<>();
	private HashMap<String, Token.TokenType> doubleSymbol = new HashMap<>();

	private StringHandler data; // String handler
	private int lineNumber = 1; // line numbers
	private int linePosition = 1; // line positions
	private boolean isToken = true; // check if the first index is a number or letter

	// constructor
	Lexer(StringHandler data) throws Exception {
		this.data = data;
		ProcessKey();
	}

	// while, if, do, for, break, continue, else, return, BEGIN, END, print, printf,
	// next, in, delete, getline, exit, nextfile, function
	void ProcessKey() {
		String[] keys = new String[] { "while", "if", "do", "for", "break", "continue", "else", "return", "BEGIN",
				"END", "print", "printf", "next", "in", "delete", "getline", "exit", "nextfile", "function" };

		for (String key : keys) {
			keyMap.put(key, Token.TokenType.valueOf(key.toUpperCase()));
		}

		String[] singles = new String[] { "{", "}", "[", "]", "(", ")", "$", "~", "=", "<", ">", "!", "+", "^", "-",
				"?", ":", "*", "/", "%", ";", "|", "," };
		String[] singleSymbolName = new String[] { "LEFT_CURLY", "RIGHT_CURLY", "LEFT_SQUARE", "RIGHT_SQUARE",
				"LEFT_ROUND", "RIGHT_ROUND", "DOLLAR", "MATCH", "EQUAL", "LEFT_ANGLE", "RIGHT_ANGLE", "NOT", "PLUS",
				"EXPONENT", "MINUS", "WILDCARD", "COLON", "TIME", "DIVIDE", "MODULUS", "SEMICOLON", "BAR",
				"COMMA", };

		int index1 = 0;
		for (String Single : singles) {
			singleSymbol.put(Single, Token.TokenType.valueOf(singleSymbolName[index1]));
			index1++;
		}

		String[] doubles = new String[] { ">=", "++", "--", "<=", "==", "!=", "^=", "%=", "*=", "/=", "+=", "-=", "!~",
				"&&", ">>", "||", "\\n" };
		String[] doubleSymbolName = new String[] { "GREATER_EQUAL", "PLUS_PLUS", "MINUS_MINUS", "LESSER_EQUAL",
				"EQUAL_EQUAL", "NOT_EQUAL", "EXPONENT_EQUAL", "MODULUS_EQUAL", "TIME_EQUAL", "DIVIDE_EQUAL", "PLUS_EQUAL",
				"MINUS_EQUAL", "NOT_MATCH", "AND", "APPEND", "OR", "LINEFEED" };

		int index2 = 0;
		for (String Double : doubles) {
			doubleSymbol.put(Double, Token.TokenType.valueOf(doubleSymbolName[index2]));
			index2++;
		}
	}

	// the “main” that will break the data from StringHandler into a linked list of
	// tokens.
	void Lex() throws Exception {

		// stopper for first check
		if (data.isDone()) {
			return;
		}

		// process first index
		if (isToken) {
			ProcessFirst();
			isToken = false;
		}
		
		// stopper for follow check
		if (data.isDone()) {
			return;
		}
		
		// When you encounter a #, loop to the end of the line
		if (data.peek(1) == '#') {
			ProcessComment();
		}

		// reads up through the matching “ and creates a string literal token
		else if (data.peek(1) == '"') {
			data.getChar();
			tokenList.add(ProcessStringLiteral(data));
			data.getChar();
		}
		
		// handle pattern
		else if (data.peek(1) == '`') {
			data.getChar();
			tokenList.add(ProcessPattern(data));
			data.getChar();
		}

		// If the character is a space or tab, we will just move past it (increment
		// position).
		else if (data.peek(1) == ' ' || data.peek(1) == '\t') {
			data.getChar();
			linePosition++;
		}

		// if the character is a linefeed (\n), we will create a new SEPARATOR token
		// with no “value” and add it to token list.
		// we should also increment the line number and set line position to 0.
		else if (data.peek(1) == '\n') {
			data.getChar();
			linePosition++;
			tokenList.add(new Token(Token.TokenType.SEPARATOR, lineNumber, linePosition));
			lineNumber++;
			linePosition = 0;
		}

		// if the character is a carriage return (\r), we will ignore it.
		else if (data.peek(1) == '\r') {
			data.getChar();
			linePosition++;
			// ignoring
		}

		// for single digit symbol
		else if (checkSymbol(data.peekString(2)) == 1) {
			linePosition++;
			tokenList.add(ProcessSingleSymbol(data.peek(1) + ""));
			data.getChar();
		}

		// for double digit symbol
		else if (checkSymbol(data.peekString(2)) == 2) {
			linePosition++;
			tokenList.add(ProcessDoubleSymbol(data.peekString(2)));
			data.Swallow(2);
		}

		// if the character is a digit, we need to call ProcessDigit and add the result
		// to our list of tokens.
		else if ((data.peek(1) + "").matches("^[0-9]+")) {
			tokenList.add(ProcessDigit(data));
		}

		// if the character is a letter, we need to call ProcessWord and add the result
		// to our list of tokens.
		else if ((data.peek(1) + "").matches("^[a-zA-Z]+")) {
			tokenList.add(ProcessWord(data));
		}

		// throw an exception if you encounter a character you don’t recognize.
		else {
			Display();
			throw new Exception("Character unreadable at line " + lineNumber + ", character " + (linePosition + 1) + ": " + data.peek(1));
		}

		// Recursive until the end of the String
		Lex();
	}

	// check for the first digit of the document
	void ProcessFirst() throws Exception {
		// #
		if (isToken && data.peek(0) == '#') {
			ProcessComment();
		}

		// \n
		else if (data.peek(0) == '\n') {
			data.getChar();
			linePosition++;
			tokenList.add(new Token(Token.TokenType.SEPARATOR, lineNumber, linePosition));
			lineNumber++;
			linePosition = 0;
		}

		// { } [ ] ( ) $ ~ = < > ! + ^ - ? : * / % ; \n | ,
		else if (checkSymbol((data.peek(0) + "") + data.peek(1)) == 1) {
			linePosition++;
			tokenList.add(ProcessSingleSymbol((data.peek(0) + "") + data.peek(1)));
		}

		// >= ++ -- <= == != ^= %= *= /= += -= !~ && >> ||
		else if (checkSymbol((data.peek(0) + "") + data.peek(1)) == 2) {
			linePosition++;
			tokenList.add(ProcessDoubleSymbol((data.peek(0) + "") + data.peek(1)));
			data.getChar();
		}

		// "" \"
		else if (data.peek(0) == '"') {
			data.getChar();
			tokenList.add(ProcessStringLiteral(data));
		}
		
		// `
		else if (data.peek(0) == '`') {
			data.getChar();
			tokenList.add(ProcessPattern(data));
		}

		// 0-9 .
		else if ((data.peek(0) + "").matches("^[0-9]+")) {
			tokenList.add(ProcessDigit(data));
		}

		// a-z A-Z _
		else if ((data.peek(0) + "").matches("^[a-zA-Z]+")) {
			tokenList.add(ProcessWord(data));
		}

		else {
			throw new Exception("Character unreadable at line " + lineNumber + ", character " + (linePosition + 1) + ": " + data.peek(1));
		}
	}
	
	//check for symbols, 1 means single symbol, 2 means double symbol, 0 means not a symbol
	int checkSymbol(String symbol) {
		String[] doubles = new String[] { ">=", "++", "--", "<=", "==", "!=", "^=", "%=", "*=", "/=", "+=", "-=", "!~",
				"&&", ">>", "||", "\\n" };

		for (String Double : doubles) {
			if(symbol.equals(Double)) {
				return 2;
			}
		}
		
		String[] singles = new String[] { "{", "}", "[", "]", "(", ")", "$", "~", "=", "<", ">", "!", "+", "^", "-",
				"?", ":", "*", "/", "%", ";", "|", "," };
		
		for (String Single : singles) {
			if((symbol.charAt(0) + "").equals(Single)) {
				return 1;
			}
		}
		
		return 0;
	}

	// loop to the end of comment line
	void ProcessComment() {
		while (!data.isDone() && data.peek(1) != '\n') {
			data.getChar();
			linePosition++;
		}
	}
	
	// Process double symbols
	Token ProcessDoubleSymbol(String symbols) {
		for (String characters : doubleSymbol.keySet()) {
			if (symbols.equals(characters)) {
				return new Token(doubleSymbol.get(symbols), characters, lineNumber, linePosition);
			}
		}
		return null;
	}

	// Process single symbols
	Token ProcessSingleSymbol(String symbol) {
		for (String character : singleSymbol.keySet()) {
			if ((symbol.charAt(0) + "").equals(character)) {
				return new Token(singleSymbol.get(symbol.charAt(0) + ""), character, lineNumber, linePosition);
			}
		}
		return null;
	}

	// method that returns a Token. It accepts letters, digits and underscores (_)
	// and make a String of them.
	Token ProcessWord(StringHandler word) {
		String str = ""; // new string after fix
		int position = 0; // position count

		// if current letter is a letter
		if ((word.peek(0) + "").matches("^[a-zA-Z]+")) {
			str += word.peek(0);
			position++;
		}

		// loop through the string
		while (true) {

			// accept a-z, A-Z, '_' letter
			if (!word.isDone() && (word.peek(1) + "").matches("^[a-zA-Z0-9_]+")) {
				str += word.peek(1);
				linePosition++;
				position++;
				data.getChar();
			}

			else {
				break;
			}
		}

		for (String keys : keyMap.keySet()) {
			if (str.equals(keys)) {
				return new Token(Token.TokenType.valueOf(str.toUpperCase()), lineNumber, linePosition - position + 1);
			}
		}

		// create token and return
		return new Token(Token.TokenType.WORD, str, lineNumber, linePosition - position + 1);
	}

	// method that returns a Token. It accepts accepts 0-9 and one '.'
	Token ProcessDigit(StringHandler digit) {
		String str = ""; // new string after fix
		boolean accept = true; // accept one '.'
		int position = 0; // position count

		// if current letter is a number
		if ((digit.peek(0) + "").matches("^[0-9]+")) {
			str += digit.peek(0);
			position++;
		}

		// if current letter is a '.'
		else if (digit.peek(0) == '.' && accept) {
			str += digit.peek(0);
			accept = false;
			position++;
		}

		// loop through the string
		while (true) {

			// accept 0-9 digit
			if (!digit.isDone() && (digit.peek(1) + "").matches("^[0-9]+")) {
				str += digit.peek(1);
				linePosition++;
				position++;
				data.getChar();
			}

			// accept '.' for only one time
			else if (!digit.isDone() && digit.peek(1) == '.' && accept) {
				str += digit.peek(1);
				linePosition++;
				position++;
				accept = false;
				data.getChar();
			}

			else {
				break;
			}
		}

		// create token and return
		return new Token(Token.TokenType.NUMBER, str, lineNumber, linePosition - position + 1);
	}
	
	// reads up through the matching ` and creates a pattern token
	Token ProcessPattern(StringHandler pattern) {
		String str = ""; // new string after fix
		int position = 0; // position count
		
		// loop through the string
		while (true) {
			
			// accept 0-9 pattern
			if (!pattern.isDone() && pattern.peek(1) != '`') {
				str += pattern.peek(1);
				linePosition++;
				position++;
				data.getChar();
			}

			else {
				break;
			}
		}
		
		return new Token(Token.TokenType.PATTERN, str, lineNumber, linePosition - position + 1);
	}

	// reads up through the matching " or \" and creates a string literal token
	Token ProcessStringLiteral(StringHandler literal) {
		String str = ""; // new string after fix
		int position = 0; // position count
		
		if (!literal.isDone() && literal.peek(0) != '"') {
			str += literal.peek(0);
			linePosition++;
			position++;
		}
		
		// loop through the string
		while (true) {
			
			// accept 0-9 literal
			if (!literal.isDone() && (literal.peek(1) != '"' || (literal.peek(0) == '\\' && literal.peek(1) == '"'))) {
				str += literal.peek(1);
				linePosition++;
				position++;
				data.getChar();
			}

			else {
				data.getChar();
				break;
			}
		}
		//System.out.println(str);
		// rearrange the text to proper format
		String temp = "";
		for (int i = 0; i < str.length(); i++) {
			if (i + 1 != str.length() && str.charAt(i) == '\\' && str.charAt(i + 1) == '"') {
				temp += '"';
				i++;
			} else {
				temp += str.charAt(i);
			}
		}

		// create token and return
		return new Token(Token.TokenType.STRINGLITERAL, temp, lineNumber, linePosition - position + 1);
	}

	// Print all tokens
	void Display() {
		for (int i = 0; i < tokenList.size(); i++) {
			System.out.println("---------------------------------------------------");
			System.out.println("TOKEN " + (i + 1) + tokenList.get(i));
		}
		System.out.println("---------------------------------------------------");
	}

	// getters for Junit test
	@SuppressWarnings("rawtypes")
	LinkedList getTokenList() {
		return tokenList;
	}

}