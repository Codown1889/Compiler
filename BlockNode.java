import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class BlockNode extends Node {
	
	LinkedList<StatementNode> list; // list of statements
	Optional<Node> Condition; // optional condition

	// constructors
	public BlockNode() {
		this.list = new LinkedList<StatementNode>();
	}
	
	public BlockNode(Optional<Node> Condition) {
		this.list = new LinkedList<StatementNode>();
		this.Condition = Condition;
	}
	
	// toString
	@Override
	public String toString() {
		String str = "";
		
		for(int i = 0; i < list.size(); i++) {
			str += (i + 1) + "\t" + list.get(i);
			if(i + 1 < list.size())
				str += "\n";	
		}
		
		if (Condition != null)
			return "\n - Condition: " + Condition.get() + "\n - Statements: \n" + str;
		else
			return "\n - Condition: \n\t" + Condition + "\n - Statements: \n" + str;
	}

}
