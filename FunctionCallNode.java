import java.util.*;

public class FunctionCallNode extends StatementNode {
	private String name;
	private LinkedList<String> parameter;
	private LinkedList<Optional<Node>> content;
	private String kind;

	// Constructors
	public FunctionCallNode(String name, LinkedList<String> parameter) {
		this.name = name;
		this.parameter = parameter;
		this.kind = null;
	}
	
	public FunctionCallNode(String name, LinkedList<Optional<Node>> content, String kind) {
		this.name = name;
		this.content = content;
		this.kind = kind;
	}
	
	// Accessors
	String getName() {
		return this.name;
	}
	
	//return type + "[Operation]{" + left + " , " + right.get() + "}";
	@Override
	public String toString() {
		String str = "";
		
		if(kind != null) {
			if (!content.isEmpty()) {
				str = "FUNCTION CALL[" + name + "](";
				for (int i = 0; i < content.size(); i++) {
					if (content.get(i).isPresent())
						str += content.get(i).get();
					else
						str += content.get(i);
					if (i + 1 < content.size())
						str += " , ";
				}
				str += ")";
			}
			else
				str = "FUNCTION CALL[" + name + "]()";
		}
		else {
			if (!parameter.isEmpty()) {
				str = "FUNCTION CALL[" + name + "](";
				for (int i = 0; i < parameter.size(); i++) {
					str += parameter.get(i);
					if (i + 1 < parameter.size())
						str += " , ";
				}
				str += ")";
			} 
			else
				str = "FUNCTION CALL[" + name + "]()";
		}
		
		return str;
	}

}
