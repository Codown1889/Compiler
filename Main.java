import java.nio.file.*;

/*  Parser 2
 *  @Author Chaoji yang
 */

public class Main {

	public static void main(String[] args) throws Exception {
		Path myPath = Paths.get("SomeAwkFile.awk");
		String content = new String(Files.readAllBytes(myPath));
		
		StringHandler data = new StringHandler(content);
		Lexer lexer = new Lexer(data);
		
		lexer.Lex();
		lexer.Display();
	}

}