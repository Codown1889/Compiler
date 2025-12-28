import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class Parser {
	private TokenManager tokenData;
	private ProgramNode node;
	private boolean preORpost; // check for (pre / post - increment / decrement) of ParseBottomLevel()
	private boolean passEqual; // check if equal can be allowed in this statement

	Parser(LinkedList<Token> tokenList) {
		this.tokenData = new TokenManager(tokenList);
		this.node = new ProgramNode();
		this.preORpost = false;
		this.passEqual = true;
	}
	
	ProgramNode getNode() {
		return this.node;
	}

	// accepts any number of separators (newline or semi-colon) and returns true if
	// it finds at least one.
	boolean AcceptSeparators() {
		boolean check = false;
		
		while (true) {
			if (tokenData.MatchAndRemove(Token.TokenType.SEPARATOR).isPresent())
				check = true;
			else if (tokenData.MatchAndRemove(Token.TokenType.SEMICOLON).isPresent())
				check = true;
			else
				return check;
		}
	}

	// Create a Parse method that returns a ProgramNode. While there are more tokens
	// in the TokenManager, it should loop calling two other methods –
	// ParseFunction() and ParseAction(). If neither one is true, it should throw an
	// exception.
	ProgramNode Parse() throws Exception {
		Node copy = node; // copy node

		// stopper for recursive
		if (!tokenData.MoreTokens()) {
			return (ProgramNode) copy;
		}

		// for throw exception
		if (ParseFunction(copy) == false && ParseAction(copy) == false) {
			throw new Exception();
		}

		AcceptSeparators(); // wipe the separators out of the way
		Parse(); // recurse

		return (ProgramNode) copy; // return the copy node
	}

	// check for function nodes
	boolean ParseFunction(Node node) throws Exception {
		var temp = tokenData.MatchAndRemove(Token.TokenType.FUNCTION); // remove function token and hold it

		// check if function exist
		if (!temp.isEmpty()) {
			LinkedList<String> parameter = new LinkedList<String>(); // parameters
			String name = tokenData.Peek(0).get().getMember(); // function name
			BlockNode block = null;

			tokenData.MatchAndRemove(Token.TokenType.WORD); // remove function name
			tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND); // remove the '(' from condition

			// loop through the condition, end at ')'
			while (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) {

				// check if the token is not a comma
				if (tokenData.MatchAndRemove(Token.TokenType.COMMA).isEmpty()) {
					parameter.add(tokenData.Peek(0).get().getMember()); // add the word into parameters
					tokenData.MatchAndRemove(Token.TokenType.WORD); // remove the word
				}
			}

			// remove '{' '}'
			if(tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) {				
				block = ParseBlock(true);
				tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY);
			}

			// add the function node
			this.node.addFunction(new FunctionDefinitionNode(name, parameter, block));
		}

		// return true if is a function, false otherwise
		if (!temp.isEmpty())
			return true;
		return false;
	}

	// check for block nodes
	boolean ParseAction(Node node) throws Exception {

		// remove BEGIN or END block token and hold it
		var temp1 = tokenData.MatchAndRemove(Token.TokenType.BEGIN);
		var temp2 = tokenData.MatchAndRemove(Token.TokenType.END);

		// add the block nodes to there belonging lists
		if (temp1.isPresent()) {
			tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY);
			this.node.addBegin(ParseBlock(true));
			tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY);
		} else if (temp2.isPresent()) {
			tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY);
			this.node.addEnd(ParseBlock(true));
			tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY);
		} else {
			if(tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) {
				this.node.addBlock(ParseBlock(true));
				tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY);
			}
			else
				this.node.addBlock(ParseBlock(false));
		}

		return true;
	}

	// process block nodes
	BlockNode ParseBlock(boolean passBlock) throws Exception {
		BlockNode block = new BlockNode();
		
		// check if is with "{}" or not
		if (passBlock) {
			// loop until "}" is found
			while(tokenData.MoreTokens() && tokenData.Peek(0).get().getType() != Token.TokenType.RIGHT_CURLY) {
				AcceptSeparators(); // remove separators
				switch(tokenData.Peek(0).get().getType()) { // for all cases
					case IF:
						block.list.add(ParseIf());
						break;
					case FOR:
						block.list.add(ParseFor());
						break;
					case WHILE:
						block.list.add(ParseWhile());
						break;
					case DO:
						block.list.add(ParseDoWhile());
						break;
					case CONTINUE:
						block.list.add(ParseContinue());
						break;
					case BREAK:
						block.list.add(ParseBreak());
						break;
					case RETURN:
						block.list.add(ParseReturn());
						break;
					case DELETE:
						block.list.add(ParseDelete());
						break;
					default:
						block.list.add(ParseStatement());
						break;
				}
			}
		}
		else {
			AcceptSeparators(); // remove separators
			switch(tokenData.Peek(0).get().getType()) { // for all cases
				case IF:
					block.list.add(ParseIf());
					break;
				case FOR:
					block.list.add(ParseFor());
					break;
				case WHILE:
					block.list.add(ParseWhile());
					break;
				case DO:
					block.list.add(ParseDoWhile());
					break;
				case CONTINUE:
					block.list.add(ParseContinue());
					break;
				case BREAK:
					block.list.add(ParseBreak());
					break;
				case RETURN:
					block.list.add(ParseReturn());
					break;
				case DELETE:
					block.list.add(ParseDelete());
					break;
				default:
					block.list.add(ParseStatement());
					break;
			}
		}
		
		// remove all the extra null values
		for(int i = 0; i < block.list.size(); i++)
			if (block.list.get(i) == null)
				block.list.remove(null);
		
		AcceptSeparators(); // remove separators
		return block; // return
	}

	// process unspecified block nodes
	Optional<Node> ParseOperation() throws Exception {
		Optional<Node> temp = ParseNextLevel();
		preORpost = false;
		passEqual = true;
		return temp;
	}
	
	// process individual statements
	StatementNode ParseStatement() throws Exception {
		Optional<Node> temp = ParseOperation();
		
		if (temp != null && temp.get().getClass() != FunctionCallNode.class) // for regular statements
			return new SpecialStatementNode(temp.get());
		else if (temp != null && temp.get().getClass() == FunctionCallNode.class) // for function call statements
			return (FunctionCallNode) temp.get();
		else
			return null;
	}
	
	// process function call
	FunctionCallNode parseFunctionCall(FunctionDefinitionNode function, String name) throws Exception {
		LinkedList<String> parameter = new LinkedList<String>(); // parameters
		
		if(function != null && name == null) {
			if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isPresent()) { // for (
				while (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) { // for )
					parameter.add(tokenData.MatchAndRemove(Token.TokenType.WORD).get().getMember()); // add parameters
					tokenData.MatchAndRemove(Token.TokenType.COMMA); // for ,
				}
				if (parameter.equals(function.getParameterName())) // compare to see if is match with the function list
					return new FunctionCallNode(function.getFunctionName(), parameter); // return
				else
					throw new Exception("False function call parameters: " + tokenData.Peek(0));
			} 
			else
				throw new Exception("Missing \"(\" for FUNCTION CALL");
		}
		else {
			switch (name) {
				case "getline":
					tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND);
					tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND);
					return new FunctionCallNode(name, new LinkedList<Optional<Node>>(), "print");
				case "print":
					LinkedList<Optional<Node>> tempPrint = new LinkedList<>();
					if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isPresent()) {
						tempPrint.add(ParseNextLevel());
						tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND);
					}
					return new FunctionCallNode(name, tempPrint, "print");
				case "printf":
					LinkedList<Optional<Node>> tempPrintf = new LinkedList<>();
					if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isPresent()) {
						while (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) { // for )
							tempPrintf.add(ParseNextLevel()); // add parameters
							tokenData.MatchAndRemove(Token.TokenType.COMMA); // for ,
						}
					}
					return new FunctionCallNode(name, tempPrintf, "printf");
				case "exit":
					return new FunctionCallNode(name, new LinkedList<Optional<Node>>(), "exit");
				case "nextfile":
					return new FunctionCallNode(name, new LinkedList<Optional<Node>>(), "nextfile");
				case "next":
					return new FunctionCallNode(name, new LinkedList<Optional<Node>>(), "next");
				default:
					throw new Exception("False partial function.");
			}
		}
	}
	
	// process delete
	DeleteNode ParseDelete() throws Exception {
		AcceptSeparators(); // remove separators
		if (tokenData.MatchAndRemove(Token.TokenType.DELETE).isPresent())
			return new DeleteNode(ParseStatement());
		return null;
	}
	
	// process return
	ReturnNode ParseReturn() throws Exception {
		AcceptSeparators(); // remove separators
		if (tokenData.MatchAndRemove(Token.TokenType.RETURN).isPresent())
			return new ReturnNode(ParseStatement());
		return null;
	}
	
	// process break
	BreakNode ParseBreak() throws Exception {
		AcceptSeparators(); // remove separators
		if (tokenData.MatchAndRemove(Token.TokenType.BREAK).isPresent())
			return new BreakNode();
		return null;
	}
	
	// process continue
	ContinueNode ParseContinue() throws Exception {
		AcceptSeparators(); // remove separators
		if (tokenData.MatchAndRemove(Token.TokenType.CONTINUE).isPresent())
			return new ContinueNode();
		return null;
	}
	
	// process do while loop
	DoWhileNode ParseDoWhile() throws Exception {
		Optional<Node> condition; // condition
		BlockNode block; // block
		AcceptSeparators(); // remove separators
		
		if (tokenData.MatchAndRemove(Token.TokenType.DO).isPresent()) {
			// getting block
			if(tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) { // for {
				block = ParseBlock(true); // block
				if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY).isEmpty()) // for }
					throw new Exception("Missing \"}\" for DO WHILE");
			}
			else {
				throw new Exception("Must have {} for do while loop."); // throw exception if can't find body
			}
			
			if (tokenData.MatchAndRemove(Token.TokenType.WHILE).isEmpty())
				throw new Exception("Must have 'while' for do while loop."); // throw exception if can't find body
			
			// getting condition
			if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isEmpty()) // left round
				throw new Exception("Missing \"(\" for DO WHILE");
			condition = ParseOperation(); // condition
			if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) // right round
				throw new Exception("Missing \")\" for DO WHILE");
			
			return new DoWhileNode(condition, block); // return
		}
		return null; // return null if is not a do while loop
	}
	
	// process while loop
	WhileNode ParseWhile() throws Exception {
		Optional<Node> condition; // condition
		BlockNode block; // block
		AcceptSeparators(); // remove separators
		
		if (tokenData.MatchAndRemove(Token.TokenType.WHILE).isPresent()) {
			// getting condition
			if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isEmpty()) // for (
				throw new Exception("Missing \"(\" for WHILE");
			condition = ParseOperation(); // condition
			if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) // for )
				throw new Exception("Missing \")\" for FOR");

			// getting block
			if(tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) { // for {
				block = ParseBlock(true); // block
				if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY).isEmpty()) // for }
					throw new Exception("Missing \"}\" for FOR");
			}
			else {
				block = ParseBlock(false); // for one line while loops
			}
			
			return new WhileNode(condition, block); // return
		}
		return null; // return null if is not a while loop
	}
	
	ForNode ParseFor() throws Exception {
		Optional<Node> condition1, condition2, condition3; // conditions
		BlockNode block; // block
		AcceptSeparators(); // remove separators
		
		if (tokenData.MatchAndRemove(Token.TokenType.FOR).isPresent()) {
			// getting conditions
			if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isEmpty()) // for (
				throw new Exception("Missing \"(\" for FOR");
			condition1 = ParseOperation(); // condition1 - initialization
			if (tokenData.MatchAndRemove(Token.TokenType.IN).isPresent()) { // for advanced for loops, EX: (i in array)
				condition2 = ParseOperation();
				condition3 = null;
			}
			else { // for regular for loops, EX: (i=0; i<10; i++)
				condition2 = ParseOperation();
				condition3 = ParseOperation();
			}
			if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) // for )
				throw new Exception("Missing \")\" for FOR");
			
			// getting block
			if(tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) { // for {
				block = ParseBlock(true); // block
				if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY).isEmpty()) // for }
					throw new Exception("Missing \"}\" for FOR");
			}
			else {
				block = ParseBlock(false); // for one line for loops
			}
			
			// return depends on the type of for loop
			if (condition3 != null) {
				return new ForNode(condition1, condition2, condition3, block);
			}
			else
				return new ForNode(condition1, condition2, block);
		}
		return null; // return null if is not a for loop
	}
	
	IfNode ParseIf() throws Exception {
		Optional<Node> condition; // condition
		BlockNode block; // block
		AcceptSeparators(); // remove separators
		
		if (tokenData.MatchAndRemove(Token.TokenType.IF).isPresent()) {
			// getting condition for if
			if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isEmpty()) // for (
				throw new Exception("Missing \"(\" for IF");
			condition = ParseOperation(); // condition
			if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) // for )
				throw new Exception("Missing \")\" for IF");
			
			// getting block for if
			if (tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) { // for {
				block = ParseBlock(true); // block
				if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY).isEmpty()) // for }
					throw new Exception("Missing \"}\" for IF");
			}
			else {
				block = ParseBlock(false); // for one line if statement
			}
			return new IfNode(condition, block, "IF", ParseIf()); // return recursively if else if exist
		}
		else if (tokenData.MatchAndRemove(Token.TokenType.ELSE).isPresent()) {
			// for else if
			if (tokenData.MatchAndRemove(Token.TokenType.IF).isPresent()) {
				// getting condition for else if
				if (tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND).isEmpty()) // for (
					throw new Exception("Missing \"(\" for ELSE IF");
				condition = ParseOperation(); // condition
				if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND).isEmpty()) // for )
					throw new Exception("Missing \")\" for ELSE IF");
				
				// getting block for else if
				if (tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) { // for {
					block = ParseBlock(true); // block
					if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY).isEmpty()) // for }
						throw new Exception("Missing \"}\" for ELSE IF");
				}
				else {
					block = ParseBlock(false); // for one line else if statement
				}
				return new IfNode(condition, block, "ELSE IF", ParseIf()); // return recursively until a else or the entire else if chain is finished
			}
			
			// for else
			else {
				// getting block for else
				if (tokenData.MatchAndRemove(Token.TokenType.LEFT_CURLY).isPresent()) { // for {
					block = ParseBlock(true); // block
					if (tokenData.MatchAndRemove(Token.TokenType.RIGHT_CURLY).isEmpty()) // for }
						throw new Exception("Missing \"}\" for ELSE");
				}
				else {
					block = ParseBlock(false); // for one line else statement
				}
				return new IfNode(block, "ELSE"); // return the else
			}
		}
		return null; // return null if is not a if statement
	}
	
	// process next level of nodes
	Optional<Node> ParseNextLevel() throws Exception {
		// handle colons and second half of curly brackets
		if (tokenData.Peek(0).get().getType() == Token.TokenType.RIGHT_CURLY || tokenData.Peek(0).get().getMember() == "in")
			return null;
		else if (tokenData.Peek(0).get().getType() == Token.TokenType.SEPARATOR || tokenData.Peek(0).get().getType() == Token.TokenType.SEMICOLON)
			return null;
		
		Optional<Node> constant = ParseBottomLevel(); // the first node before the operation symbol
		
		// check if there are more tokens to be process
		if (tokenData.MoreTokens() && constant != null) {
			
			// check for StringLiterals
			if (constant.get().getClass() == ConstantNode.class && ((ConstantNode)constant.get()).getKind().equals("STRINGLITERAL")) {
				
				// for comparing String literals, concatenation
				if (tokenData.Peek(1) != null && tokenData.Peek(1).get().getType() != Token.TokenType.STRINGLITERAL) {
					if (tokenData.Peek(0).get().getType() != Token.TokenType.EQUAL_EQUAL && tokenData.Peek(0).get().getType() != Token.TokenType.NOT_EQUAL && tokenData.Peek(0).get().getType() != Token.TokenType.PLUS) {
						tokenData.MatchAndRemove(Token.TokenType.EQUAL_EQUAL);
						tokenData.MatchAndRemove(Token.TokenType.NOT_EQUAL);
						tokenData.MatchAndRemove(Token.TokenType.PLUS);
						return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.CONCATENATION));
					}
					else {
						throw new Exception("can not compare or merge string by using anything besides (==, !=, +)"); // throw exception if not (== or != or +) is used
					}
				}
				
				// for merging String literals, concatenation
				else if (tokenData.Peek(1) != null) {
					if (tokenData.Peek(0).get().getType() != Token.TokenType.PLUS) {
						throw new Exception("can not merge string by using anything besides (+)"); // throw exception if not addition is used
					}
					else {
						tokenData.MatchAndRemove(Token.TokenType.PLUS);
						return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.CONCATENATION));
					}
				}
				
				// for singular String
				else {
					return constant;
				}
			}
			
			// other wise do other process checks
			else {
				
				// for condition expression
				if (tokenData.Peek(0).get().getType() == Token.TokenType.WILDCARD) {
					tokenData.MatchAndRemove(Token.TokenType.WILDCARD);
					Optional<Node> temp1 = null, temp2 = null;
					
					// try catch statement for getting true / false case
					temp1 = ParseNextLevel();
					if(!tokenData.MatchAndRemove(Token.TokenType.COLON).isEmpty()) {
						temp2 = ParseNextLevel();
					}
					else {
						throw new Exception();
					}
					return Optional.of(new TernaryNode(constant, temp1, temp2)); // return
				}
				
				// for colon
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.COLON) {
					return constant;
				}
				
				// for equals
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.EQUAL);
					if(passEqual) {
						passEqual = false;
						return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.EQ));
					}
					throw new Exception("Equal sign not allowed at the current place.");
				}
				
				// for match
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.MATCH) {
					tokenData.MatchAndRemove(Token.TokenType.MATCH);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.MATCH));
				}
				
				// for and
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.AND) {
					tokenData.MatchAndRemove(Token.TokenType.AND);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.AND));
				} 
				
				// for or
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.OR) {
					tokenData.MatchAndRemove(Token.TokenType.OR);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.OR));
				} 
				
				// for exponent
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.EXPONENT) {
					return Expression(constant);
				}
				
				// for modulo
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.MODULUS) {
					return Expression(constant);
				}
				
				// for add
				if (tokenData.Peek(0).get().getType() == Token.TokenType.PLUS) {
					return Expression(constant);
				} 
				
				// for subtraction
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.MINUS) {
					return Expression(constant);
				} 
				
				// for multiply
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.TIME) {
					return Expression(constant);
				} 
				
				// for divide
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.DIVIDE) {
					return Expression(constant);
				} 
				
				// for less than
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.LEFT_ANGLE) {
					tokenData.MatchAndRemove(Token.TokenType.LEFT_ANGLE);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.LT));
				} 
				
				// for greater than
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.RIGHT_ANGLE) {
					tokenData.MatchAndRemove(Token.TokenType.RIGHT_ANGLE);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.GT));
				} 
				
				// for not equal
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.NOT_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.NOT_EQUAL);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.NE));
				} 
				
				// for not match
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.NOT_MATCH) {
					tokenData.MatchAndRemove(Token.TokenType.NOT_MATCH);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.NOTMATCH));
				} 
				
				// for <=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.LESSER_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.LESSER_EQUAL);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.LE));
				} 
				
				// for >=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.GREATER_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.GREATER_EQUAL);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.GE));
				} 
				
				// for ==, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.EQUAL_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.EQUAL_EQUAL);
					return Optional.of(new OperationNode(constant.get(), ParseNextLevel(), OperationNode.operation.EQ));
				} 
				
				// for ^=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.EXPONENT_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.EXPONENT_EQUAL);
					return ParseAssignment(constant, OperationNode.operation.EXPONENT);
				} 
				
				// for %=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.MODULUS_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.MODULUS_EQUAL);
					return ParseAssignment(constant, OperationNode.operation.MODULO);
				} 
				
				// for *=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.TIME_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.TIME_EQUAL);
					return ParseAssignment(constant, OperationNode.operation.MULTIPLY);
				} 
				
				// for /=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.DIVIDE_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.DIVIDE_EQUAL);
					return ParseAssignment(constant, OperationNode.operation.DIVIDE);
				} 
				
				// for +=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.PLUS_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.PLUS_EQUAL);
					return ParseAssignment(constant, OperationNode.operation.ADD);
				} 
				
				// for -=, assignment
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.MINUS_EQUAL) {
					tokenData.MatchAndRemove(Token.TokenType.MINUS_EQUAL);
					return ParseAssignment(constant, OperationNode.operation.SUBTRACT);
				}
				
				// handle second half of parenthesis
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.RIGHT_ROUND) {
					return constant;
				}
				
				// for in
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.IN) {
					return constant;
				}
				
				// for comma
				else if (tokenData.Peek(0).get().getType() == Token.TokenType.COMMA) {
					return constant;
				}
				
				// handle separators
				else if (AcceptSeparators()) {
					return constant;
				}
				
				else {
					if (constant.get().getClass() == VariableReferenceNode.class) {
						for (FunctionDefinitionNode f: node.getFunctionList()) // compare all the names to see if is a function name
							if (((VariableReferenceNode)constant.get()).getName().equals(f.getFunctionName()))
								return Optional.of(parseFunctionCall(f, null));
						
						// for partial functions
						switch (((VariableReferenceNode)constant.get()).getName()) {
							case "getline":
								return Optional.of(parseFunctionCall(null, "getline"));
							case "print":
								return Optional.of(parseFunctionCall(null, "print"));
							case "printf":
								return Optional.of(parseFunctionCall(null, "printf"));
							case "exit":
								return Optional.of(parseFunctionCall(null, "exit"));
							case "nextfile":
								return Optional.of(parseFunctionCall(null, "nextfile"));
							case "next":
								return Optional.of(parseFunctionCall(null, "next"));
						}
					}
					
					return ParseBottomLevel(); // go to bottom level if is not a function name
				}
			}
		}
		else {
			return constant; // return constant if is the end of the expression
		}
	}
	
	// sub method to help process assignments
	Optional<Node> ParseAssignment(Optional<Node> start, OperationNode.operation operation) throws Exception {
		Optional<Node> end = null; // the first node before the operation symbol
		boolean equal = passEqual; // copy of the general equal check
		
		// check if there are more tokens to be process
		if(tokenData.MoreTokens()) {
			AcceptSeparators(); // wipe the separators out of the way
			passEqual = false; // no equal should allowed under assignment condition
			end = ParseNextLevel();
		}
		
		// reset equal allowance
		passEqual = true;
		
		// return or exception
		if (equal) {
			return Optional.of(new AssignmentNode(start.get(), new OperationNode(start.get(), end, operation)));
		}
		else {
			throw new Exception("Equal sign not allowed at the current place.");
		}
	}

	// parsing bottom values for ParseOperation()
	Optional<Node> ParseBottomLevel() throws Exception {
		
		// Check if there are more tokens to process
		if (tokenData.MoreTokens()) {
			
			// STRINGLITERAL = ConstantNode(value)
			if (tokenData.Peek(0).get().getType() == Token.TokenType.STRINGLITERAL) {
				preORpost = false;
				return Optional.of(new ConstantNode(tokenData.MatchAndRemove(Token.TokenType.STRINGLITERAL).get().getMember(), "STRINGLITERAL"));
			}
				
			// NUMBER = ConstantNode (value)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.NUMBER) {
				preORpost = false;
				return Optional.of(new ConstantNode(tokenData.MatchAndRemove(Token.TokenType.NUMBER).get().getMember(), "NUMBER"));
			}
			
			// PATTERN = PatternNode(value)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.PATTERN) {
				preORpost = false;
				return Optional.of(new PatternNode(tokenData.MatchAndRemove(Token.TokenType.PATTERN).get().getMember()));
			}
			
			// LPAREN + ParseBottomLevel() + RPAREN = result of ParseBottomLevel
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.LEFT_ROUND) {
				tokenData.MatchAndRemove(Token.TokenType.LEFT_ROUND);
				Optional<Node> temp = ParseNextLevel();
				tokenData.MatchAndRemove(Token.TokenType.RIGHT_ROUND);
				preORpost = false;
				return temp;
			}

			// NOT + ParseOperation() = Operation(result of ParseBottomLevel, NOT)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.NOT) {
				tokenData.MatchAndRemove(Token.TokenType.NOT);
				preORpost = false;
				return Optional.of(new OperationNode(ParseBottomLevel().get(), OperationNode.operation.NOT));
			}
			
			// MINUS + ParseOperation() = Operation(result of ParseBottomLevel, UNARYNEG)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.MINUS) {
				tokenData.MatchAndRemove(Token.TokenType.MINUS);
				preORpost = false;
				return Optional.of(new OperationNode(ParseBottomLevel().get(), OperationNode.operation.UNARYNEG));
			}
			
			// PLUS + ParseOperation() = Operation(result of ParseBottomLevel, UNARYPOS)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.PLUS) {
				tokenData.MatchAndRemove(Token.TokenType.PLUS);
				preORpost = false;
				return Optional.of(new OperationNode(ParseBottomLevel().get(), OperationNode.operation.UNARYPOS));
			}
			
			// INCREMENT + ParseOperation() = Operation(result of ParseBottomLevel, PREINC)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.PLUS_PLUS) {
				tokenData.MatchAndRemove(Token.TokenType.PLUS_PLUS);
				preORpost = true;
				return Optional.of(new OperationNode(ParseBottomLevel().get(), OperationNode.operation.PREINC));
			}
			
			// DECREMENT + ParseOperation() = Operation(result of ParseBottomLevel, PREDEC)
			else if (tokenData.Peek(0).get().getType() == Token.TokenType.MINUS_MINUS) {
				tokenData.MatchAndRemove(Token.TokenType.MINUS_MINUS);
				preORpost = true;
				return Optional.of(new OperationNode(ParseBottomLevel().get(), OperationNode.operation.PREDEC));
			}
			
			// for separators
			else if (AcceptSeparators() || tokenData.Peek(0).get().getType() == Token.TokenType.RIGHT_CURLY) {
				return null;
			}
			
			// Else return ParseLValue()
			else {
				Optional<Node> temp = ParseLValue(); // pre-struct ParseLValue()
				
				// if there are no upper increment or decrement, and the pre-struct is a variable
				if (preORpost == false && tokenData.MoreTokens() && temp.get().getClass() == VariableReferenceNode.class) {
					
					// ParseBottomLevel() + INC = Operation(result of ParseBottomLevel, POSTINC)
					if (tokenData.Peek(0).get().getType() == Token.TokenType.PLUS_PLUS) {
						tokenData.MatchAndRemove(Token.TokenType.PLUS_PLUS);
						return Optional.of(new OperationNode(temp.get(), OperationNode.operation.POSTINC));
					}
					
					// ParseBottomLevel() + DEC = Operation(result of ParseBottomLevel, POSTDEC)
					else if (tokenData.Peek(0).get().getType() == Token.TokenType.MINUS_MINUS) {
						tokenData.MatchAndRemove(Token.TokenType.MINUS_MINUS);
						return Optional.of(new OperationNode(temp.get(), OperationNode.operation.POSTDEC));
					}
				}
				
				preORpost = false; // reset the (pre / post) check
				return temp; // return the pre-struct
			}
		}
		else {
			return null; // if there are no more tokens and recursion is still going, return null
		}
	}

	// parsing left values for ParseOperation()
	Optional<Node> ParseLValue() throws Exception {
		Optional<Token> temp1 = Optional.empty(); // hold dollar sign
		Optional<Token> temp2 = Optional.empty(); // hold word
		
		AcceptSeparators(); // wipe the separators out of the way

		// check if is dollar sign or word
		temp1 = tokenData.MatchAndRemove(Token.TokenType.DOLLAR);
		if (temp1.isEmpty()) {
			temp2 = tokenData.MatchAndRemove(Token.TokenType.WORD);
		}
		
		// DOLLAR + ParseBottomLevel() = OperationNode(value, DOLLAR)
		if (temp1.isPresent()) {
			preORpost = false;
			return Optional.of(new OperationNode(ParseBottomLevel().get(), OperationNode.operation.DOLLAR));
		} 
		
		// for words
		else if (temp2.isPresent()) {
			
			// WORD + OPENARRAY + ParseOperation() + CLOSEARRAY = VariableReferenceNode(name, index)
			if (!tokenData.MatchAndRemove(Token.TokenType.LEFT_SQUARE).isEmpty()) {
				Optional<Node> temp = Optional.of(new VariableReferenceNode(temp2.get().getMember(), ParseBottomLevel()));
				tokenData.MatchAndRemove(Token.TokenType.RIGHT_SQUARE);
				preORpost = false;
				return temp;
			}
			
			// WORD (and no OPENARRAY) = VariableReferenceNode(name)
			else {
				return Optional.of(new VariableReferenceNode(temp2.get().getMember()));
			}
		}
		
		// for built in functions
		else {
			switch (tokenData.Peek(0).get().getType()) {
				case GETLINE:
					tokenData.MatchAndRemove(Token.TokenType.GETLINE);
					return Optional.of(new VariableReferenceNode("getline"));
				case PRINT:
					tokenData.MatchAndRemove(Token.TokenType.PRINT);
					return Optional.of(new VariableReferenceNode("print"));
				case PRINTF:
					tokenData.MatchAndRemove(Token.TokenType.PRINTF);
					return Optional.of(new VariableReferenceNode("printf"));
				case EXIT:
					tokenData.MatchAndRemove(Token.TokenType.EXIT);
					return Optional.of(new VariableReferenceNode("exit"));
				case NEXTFILE:
					tokenData.MatchAndRemove(Token.TokenType.NEXTFILE);
					return Optional.of(new VariableReferenceNode("nextfile"));
				case NEXT:
					tokenData.MatchAndRemove(Token.TokenType.NEXT);
					return Optional.of(new VariableReferenceNode("next"));
				default:
					throw new Exception("error: " + tokenData.Peek(0)); // throw exception if nothing matches
			}
		}
	}
	
	// calculation for expression, handling the factors (numbers, variables, positive, negative)
	Optional<Node> Factor(Optional<Node> first) throws Exception {
		Optional<Node> temp;
		if(first.isEmpty()) {
			temp = ParseBottomLevel();
		}
		else {
			temp = first;
		}
		
		switch (temp.get().getClass().toString()) {
			case "class OperationNode":
				if ((((OperationNode)temp.get()).getType() == OperationNode.operation.UNARYNEG))
					return temp;
				else if (((((OperationNode)temp.get()).getType() == OperationNode.operation.UNARYPOS)))
					return temp;
				break;
				
			case "class ConstantNode":
				if (((ConstantNode)temp.get()).getKind() == "NUMBER")
					return temp;
				break;
				
			case "class VariableReferenceNode":
				return temp;
		}
		
		if(temp.isPresent())
			return temp;
		else
			throw new Exception();
	}
	
	// calculation for expression, handle the highest priority - exponents
	Optional<Node> Exponent(Optional<Node> first) throws Exception {
		Optional<Node> left = Factor(first), right;
		do {
			OperationNode.operation op = null;
			if (tokenData.MatchAndRemove(Token.TokenType.EXPONENT).isPresent()) {
				op = OperationNode.operation.EXPONENT;
			}
			else {
				return left;
			}
			right = Factor(Optional.empty());
			left = Optional.of(new OperationNode(left.get(), right, op));
		} while(true);
	}

	// calculation for expression, handle the second highest priority - time, divide, modulo
	Optional<Node> Term(Optional<Node> first) throws Exception {
		Optional<Node> left = Exponent(first), right;
		
		do {
			OperationNode.operation op = null;
			if (tokenData.MatchAndRemove(Token.TokenType.TIME).isPresent()) {
				op = OperationNode.operation.MULTIPLY;
			}
			else if (tokenData.MatchAndRemove(Token.TokenType.DIVIDE).isPresent()) {
				op = OperationNode.operation.DIVIDE;
			}
			else if (tokenData.MatchAndRemove(Token.TokenType.MODULUS).isPresent()) {
				op = OperationNode.operation.MODULO;
			}
			else {
				return left;
			}
			right = Exponent(Optional.empty());
			left = Optional.of(new OperationNode(left.get(), right, op));
		} while(true);
	}

	// calculation for expression, handle the lowest priority - plus, minus, equal
	Optional<Node> Expression(Optional<Node> first) throws Exception {
		Optional<Node> left = Term(first), right;
		do { 
			OperationNode.operation op = null;
			if (tokenData.MatchAndRemove(Token.TokenType.PLUS).isPresent()) {
				op = OperationNode.operation.ADD;
			}
			else if (tokenData.MatchAndRemove(Token.TokenType.MINUS).isPresent()) {
				op = OperationNode.operation.SUBTRACT;
			}
			else if (tokenData.MatchAndRemove(Token.TokenType.EQUAL).isPresent()) {
				if (!passEqual || left.get().getClass() == OperationNode.class)
					throw new Exception("Can not have expression on the left of equal sign.");
			}
			else {
				return left;
			}
			right = Term(Optional.empty());
			left = Optional.of(new OperationNode(left.get(), right, op));
		} while(true);
	}

	// display the tree (currently don't have a tree for parser 1 yet)
	void Display() {
		System.out.println("***************************************************************************");
		System.out.println(node);
	}
}
