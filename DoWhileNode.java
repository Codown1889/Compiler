import java.util.Optional;

public class DoWhileNode extends StatementNode {
	private Optional<Node> condition;
	private BlockNode block;

	public DoWhileNode(Optional<Node> condition, BlockNode block) {
		this.condition = condition;
		this.block = block;
	}
	
	Optional<Node> getCondition() {
		return this.condition;
	}
	
	BlockNode getBlock() {
		return this.block;
	}

	@Override
	public String toString() {
		String str = "DO WHILE\n---------------------------------------------------\nCondition: \n1\t" + condition.get() + "\nBlock:" + block;
		
		if (block != null && block.toString().charAt(block.toString().length() - 1) != '-')
			return str + "\n---------------------------------------------------";
		else if (block == null)
			return str + "\n---------------------------------------------------";
		else
			return str;

	}

}
