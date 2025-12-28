
/*	Parser 2
 *  @Author Chaoji Yang
 */

public abstract class Node {
	
	// basic node class
	public Node() {}
	
	public Node(Node node) {
		this.next = node;
	}
	
	// next part in the tree
	public Node next;
	
	// abstract toString
	public abstract String toString();
	
}