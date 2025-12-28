public class DeleteNode extends StatementNode {
	private StatementNode block;
	
	public DeleteNode(StatementNode block) {
		this.block = block;
	}

	@Override
	public String toString() {
		return "DELETE\n---------------------------------------------------\nBlock:\n1\t" + block + "\n---------------------------------------------------";
	}

}
