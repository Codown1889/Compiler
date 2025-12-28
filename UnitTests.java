import java.nio.file.*;
import java.util.*;

import org.junit.Assert;
import org.junit.jupiter.api.Test;

/*	Parser 2
 *  @Author Chaoji Yang
 */

class UnitTests {

	/* Lexer 1 */
	
	@Test
	void testPeek() {
		var temp = new StringHandler("123456");
		Assert.assertEquals('1', temp.peek(0));
		Assert.assertEquals('2', temp.peek(1));
		Assert.assertEquals('6', temp.peek(5));
	}

	@Test
	void testPeekString() {
		var temp = new StringHandler("123456");
		Assert.assertEquals("", temp.peekString(0));
		Assert.assertEquals("2", temp.peekString(1));
		Assert.assertEquals("23456", temp.peekString(5));
	}

	@Test
	void testGetChar() {
		var temp = new StringHandler("123456");
		Assert.assertEquals('2', temp.getChar());
		Assert.assertEquals('3', temp.getChar());
	}

	@Test
	void testSwallow() {
		var temp = new StringHandler("123456");
		temp.Swallow(1);
		Assert.assertEquals('2', temp.peek(0));
		temp.Swallow(4);
		Assert.assertEquals('6', temp.peek(0));
	}

	@Test
	void testIsDone() {
		var temp = new StringHandler("123456");
		Assert.assertFalse(temp.isDone());
		temp.Swallow(6);
		Assert.assertTrue(temp.isDone());
	}

	@Test
	void testRemainder() {
		var temp = new StringHandler("123456");
		Assert.assertEquals("123456", temp.Remainder());
		temp.Swallow(2);
		Assert.assertEquals("3456", temp.Remainder());
	}

