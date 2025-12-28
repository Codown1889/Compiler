import java.util.*;

public class ForNode extends StatementNode {
	private Optional<Node> condition1, condition2, condition3;
	private BlockNode block;
	private String kind;

	public ForNode(Optional<Node> condition1, Optional<Node> condition2, Optional<Node> condition3, BlockNode block) {
		this.condition1 = condition1;
		this.condition2 = condition2;
		this.condition3 = condition3;
		this.block = block;
		this.kind = "FOR - REGULAR";
	}
	
	public ForNode(Optional<Node> condition1, Optional<Node> condition2, BlockNode block) {
		this.condition1 = condition1;
		this.condition2 = condition2;
		this.condition3 = null;
		this.block = block;
		this.kind = "FOR - ADVANCE";
	}
	
	// Accessors
	public Optional<Node> getCondition1() {
		return condition1;
	}
	
	public Optional<Node> getCondition2() {
		return condition2;
	}
	
	public Optional<Node> getCondition3() {
		return condition3;
	}
	
	public BlockNode getBlock() {
		return block;
	}
	
	public String getKind() {
		return kind;
	}

	@Override
	public String toString() {
		String str = "";
		if (kind == "FOR - REGULAR")
			str += kind + "\n---------------------------------------------------\nCondition: \n1\t" + condition1.get() + "\n2\t" + condition2.get() + "\n3\t" + condition3.get();
		else if (kind == "FOR - ADVANCE")
			str += kind + "\n---------------------------------------------------\nCondition: \n1\t" + condition1.get() + "\n2\t" + condition2.get();
		
		if (block != null && block.toString().charAt(block.toString().length() - 1) != '-')
			return str + "\nBlock:" + block + "\n---------------------------------------------------";
		else if (block == null)
			return str + "\nBlock:" + block + "\n---------------------------------------------------";
		else
			return str + "\nBlock:" + block;
	}

}
