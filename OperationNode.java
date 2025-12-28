import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class OperationNode extends Node {

	// operation pool
	enum operation {
		EQ, NE, LT, LE, GT, GE, AND, OR, NOT, MATCH, NOTMATCH, DOLLAR, PREINC, POSTINC, PREDEC, POSTDEC, UNARYPOS,
		UNARYNEG, IN, EXPONENT, ADD, SUBTRACT, MULTIPLY, DIVIDE, MODULO, CONCATENATION
	}

	private operation type; // operation type
	private Node left; // left node
	private Optional<Node> right; // right node

	// constructors
	public OperationNode(Node left, Optional<Node> right, operation type) {
		this.left = left;
		this.right = right;
		this.type = type;
	}
	
	public OperationNode(Node left, operation type) {
		this.left = left;
		this.type = type;
	}
	
	public OperationNode(Optional<Node> right, operation type) {
		this.right = right;
		this.type = type;
	}
	
	// accessors
	operation getType() {
		return type;
	}
	
	Node getLeft() {
		return left;
	}
	
	Optional<Node> getRight() {
		return right;
	}

	// toString
	@Override
	public String toString() {
		if(right != null)
			return type + "[Operation]{" + left + " , " + right.get() + "}";
		else
			return type + "[Operation]{" + left + " , " + right + "}";
	}

}
