package trabajo.lexer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;


public class TrabajoLexer extends Lexer implements TokenConstants{
	
	
	public TrabajoLexer(File file) throws IOException 
	{
		super(file);
	}
	
	/**
	 * Constructor
	 * @param fis Fichero fuente
	 */
	public TrabajoLexer(FileInputStream fis) 
	{
		super(fis);
	}
	
	protected int transition(int state, char symbol) 
	{
		switch(state) {
		
		case 0:
			if(symbol == ' ' || symbol == '\r' || symbol == '\n' || symbol == '\t') return 1;
			else if (symbol == '/') return 2;
			else if(symbol == '-' || (symbol > 'a' && symbol < 'z') || (symbol > 'A' && symbol < 'Z')) return 6;
			else if (symbol == '\'' ) return 7;
			else if(symbol == ':') return 11;
			else if (symbol == '|') return 14;
			else if(symbol == ';') return 15;
			else if(symbol == '(') return 16;
			else if (symbol == ')') return 17;
			else if (symbol == '*') return 18;
			else if(symbol == '+') return 19;
			else if(symbol == '?') return 20;
			else return -1;
		case 2:
			if(symbol == '*') return 3;
			else return -1;
		case 3:
			if(symbol != '*') return 3;
			else if(symbol == '*') return 4;
			else return -1;
		case 4:
			if(symbol == '*') return 4;
			else if(symbol != '*' && symbol != '/') return 3;
			else if (symbol == '/') return 5;
			else return -1;
		case 6:
			if(symbol == '-' || (symbol > 'a' && symbol < 'z') || (symbol > 'A' && symbol < 'Z') || (symbol > '0' && symbol < '9')) return 6;
			else return -1;
		case 7:
			if(symbol != '\'' && symbol != '\\' && symbol != '\n' && symbol != '\r') return 9;
			else if(symbol == '\\') return 8;
			else return -1;
		case 8: 
			if(symbol == 'n' || symbol == 't' || symbol == 'b' || symbol == 'r' || symbol == 'f' ||
			symbol == '\\' || symbol == '\'' || symbol == '\"') return 9;
		case 9:
			if (symbol == '\'') return 10;
			else return -1;
		case 11:
			if(symbol == ':') return 12;
			else return -1;
		case 12:
			if(symbol == '=') return 13;
			else return -1;
		default:
			return -1;
		}

	}
	
	protected boolean isFinal(int state) {

		switch(state) {
		case 2:
		case 3:
		case 4:
		case 7:
		case 8:
		case 9:
		case 11: 
		case 12:
			return false;
		default:
			return true;
		}
	}
	
	protected Token getToken(int state, String lexeme, int row, int column) {
		
		switch(state) {
			case 1: return new Token(BLANK, lexeme, row, column);
			case 5: return new Token(COMMENT, lexeme, row, column);
			case 6: return new Token(getKind(lexeme), lexeme, row, column);
			case 10: return new Token(SYMBOL, lexeme, row, column);
			case 13: return new Token(ASSIGN, lexeme,row,column);
			case 14: return new Token(OR, lexeme, row, column);
			case 15: return new Token(SEMICOLON, lexeme, row, column);
			case 16: return new Token(LPAREN, lexeme, row, column);
			case 17: return new Token(RPAREN, lexeme, row, column);
			case 18: return new Token(STAR, lexeme,row,column);
			case 19: return new Token(PLUS, lexeme, row, column);
			case 20: return new Token(HOOK, lexeme,row,column);
			default:
				return null;
		}
	}
	