	@Test
	void testLexer_and_Token_Word() throws Exception {
		var temp = new Lexer(new StringHandler("an empty line\n"));
		temp.Lex();

		// 1st token
		Token token = (Token) temp.getTokenList().get(0);
		Assert.assertEquals("an", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(1, token.getStartPosition());

		// 2nd token
		token = (Token) temp.getTokenList().get(1);
		Assert.assertEquals("empty", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(4, token.getStartPosition());

		// 3rd token
		token = (Token) temp.getTokenList().get(2);
		Assert.assertEquals("line", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(10, token.getStartPosition());

		// 4th token
		token = (Token) temp.getTokenList().get(3);
		Assert.assertEquals(null, token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(14, token.getStartPosition());
	}

	@Test
	void testLexer_and_Token_Combine() throws Exception {
		var temp = new Lexer(new StringHandler("5 goodbye\n"));
		temp.Lex();

		// 1st token
		Token token = (Token) temp.getTokenList().get(0);
		Assert.assertEquals("5", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(1, token.getStartPosition());

		// 2nd token
		token = (Token) temp.getTokenList().get(1);
		Assert.assertEquals("goodbye", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(3, token.getStartPosition());

		// 3rd token
		token = (Token) temp.getTokenList().get(2);
		Assert.assertEquals(null, token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(10, token.getStartPosition());
	}
	
	@Test
	void testLexer_and_Token_Digit() throws Exception {
		var temp = new Lexer(new StringHandler("5.23 8.5 3\n"));
		temp.Lex();

		// 1st token
		Token token = (Token) temp.getTokenList().get(0);
		Assert.assertEquals("5.23", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(1, token.getStartPosition());

		// 2nd token
		token = (Token) temp.getTokenList().get(1);
		Assert.assertEquals("8.5", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(6, token.getStartPosition());

		// 3rd token
		token = (Token) temp.getTokenList().get(2);
		Assert.assertEquals("3", token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(10, token.getStartPosition());

		// 4th token
		token = (Token) temp.getTokenList().get(3);
		Assert.assertEquals(null, token.getMember());
		Assert.assertEquals(1, token.getLineNumber());
		Assert.assertEquals(11, token.getStartPosition());
	}

	/* Lexer 2 */
	
	@Test
	void testFullLine1() throws Exception {
		var temp = new Lexer(new StringHandler("$0 = tolower($0)"));
		temp.Lex();
		Assert.assertEquals(8, temp.getTokenList().size());

		Token[] token = new Token[temp.getTokenList().size()];
		for (int i = 0; i < token.length; i++) {
			token[i] = (Token) temp.getTokenList().get(i);
		}
		Assert.assertEquals(Token.TokenType.DOLLAR, token[0].getType());
		Assert.assertEquals(Token.TokenType.NUMBER, token[1].getType());
		Assert.assertEquals(Token.TokenType.EQUAL, token[2].getType());
		Assert.assertEquals(Token.TokenType.WORD, token[3].getType());
		Assert.assertEquals("tolower", token[3].getMember());
		Assert.assertEquals(Token.TokenType.LEFT_ROUND, token[4].getType());
		Assert.assertEquals(Token.TokenType.DOLLAR, token[5].getType());
		Assert.assertEquals(Token.TokenType.NUMBER, token[6].getType());
		Assert.assertEquals(Token.TokenType.RIGHT_ROUND, token[7].getType());
	}
	
	@Test
	void testFullLine2() throws Exception {
		//Used a file as input for better handling all of the cases
		Path myPath = Paths.get("C:\\Users\\jerry\\Desktop\\testLexer2.txt");
		String content = new String(Files.readAllBytes(myPath));
		
		var temp = new Lexer(new StringHandler(content));
		temp.Lex();
		Assert.assertEquals(51, temp.getTokenList().size());
		temp.Display();

		Token[] token = new Token[temp.getTokenList().size()];
		for (int i = 0; i < token.length; i++) {
			token[i] = (Token) temp.getTokenList().get(i);
		}
		Assert.assertEquals(Token.TokenType.FOR, token[0].getType());
		Assert.assertEquals(Token.TokenType.WORD, token[2].getType());
		Assert.assertEquals(Token.TokenType.SEPARATOR, token[4].getType());
		Assert.assertEquals(Token.TokenType.STRINGLITERAL, token[6].getType());
		Assert.assertEquals("She said, \"hello there\" and then she left.", token[6].getMember());
		Assert.assertEquals(Token.TokenType.LESSER_EQUAL, token[11].getType());
		Assert.assertEquals(Token.TokenType.NOT_MATCH, token[20].getType());
		Assert.assertEquals(Token.TokenType.MATCH, token[32].getType());
		Assert.assertEquals(Token.TokenType.LINEFEED, token[46].getType());
		Assert.assertEquals(Token.TokenType.PATTERN, token[50].getType());
		Assert.assertEquals("apple bee", token[50].getMember());
	}
	
	/* Parser 1 */
	
	@Test
	void testParser() throws Exception {
		
		// test for 2 functions (ParseFunction & Peek & MoreTokens & MatchAndRemove)
		// test for 3 BEGIN and 4 END (ParseAction & Peek & MoreTokens & MatchAndRemove)
		// test for 6 line feed (acceptSeparator)
		// test for 1 semicolon (acceptSeparator)
		String content = "function haha(one, two){} \n"
				+ "BEGIN\n"
				+ "END\n"
				+ "function happyHappy(a,b,c,d,e,f,g)\n"
				+ "END\n"
				+ "END BEGIN\n"
				+ "BEGIN; END";
		
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		ProgramNode tempNode = tempParse.Parse();
		tempParse.Display();
		
		// check for number of elements in each list
		Assert.assertEquals(3, tempNode.getBeginList().size());
		Assert.assertEquals(4, tempNode.getEndList().size());
		Assert.assertEquals(0, tempNode.getBlockList().size());
		Assert.assertEquals(2, tempNode.getFunctionList().size());
		
		// check for the function name of functions inputed
		Assert.assertEquals("haha", tempNode.getFunctionList().get(0).getFunctionName());
		Assert.assertEquals("happyHappy", tempNode.getFunctionList().get(1).getFunctionName());
		
		// check for the parameters of the first function
		LinkedList<String> testParameter = new LinkedList<String>();
		testParameter.add("one");
		testParameter.add("two");
		Assert.assertEquals(testParameter, tempNode.getFunctionList().get(0).getParameterName());
		
		// check for the parameters of the second function
		testParameter.set(0, "a");
		testParameter.set(1, "b");
		testParameter.add("c");
		testParameter.add("d");
		testParameter.add("e");
		testParameter.add("f");
		testParameter.add("g");
		Assert.assertEquals(testParameter, tempNode.getFunctionList().get(1).getParameterName());
	}
	
	/* Parser 2 */
	
	@Test
	void testLeftValue() throws Exception {
		String content = "++a   ++$b   (++d)   -5   `[abc]`   e[++b]   $7";
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseBottomLevel().get().toString());
		System.out.println(tempParse.ParseBottomLevel().get().toString());
		System.out.println(tempParse.ParseBottomLevel().get().toString());
		System.out.println(tempParse.ParseBottomLevel().get().toString());
		System.out.println(tempParse.ParseBottomLevel().get().toString());
		System.out.println(tempParse.ParseBottomLevel().get().toString());
		System.out.println(tempParse.ParseBottomLevel().get().toString());
	}
	
	/* Parser 3 */
	
	@Test
	void testPostInc_Dec() throws Exception {
		String content = "++a   --b   c++   d--";
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get().toString());
		System.out.println(tempParse.ParseOperation().get().toString());
		System.out.println(tempParse.ParseOperation().get().toString());
		System.out.println(tempParse.ParseOperation().get().toString());
	}
	
	@Test
	void testAssignmentValue() throws Exception {
		String content = "a^=b";
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());

		content = "a%=b";
		
		tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
		
		content = "a+=b";
		tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
		
		content = "a!=b";
		tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
		
		content = "a>=b";
		tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
		
		content = "a==b";
		tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
		
	}
	
	@Test
	void testExpression() throws Exception {
		String content = "a%=b^(b-+4)^b%2/(c*-2-d+e)";
		
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
	}
	
	// this one should be exception
	@Test
	void testString() throws Exception {
		Path myPath = Paths.get("C:\\Users\\jerry\\Desktop\\testParser3.txt");
		String content = new String(Files.readAllBytes(myPath));
				
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
	}

	// this one should be exception
	@Test
	void testEqual() throws Exception {
		String content = "a=b-=c";
		
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		
		System.out.println(tempParse.ParseOperation().get());
	}
	
	/* Parser 4 */
	
	@Test
	void testParser4() throws Exception {
		Path myPath = Paths.get("C:\\Users\\Chaoji Yang\\Desktop\\Tests\\testParser4.txt");
		String content = new String(Files.readAllBytes(myPath));
				
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		tempParse.Parse();
		
		tempParse.Display();
	}
	
	/* Interpreter 1 */
	
	@Test
	void testInterpreter1() throws Exception {
		HashMap<String, InterpreterDataType> temp = new HashMap<>();
		temp.put("string", new InterpreterDataType("apple banana"));
		temp.put("string", new InterpreterDataType("bee honey"));
		
		var tempInterpret = new Interpreter(null, null);
		System.out.println(((BuiltInFunctionDefinitionNode)tempInterpret.function.get("print")).execute(temp));
	}
	
	/* Interpreter 2 */
	
	@Test
	void testInterpreter2() throws Exception {
		Path myPath = Paths.get("C:\\Users\\Chaoji Yang\\Desktop\\Tests\\testParser4.txt");
		String content = new String(Files.readAllBytes(myPath));
				
		var tempLex = new Lexer(new StringHandler(content));
		tempLex.Lex();
		
		@SuppressWarnings("unchecked")
		var tempParse = new Parser(tempLex.getTokenList());
		tempParse.Parse();
		
		var node1 = new AssignmentNode(new VariableReferenceNode("a"), new OperationNode(new ConstantNode("2", "NUMBER"), Optional.of(new ConstantNode("2", "NUMBER")), OperationNode.operation.ADD));
		var node2 = new OperationNode(new VariableReferenceNode("a"), Optional.of(new VariableReferenceNode("a")), OperationNode.operation.EQ);
		var node3 = new OperationNode(new ConstantNode("abc", "STRING"), Optional.of(new ConstantNode("efg", "STRING")), OperationNode.operation.CONCATENATION);
		
		var tempInterpret = new Interpreter(null, null);
		System.out.println(tempInterpret.getIDT(Optional.of(node1), null).getValue());
		System.out.println(tempInterpret.getIDT(Optional.of(node2), null).getValue());
		System.out.println(tempInterpret.getIDT(Optional.of(node3), null).getValue());
	}
	
}