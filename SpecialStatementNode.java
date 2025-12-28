public class SpecialStatementNode extends StatementNode {
	Node node;
	
	public SpecialStatementNode(Node node) {
		this.node = node;
	}

	@Override
	public String toString() {
		return node.toString();
	}
}