	private int getKind(String lexeme) 
	{
		if(lexeme.equals("boolean")) return BOOLEAN;
		else if(lexeme.equals("char")) return CHAR;
		else if(lexeme.equals("else")) return ELSE;
		else if(lexeme.equals("false")) return FALSE;
		else if(lexeme.equals("if")) return IF;
		else if(lexeme.equals("import")) return IMPORT;
		else if(lexeme.equals("int")) return INT;
		else if(lexeme.equals("library")) return LIBRARY;
		else if(lexeme.equals("native")) return NATIVE;
		else if(lexeme.equals("private")) return PRIVATE;
		else if(lexeme.equals("public")) return PUBLIC;
		else if(lexeme.equals("return")) return RETURN;
		else if(lexeme.equals("true")) return TRUE;
		else if(lexeme.equals("void")) return VOID;
		else if(lexeme.equals("while")) return WHILE;
		else return IDENTIFIER;
	}
    /*
	protected int transition(int state, char symbol) 
	{
		switch(state) // a = '
		{
			case 0:
				if(symbol == ' ' || symbol == '\n' || symbol == '\t' || symbol == '\r') return 1;
				else if(symbol == '/') return 2;
				else if(symbol >= 'a' && symbol <= 'z') return 6;
				else if(symbol >= 'A' && symbol <= 'Z') return 6;
				else if(symbol == '_') return 6;
				else if(symbol == '\'') return 7;
				else if(symbol == ':') return 11;
				else if(symbol == '|') return 14;
				else if(symbol == ';') return 15;
				else if(symbol == '(') return 16;
				else if(symbol == ')') return 17;
				else if(symbol == '*') return 18;
				else if(symbol == '+') return 29;
				else if(symbol == '?') return 20;
				else return -1;
			case 2:
				if(symbol == '*') return 3;
				else return -1;
			case 3:
				if(symbol != '*') return 3;
				else if(symbol == '*') return 4;
				else return -1;
			case 4:
				if(symbol == '*') return 4;
				else if(symbol != '*' && symbol != '/') return 3;
				else if(symbol == '/') return 5;
				else return -1;
			case 6: 
				if(symbol >= 'a' && symbol <= 'z') return 6;
				else if(symbol >= 'A' && symbol <= 'Z') return 6;
				else if(symbol >= '0' && symbol <= '9') return 6;
				else if(symbol == '_') return 6;
				else return -1;
			case 7:
				if(symbol != '\'' && symbol != '\n' && symbol != '\r' && symbol != '\\') return 9;
				else if(symbol == '\\') return 8;
				else return -1;
			case 8:
				if(symbol == 'n' || symbol == 't' || symbol == 'b' || symbol == 'r' || symbol == 'f' || symbol == '"' || symbol == '\\' || symbol == '\"') return 10;
				else return -1;
			case 9: 
				if(symbol == '\'') return 10;
				else return -1;
			case 11: 
				if(symbol == ':') return 12;
				else return -1;
			case 12:
				if(symbol == '=') return 13;
				else return -1;
			default:
				return -1;
			
				
		}
		
	}

	@Override
	protected boolean isFinal(int state) 
	{
		if(state <=0 || state > 21) return false;
		switch(state) 
		{
			case 2:
			case 3:
			case 4:
			case 7:
			case 8:
			case 9:
			case 11:
			case 12:
				return true;
			default: 
				return false;
		}
	}

	@Override
	protected Token getToken(int state, String lexeme, int row, int column) { 
		// TODO Auto-generated method stub
		switch(state) 
		{
		    case 1: return new Token(BLANK, lexeme, row, column);
		    case 6: return new Token(getKind(lexeme), lexeme , row, column);
		    case 5: return new Token(COMMENT, lexeme, row, column);
		    case 10: return new Token(CHAR_LITERAL, lexeme, row, column);
		    case 13: return new Token(EQ, lexeme, row, column);
		    case 14: return new Token(OR, lexeme, row, column);
		    case 15: return new Token(SEMICOLON, lexeme, row, column);
		    case 16: return new Token(LPAREN, lexeme, row, column);
		    case 17: return new Token(RPAREN, lexeme, row, column);
		    case 18: return new Token(STAR, lexeme, row, column);
		    case 19: return new Token(PLUS, lexeme, row, column);
		    case 20: return new Token(HOOK, lexeme, row, column);
		    default: return null;
		}
	}
	
	private int getKind(String lexeme) {
		if(lexeme.equals("boolean")) return BOOLEAN;
		else if(lexeme.equals("char")) return CHAR;
		else if(lexeme.equals("else")) return ELSE;
		else if(lexeme.equals("false")) return FALSE;
		else if(lexeme.equals("if")) return IF;
		else if(lexeme.equals("import")) return IMPORT;
		else if(lexeme.equals("int")) return INT;
		else if(lexeme.equals("library")) return LIBRARY;
		else if(lexeme.equals("native")) return NATIVE;
		else if(lexeme.equals("private")) return PRIVATE;
		else if(lexeme.equals("public")) return PUBLIC;
		else if(lexeme.equals("return")) return RETURN;
		else if(lexeme.equals("true")) return TRUE;
		else if(lexeme.equals("void")) return VOID;
		else if(lexeme.equals("while")) return WHILE;
		else return IDENTIFIER;
	}
	*/
		
	
}
