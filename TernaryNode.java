import java.util.*;

public class TernaryNode extends Node {
	private Optional<Node> expression; // expression to compare
	private Optional<Node> trueCase; // case if is true
	private Optional<Node> falseCase; // case if is false
	
	// constructor
	public TernaryNode(Optional<Node> expression, Optional<Node> trueCase, Optional<Node> falseCase) {
		this.expression = expression;
		this.trueCase = trueCase;
		this.falseCase = falseCase;
	}

	// accessors
	Optional<Node> getExpression() {
		return this.expression;
	}
	
	Optional<Node> getTrueCase() {
		return this.trueCase;
	}
	
	Optional<Node> getFalseCase() {
		return this.falseCase;
	}
	
	// toString
	@Override
	public String toString() {
		return "Expression: " + expression.get() + "\nTrue Case: " + trueCase.get() + "\nFalse Case: " + falseCase.get() + "\n";
	}}
