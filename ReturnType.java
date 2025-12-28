
public class ReturnType {

	enum Type {NORMAL, BREAK, CONTINUE, RETURN};
	
	private Type type;
	private String value;
	
	public ReturnType(String value, Type type) {
		this.type = type;
		this.value = value;
	}
	
	public ReturnType(Type type) {
		this.type = type;
		this.value = "";
	}
	
	Type getType() {
		return this.type;
	}
	
	String getValue() {
		return this.value;
	}
	
	public String toString() {
		return "ReturnType[" + this.type + "](" + this.value + ")";
	}
}
