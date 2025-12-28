import java.util.*;

public class IfNode extends StatementNode {
	private Optional<Node> condition;
	private BlockNode block;
	private IfNode next;
	private String kind;

	// for if & else if
	public IfNode(Optional<Node> condition, BlockNode block, String kind, IfNode next) {
		this.condition = condition;
		this.block = block;
		this.kind = kind;
		
		if(next != null)
			this.next = next;
		else
			this.next = null;
	}
	
	// for else
	public IfNode(BlockNode block, String kind) {
		this.block = block;
		this.next = null;
		this.kind = kind;
	}
	
	boolean checkExist() {
		if (this.condition == null && this.block == null && this.next == null)
			return false;
		return true;
	}
	
	// Accessors
	IfNode getNext() {
		return next;
	}
	
	Optional<Node> getCondition() {
		return condition;
	}
	
	BlockNode getBlock() {
		return block;
	}

	@Override
	public String toString() {
		String str = "";
		if (condition != null)
			str += kind + "\n---------------------------------------------------\nCondition: \n1\t" + condition.get() + "\nBlock:" + block;
		else
			str += kind + "\n---------------------------------------------------\nCondition: \n1\t" + condition + "\nBlock:" + block;
		
		if (block != null && block.toString().charAt(block.toString().length() - 1) != '-')
			str += "\n---------------------------------------------------";
		else if (block == null)
			str += "\n---------------------------------------------------";
		
		if (next != null) {
			if (next.condition != null)
				str += "\n\t" + next.toString();
			else
				str += "\n\t" + next.toString();
		}
		
		return str;
	}

}
