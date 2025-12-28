import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class VariableReferenceNode extends Node {
	private String variableName; // name of the variable
	private Optional<Node> expressionIndex; // expression in the array

	// constructor
	VariableReferenceNode(String name) {
		this.variableName = name;
	}

	// constructor
	VariableReferenceNode(String name, Optional<Node> index) {
		this.variableName = name;
		this.expressionIndex = index;
	}
	
	// accessors
	String getName() {
		return this.variableName;
	}
	
	Optional<Node> getExpressionIndex() {
		return this.expressionIndex;
	}

	// toString
	@Override
	public String toString() {
		if (expressionIndex != null)
			return variableName + "[Variable](" + expressionIndex.get() + ")";
		else
			return variableName + "[Variable](" + expressionIndex + ")";
	}
}
