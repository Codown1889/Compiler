import java.util.HashMap;

public class InterpreterArrayDataType extends InterpreterDataType {
	private HashMap<String, InterpreterDataType> map;
	
	public InterpreterArrayDataType(HashMap<String, InterpreterDataType> map) {
		this.map = map;
	}
	
	HashMap<String, InterpreterDataType> getMap() {
		return this.map;
	}
	
	public String toString() {
		String str = "";
		for(int i = 0; i < this.map.size(); i++)
			str += this.map.keySet().toArray()[i] + ":\t" + this.map.values().toArray()[i] + "\n";
		return str;
	}
	
}
