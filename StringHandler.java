
/*	Parser 2
 *  @Author Chaoji Yang
 */

public class StringHandler {

	private String document; // awk file
	private int index; // finger position

	StringHandler(String document) {
		this.document = document;
		this.index = 0;
	}

	// looks “i” characters ahead and returns that character; doesn’t move the index
	char peek(int i) {
		return document.charAt(index + i);
	}

	// returns a string of the next “i” characters but doesn’t move the index
	String peekString(int i) {
		if (index + i + 1 < document.length())
			return document.substring(index + 1, index + i + 1);
		else if (index + 1 < document.length())
			return document.substring(index + 1);
		else
			return null;
	}

	// returns the next character and moves the index
	char getChar() {
		if(!isDone()) {
			index++;
			return document.charAt(index);
		}
		return '\0';
	}

	// moves the index ahead “i” positions
	void Swallow(int i) {
		index += i;
	}

	// returns true if we are at the end of the document
	boolean isDone() {
		if (index >= document.length() - 1)
			return true;
		return false;
	}

	// returns the rest of the document as a string
	String Remainder() {
		return document.substring(index);
	}

}