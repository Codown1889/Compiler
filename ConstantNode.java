
/*	Parser 2
 *  @Author Chaoji Yang
 */

public class ConstantNode extends Node {
	private String constant; // value
	private String kind; // determine if the constant is a string or a number

	// constructor
	public ConstantNode(String value, String kind) {
		this.constant = value;
		this.kind = kind;
	}
	
	// accessors
	String getConstant() {
		return constant;
	}
	
	String getKind() {
		return kind;
	}

	// toString
	@Override
	public String toString() {
		return kind + "[Constant](" + constant + ")";
	}
}
