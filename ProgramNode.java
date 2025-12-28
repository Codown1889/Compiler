import java.util.*;

/*	Parser 2
 *  @Author Chaoji Yang
 */

public class ProgramNode extends Node {
	private List<BlockNode> beginList; // block nodes BEGIN
	private List<BlockNode> blockList; // other block nodes
	private List<BlockNode> endList; // block nodes END
	private List<FunctionDefinitionNode> functionList; // functions

	// constructor
	ProgramNode() {
		this.beginList = new ArrayList<BlockNode>();
		this.blockList = new ArrayList<BlockNode>();
		this.endList = new ArrayList<BlockNode>();
		this.functionList = new ArrayList<FunctionDefinitionNode>();
	}

	// toString
	@Override
	public String toString() {
		String str = "";

		for (BlockNode node : beginList) {
			str += "---------------------------------------------------\nBlock - Begin" + node.toString();
			if (node.toString().charAt(node.toString().length() - 1) != '-')
				str += "\n---------------------------------------------------";
			str += "\n***************************************************************************\n";
		}

		for (BlockNode node : blockList) {
			str += "---------------------------------------------------\nBlock - Block" + node.toString();
			if (node.toString().charAt(node.toString().length() - 1) != '-')
				str += "\n---------------------------------------------------";
			str += "\n***************************************************************************\n";
		}

		for (BlockNode node : endList) {
			str += "---------------------------------------------------\nBlock - End" + node.toString();
			if (node.toString().charAt(node.toString().length() - 1) != '-')
				str += "\n---------------------------------------------------";
			str += "\n***************************************************************************\n";
		}

		for (FunctionDefinitionNode node : functionList) {
			str += "---------------------------------------------------\nFunction - Function" + node.toString();
			if (node.toString().charAt(node.toString().length() - 1) != '-')
				str += "\n---------------------------------------------------";
			str += "\n***************************************************************************\n";
		}

		return str;
	}

	// adders
	void addBegin(BlockNode temp) {
		beginList.add(temp);
	}

	void addBlock(BlockNode temp) {
		blockList.add(temp);
	}

	void addEnd(BlockNode temp) {
		endList.add(temp);
	}

	void addFunction(FunctionDefinitionNode temp) {
		functionList.add(temp);
	}

	// getters for unit tests
	List<BlockNode> getBeginList() {
		return beginList;
	}

	List<BlockNode> getBlockList() {
		return blockList;
	}

	List<BlockNode> getEndList() {
		return endList;
	}

	List<FunctionDefinitionNode> getFunctionList() {
		return functionList;
	}
}
