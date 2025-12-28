import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class FunctionDefinitionNode extends Node {

	private String functionName; // name of the function
	private LinkedList<String> parameterName; // list of parameters
	private BlockNode block; // block of statements

	// It should hold the function name, the collection of parameter name and a BlockNode.
	public FunctionDefinitionNode(String f_name, LinkedList<String> p_name, BlockNode block) {
		super();
		this.functionName = f_name;
		this.parameterName = p_name;
		this.block = block;
	}

	// toString
	@Override
	public String toString() {
		if (parameterName != null && block != null)
			return "\n - Function Name:\t" + functionName + "\n - Parameter Names:\t" + parameterName.toString() + block.toString();
		else if (block != null)
			return "\n - Function Name:\t" + functionName + "\n - Parameter Names:\t" + null + block.toString();
		else
			return "\n - Function Name:\t" + functionName + "\n - Parameter Names:\t" + null;

	}
	
	// getters for unit tests
	String getFunctionName() {
		return functionName;
	}
	
	LinkedList<String> getParameterName() {
		return parameterName;
	}

}
