
/*	Parser 2
 *  @Author Chaoji Yang
 */

public class PatternNode extends Node {
	private String pattern; // value
	
	// constructor
	public PatternNode(String value) {
		this.pattern = value;
	}
	// toString
	@Override
	public String toString() {
		return "\n+++++++++++++++++++++++++++++++++++++++++++++++++++\nPattern\n - Value: " + pattern
				+ "\n+++++++++++++++++++++++++++++++++++++++++++++++++++";
	}
}
