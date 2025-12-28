public class AssignmentNode extends StatementNode {
	
	// enum set up
	enum assignment {
		EQ
	}
	
	private assignment type;
	private Node left; // left node
	private OperationNode right; // right node

	// constructors
	public AssignmentNode(Node left, OperationNode right) {
		this.left = left;
		this.right = right;
		this.type = assignment.EQ;
	}
	
	// accessors
	assignment getType() {
		return type;
	}
		
	Node getLeft() {
		return left;
	}
		
	OperationNode getRight() {
		return right;
	}

	// toString
	@Override
	public String toString() {
		return type + "[Assignment]{" + left + " , " + right + "}";
	}
	
}
