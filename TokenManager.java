import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class TokenManager {
	private LinkedList<Token> tokenList; // list of tokens

	TokenManager(LinkedList<Token> tokenList) {
		this.tokenList = tokenList;
	}

	// peek “j” tokens ahead and return the token if we aren’t past the end of the
	// token list.
	Optional<Token> Peek(int j) {
		if (!(j >= tokenList.size()))
			return Optional.of(tokenList.get(j));
		return null;
	}

	// returns true if the token list is not empty
	boolean MoreTokens() {
		return !tokenList.isEmpty();
	}

	// looks at the head of the list. If the token type of the head is the same as
	// what was passed in, remove that token from the list and return it. In all
	// other cases, returns Optional.Empty(). You will use this extensively.
	Optional<Token> MatchAndRemove(Token.TokenType t) {
		if(MoreTokens() && ((Token)tokenList.get(0)).getType().equals(t)) {
			Token temp = tokenList.get(0);
			tokenList.remove(0);
			return Optional.of(temp);
		}
		return Optional.empty();
	}
	
	

}
