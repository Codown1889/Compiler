import java.util.*;
import java.util.regex.Pattern;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class Interpreter {
	class LineManager {
		List<String> list;
		
		public LineManager(List<String> list) {
			this.list = list;
		}
		
		boolean SplitAndAssign() {
			String[] temp = list.get(NR).split(FS, -1);
			
			for(String s: temp)
				file.put("$" + NR, new InterpreterDataType(s));
			
			NF += 1;
			NR += 1;
			FNR += 1;
			
			if (list.isEmpty())
				return false;
			else
				return true;
		}
	}
	
	private HashMap<String, InterpreterDataType> file; // global variables
	public HashMap<String, FunctionDefinitionNode> function; // built in functions
	
	private ProgramNode node; // program node
	private LineManager line; // line manager
	private String fileName, FS, OFMT, OFS, ORS; // string indicators
	private int NF, NR, FNR; // integer indicators
	
	// Set the default value of the FS global variable to " " (a single space), OFMT to "%.6g", OFS to " " and ORS to "\n". 
	public Interpreter(ProgramNode node, Path path) throws Exception {
		this.node = node;
		this.line = new LineManager(new LinkedList<String>());
		this.file = new HashMap<>();
		this.function = new HashMap<>();
		
		if (path != null) {
			this.line = new LineManager(Files.readAllLines(path));
		}
		
		// presets
		this.fileName = "";
		this.FS = " ";
		this.OFMT = "%.6g";
		this.OFS = " ";
		this.ORS = "\n";
		this.NF = this.NR = this.FNR = 0;
		
		//print, printf, getline, next, gsub, index, length, match, split, sprintf, sub, substr, tolower, toupper
		BuiltInFunctionDefinitionNode print = new BuiltInFunctionDefinitionNode("print", null, null, true);
		print.map = this::print;
		function.put("print", print);
		BuiltInFunctionDefinitionNode printf = new BuiltInFunctionDefinitionNode("printf", null, null, true);
		printf.map = this::printf;
		function.put("printf", printf);
		BuiltInFunctionDefinitionNode getline = new BuiltInFunctionDefinitionNode("getline", null, null, false);
		getline.map = this::getline;
		function.put("getline", getline);
		BuiltInFunctionDefinitionNode next = new BuiltInFunctionDefinitionNode("next", null, null, false);
		next.map = this::next;
		function.put("next", next);
		BuiltInFunctionDefinitionNode gsub = new BuiltInFunctionDefinitionNode("gsub", null, null, false);
		gsub.map = this::gsub;
		function.put("gsub", gsub);
		BuiltInFunctionDefinitionNode index = new BuiltInFunctionDefinitionNode("index", null, null, false);
		index.map = this::index;
		function.put("index", index);
		BuiltInFunctionDefinitionNode length = new BuiltInFunctionDefinitionNode("length", null, null, false);
		length.map = this::length;
		function.put("length", length);
		BuiltInFunctionDefinitionNode match = new BuiltInFunctionDefinitionNode("match", null, null, false);
		match.map = this::match;
		function.put("match", match);
		BuiltInFunctionDefinitionNode split = new BuiltInFunctionDefinitionNode("split", null, null, false);
		split.map = this::split;
		function.put("split", split);
		BuiltInFunctionDefinitionNode sprintf = new BuiltInFunctionDefinitionNode("sprintf", null, null, false);
		sprintf.map = this::sprintf;
		function.put("sprintf", sprintf);
		BuiltInFunctionDefinitionNode sub = new BuiltInFunctionDefinitionNode("sub", null, null, false);
		sub.map = this::sub;
		function.put("sub", sub);
		BuiltInFunctionDefinitionNode substr = new BuiltInFunctionDefinitionNode("substr", null, null, false);
		substr.map = this::substr;
		function.put("substr", substr);
		BuiltInFunctionDefinitionNode tolower = new BuiltInFunctionDefinitionNode("tolower", null, null, false);
		tolower.map = this::tolower;
		function.put("tolower", tolower);
		BuiltInFunctionDefinitionNode toupper = new BuiltInFunctionDefinitionNode("toupper", null, null, false);
		toupper.map = this::toupper;
		function.put("toupper", toupper);
	}
	
	// print
	String print(HashMap<String, InterpreterDataType> map) {
		return map.get("string").getValue();
	}
	
	// print format
	String printf(HashMap<String, InterpreterDataType> map) {
		return String.format(map.get("pattern").getValue(), map.get("string").getValue());
	}
	
	// get line
	String getline(HashMap<String, InterpreterDataType> map) {
		this.line.SplitAndAssign();
		return file.get("getline").getValue();
	}
	
	// next
	String next(HashMap<String, InterpreterDataType> map) {
		this.line.SplitAndAssign();
		return file.get("next").getValue();
	}
	
	// replace all
	String gsub(HashMap<String, InterpreterDataType> map) {
		var regex = Pattern.compile(map.get("pattern").getValue());
		return regex.matcher(map.get("string").getValue()).replaceAll(map.get("replace").getValue());
	}
	
	// index of
	String index(HashMap<String, InterpreterDataType> map) {
		int index = Integer.parseInt(map.get("index").getValue());
		return ((InterpreterDataType)(map.values().toArray()[index])).getValue();
	}
	
	// length
	String length(HashMap<String, InterpreterDataType> map) {
		var length = map.get("string").getValue();
		return length.length() + "";
	}
	
	// matches
	String match(HashMap<String, InterpreterDataType> map) {
		return String.format(map.get("pattern").getValue(), map.get("string").getValue());
	}
	
	// split
	String split(HashMap<String, InterpreterDataType> map) {
		String[] split = map.get("string").getValue().split(map.get("split").getValue());
		HashMap<String, InterpreterDataType> IADT = new HashMap<>();
		for(int i = 0; i < split.length; i++)
			IADT.put("$" + i, new InterpreterDataType(split[i]));
		return (new InterpreterArrayDataType(IADT)).toString();
	}
	
	// string of print format
	String sprintf(HashMap<String, InterpreterDataType> map) {
		return String.format(map.get("pattern").getValue(), map.get("string").getValue());
	}
	
	// replace first
	String sub(HashMap<String, InterpreterDataType> map) {
		var regex = Pattern.compile(map.get("pattern").getValue());
		return regex.matcher(map.get("string").getValue()).replaceFirst(map.get("replace").getValue());
	}
	
	// sub string
	String substr(HashMap<String, InterpreterDataType> map) {
		int start, end;
		if (map.containsKey("start") && !map.containsKey("end")) {
			start = Integer.parseInt(map.get("start").getValue());
			return (map.get("string").getValue()).substring(start);
		}
		else if (map.containsKey("start") && map.containsKey("end")) {
			start = Integer.parseInt(map.get("start").getValue());
			end = Integer.parseInt(map.get("end").getValue());
			return (map.get("string").getValue()).substring(start, end);
		}
		else {
			return map.get("string").getValue();
		}
	}
	
	// lower case
	String tolower(HashMap<String, InterpreterDataType> map) {
		return map.get("string").getValue().toLowerCase();
	}
	
	// upper case
	String toupper(HashMap<String, InterpreterDataType> map) {
		return map.get("string").getValue().toUpperCase();
	}
	
	// calls function for getIDT()
	String RunFunctionCall(FunctionCallNode node, HashMap<String, Node> local) {
		return "";
	}
	
	// handles interpreting nodes from parser
	InterpreterDataType getIDT(Optional<Node> node, HashMap<String, Node> local) throws Exception {
		
		// assignment
		if (node.get().getClass() == AssignmentNode.class) {
			AssignmentNode copy = (AssignmentNode)node.get();
			if (copy.getLeft().getClass() == VariableReferenceNode.class) {
				InterpreterDataType temp = getIDT(Optional.of(copy.getRight()), local);
				file.put(((VariableReferenceNode)copy.getLeft()).getName(), temp);
				return temp;
			}
		}
		
		// constant
		else if (node.get().getClass() == ConstantNode.class) {
			ConstantNode copy = (ConstantNode)node.get();
			return new InterpreterDataType(copy.getConstant());
		}
		
		// function call
		else if (node.get().getClass() == FunctionCallNode.class) {
			FunctionCallNode copy = (FunctionCallNode)node.get();
			InterpreterDataType temp = new InterpreterDataType(RunFunctionCall(copy, local));
			file.put(copy.getName(), temp);
			return temp;
		}
		
		// pattern
		else if (node.get().getClass() == PatternNode.class) {
			throw new Exception("Can't have pattern as a function.");
		}
		
		// ternary
		else if (node.get().getClass() == TernaryNode.class) {
			TernaryNode copy = (TernaryNode)node.get();
			if (getIDT(copy.getExpression(), local).getValue() == "true") { // true case
				InterpreterDataType temp = getIDT(copy.getTrueCase(), local);
				file.put(temp.getValue(), temp);
				return temp;
			}
			else if (getIDT(copy.getExpression(), local).getValue() == "false") { // false case
				InterpreterDataType temp = getIDT(copy.getFalseCase(), local);
				file.put(temp.getValue(), temp);
				return temp;
			}
		}
		
		// variable
		else if (node.get().getClass() == VariableReferenceNode.class) {
			VariableReferenceNode copy = (VariableReferenceNode)node.get();
			if (copy.getExpressionIndex() == null || copy.getExpressionIndex().isEmpty()) { // variable
				if (!file.containsKey(copy.getName())) {
					file.put(copy.getName(), new InterpreterDataType("0"));
				}
				return new InterpreterDataType(copy.getName());
			}
			else if (copy.getExpressionIndex() != null && copy.getExpressionIndex().isPresent()) { // array
				var temp = new InterpreterDataType(copy.getName());
				if (file.containsValue(temp) && file.get(temp).getClass() == InterpreterArrayDataType.class) {
					throw new Exception("Array unrecognizable.");
				}
				else if (!file.containsValue(temp)) {
					HashMap<String, InterpreterDataType> sub = new HashMap<>();
					sub.put(copy.getName(), new InterpreterDataType(copy.getExpressionIndex().get().toString()));
					file.put(copy.getName(), new InterpreterArrayDataType(sub));
				}
				return new InterpreterDataType(copy.getName());
			}
		}
		
		// operation
		else if (node.get().getClass() == OperationNode.class) {
			OperationNode copy = (OperationNode)node.get(); // copy of node
			InterpreterDataType left = null, right = null; // left and right
			
			// set left and right
			if (copy.getLeft() != null)
				left = getIDT(Optional.of(copy.getLeft()), local);
			if (copy.getRight() != null)
				right = getIDT(copy.getRight(), local);
			
			// handle the interpreting
			switch(copy.getType()) {
				// ++a, a++
				case PREINC, POSTINC:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) + 1) + "");
				// --a, a--
				case PREDEC, POSTDEC:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) - 1) + "");
				// +a
				case UNARYPOS:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) * 1) + "");
				// -a
				case UNARYNEG:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) * -1) + "");
				// a ^ b
				case EXPONENT:
					return new InterpreterDataType(Math.pow(Float.parseFloat(left.getValue()), Float.parseFloat(right.getValue())) + "");
				// a % b
				case MODULO:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) % Float.parseFloat(right.getValue())) + "");
				// a + b
				case ADD:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) + Float.parseFloat(right.getValue())) + "");
				// a - b
				case SUBTRACT:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) - Float.parseFloat(right.getValue())) + "");
				// a * b
				case MULTIPLY:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) * Float.parseFloat(right.getValue())) + "");
				// a / b
				case DIVIDE:
					return new InterpreterDataType((Float.parseFloat(left.getValue()) / Float.parseFloat(right.getValue())) + "");
				// a == b
				case EQ:
					boolean temp1 = left.getValue().equals(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp1 + ""));
					return new InterpreterDataType(temp1 + "");
				// a != b
				case NE:
					boolean temp2 = !left.getValue().equals(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp2 + ""));
					return new InterpreterDataType(temp2 + "");
				// a <= b
				case LE:
					boolean temp3 = false;
					if (left.getValue().compareTo(right.getValue()) <= 0)
						temp3 = true;
					file.put(left.getValue(), new InterpreterDataType(temp3 + ""));
					return new InterpreterDataType(temp3 + "");
				// a >= b
				case GE:
					boolean temp4 = false;
					if (left.getValue().compareTo(right.getValue()) >= 0)
						temp4 = true;
					file.put(left.getValue(), new InterpreterDataType(temp4 + ""));
					return new InterpreterDataType(temp4 + "");
				// !a
				case NOT:
					boolean temp5 = !Boolean.parseBoolean(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp5 + ""));
					return new InterpreterDataType(temp5 + "");
				// a && b
				case AND:
					boolean temp6 = Boolean.parseBoolean(left.getValue()) && Boolean.parseBoolean(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp6 + ""));
					return new InterpreterDataType(temp6 + "");
				// a || b
				case OR:
					boolean temp7 = Boolean.parseBoolean(left.getValue()) || Boolean.parseBoolean(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp7 + ""));
					return new InterpreterDataType(temp7 + "");
				// a ~ b
				case MATCH:
					boolean temp8 = left.getValue().matches(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp8 + ""));
					return new InterpreterDataType(temp8 + "");
				// !(a ~ b)
				case NOTMATCH:
					boolean temp9 = !left.getValue().matches(right.getValue());
					file.put(left.getValue(), new InterpreterDataType(temp9 + ""));
					return new InterpreterDataType(temp9 + "");
				// $(a)
				case DOLLAR:
					InterpreterDataType temp10 = right;
					file.put(left.getValue(), temp10);
					return temp10;
				// "a" + "b"
				case CONCATENATION:
					InterpreterDataType temp11 = new InterpreterDataType(((ConstantNode)copy.getLeft()).getConstant() + ((ConstantNode)copy.getRight().get()).getConstant());
					file.put(left.getValue(), temp11);
					return temp11;
				// a in array
				case IN:
					InterpreterDataType temp12 = right;
					file.put(left.getValue(), temp12);
					return temp12;
				default:
					throw new Exception("False Operation."); // throw exception if nothing found
			}
		}
		throw new Exception(node.get().toString()); // general exception holder
	}
	
	ReturnType InterpretListOfStatements (LinkedList<StatementNode> statements, HashMap<String, InterpreterDataType> local) throws Exception {
		for (var s : statements) {
			var temp = ProcessStatement(s, null); // process each statement
			switch(temp.getType()) {
				case BREAK, RETURN:
					return temp; // return if Break or Return
				default:
					break;
			}
		}
		return null; // if no Break or Return, return null
	}

	
	ReturnType ProcessStatement(StatementNode statement, HashMap<String, InterpreterDataType> local) throws Exception {
		// assignment
		if (statement.getClass() == AssignmentNode.class) {
			AssignmentNode copy = (AssignmentNode) statement;
			
			// evaluate left and right node
			if (getIDT(Optional.of(copy.getLeft()), null).equals(getIDT(Optional.of(copy.getRight()), null))) {
				return new ReturnType(getIDT(Optional.of(copy.getRight()), null).getValue(), null);
			}
		}

		// break
		else if (statement.getClass() == BreakNode.class) {
			return new ReturnType(null, ReturnType.Type.BREAK);
		}

		// continue
		else if (statement.getClass() == ContinueNode.class) {
			return new ReturnType(null, ReturnType.Type.CONTINUE);
		}

		// delete
		else if (statement.getClass() == DeleteNode.class) {
			DeleteNode copy = (DeleteNode) statement;
			if(local.remove(copy) == null) {
				file.remove(copy); // remove that variable from the array
			}
		}

		// do while
		else if (statement.getClass() == DoWhileNode.class) {
			DoWhileNode copy = (DoWhileNode) statement;
			do {
				ReturnType temp = InterpretListOfStatements(copy.getBlock().list, local); // process block
				if (temp.getType() == ReturnType.Type.BREAK) {
					break;
				}
				else if (temp.getType() == ReturnType.Type.RETURN) {
					return temp;
				}
			} while (getIDT(copy.getCondition(), null).getValue().equals("true")); // evaluate condition
		}

		// for
		else if (statement.getClass() == ForNode.class) {
			ForNode copy = (ForNode) statement;
			if (copy.getKind().equals("FOR - ADVANCE")) { // initial
				String name = ((VariableReferenceNode)copy.getCondition2().get()).getName(); // evaluate the array
				if (local.containsKey(name) || file.containsKey(name)) { // make sure the array exist
					for (Map.Entry<String, InterpreterDataType> entry : local.entrySet()) { // loop through the array
						ReturnType temp = InterpretListOfStatements(copy.getBlock().list, local); // process block
						if (temp.getType() == ReturnType.Type.BREAK) {
							break;
						}
						else if (temp.getType() == ReturnType.Type.RETURN) {
							return temp;
						}
					}
				}
				else {
					throw new Exception("Array do not exist.");
				}
			}
			else { // regular
				getIDT(copy.getCondition1(), null); // initialize the first condition
				while(getIDT(copy.getCondition2(), null).getValue().equals("true")) { // evaluate the second condition
					ReturnType temp = InterpretListOfStatements(copy.getBlock().list, local); // process block
					if (temp.getType() == ReturnType.Type.BREAK) {
						break;
					}
					else if (temp.getType() == ReturnType.Type.RETURN) {
						return temp;
					}
					getIDT(copy.getCondition3(), null); // process the third condition
				}
			}
		}
		
		// function call
		else if (statement.getClass() == FunctionCallNode.class) {
			FunctionCallNode copy = (FunctionCallNode) statement;
			return new ReturnType(RunFunctionCall(copy, null), null); // return function call
		}
		
		// if
		else if (statement.getClass() == IfNode.class) {
			IfNode copy = (IfNode) statement;
			while (copy.getNext() != null) { // go through the linked list until the else is found
				ReturnType temp = InterpretListOfStatements(copy.getBlock().list, local); // process block for if or else if
				if (temp.getType() == ReturnType.Type.BREAK) {
					break;
				}
				else if (temp.getType() == ReturnType.Type.RETURN) {
					return temp;
				}
				copy = copy.getNext(); // move to the next slot in the linked list
			}
			ReturnType temp = InterpretListOfStatements(copy.getNext().getBlock().list, local); // process block for else
			if (temp != null)
				return temp; // return if Break or Return is found
		}
		
		// return
		else if (statement.getClass() == ReturnNode.class) {
			ReturnNode copy = (ReturnNode) statement;
			if (copy.getBlock() != null) {
				ReturnType temp = ProcessStatement(copy.getBlock(), local);
				return new ReturnType(temp.getValue(), temp.getType()); // return the Return
			}
		}
		
		// while
		else if (statement.getClass() == WhileNode.class) {
			WhileNode copy = (WhileNode) statement;
			while (getIDT(copy.getCondition(), null).getValue().equals("true")) { // evaluate condition
				ReturnType temp = InterpretListOfStatements(copy.getBlock().list, local); // process block
				if (temp.getType() == ReturnType.Type.BREAK) {
					break;
				}
				else if (temp.getType() == ReturnType.Type.RETURN) {
					return temp;
				}
			}
		}
		
		// error
		else {
			throw new Exception("Statement Error."); // if the statement is not recognizable, throw error
		}
		
		return null; // return null after processing for current statement is finished
	}

	
}
