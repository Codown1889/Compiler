public class ReturnNode extends StatementNode {
	private StatementNode block;
	
	public ReturnNode(StatementNode block) {
		this.block = block;
	}
	
	// Accessors
	StatementNode getBlock() {
		return this.block;
	}

	@Override
	public String toString() {
		return "RETURN\n---------------------------------------------------\nBlock:\t" + block + "\n---------------------------------------------------";
	}

}
