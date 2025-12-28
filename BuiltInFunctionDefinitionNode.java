import java.util.*;
import java.util.function.Function;

public class BuiltInFunctionDefinitionNode extends FunctionDefinitionNode {
	Function<HashMap<String, InterpreterDataType>, String> map;
	private boolean variadic;
	
	public BuiltInFunctionDefinitionNode(String f_name, LinkedList<String> p_name, BlockNode block, boolean variadic) {
		super(f_name, p_name, block);
		this.variadic = variadic;
	}
	
	String execute(HashMap<String, InterpreterDataType> map) {
		return this.map.apply(map);
	}

	public String toString() {
		return super.toString();
	}
	
}
