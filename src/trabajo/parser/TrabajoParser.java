package trabajo.parser;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import trabajo.lexer.Token;
import trabajo.lexer.TokenConstants;
import trabajo.lexer.TrabajoLexer;

public class TrabajoParser implements TokenConstants {

	/**
	 * Analizador l�xico
	 */
	private TrabajoLexer lexer;
	
	/**
	 * �ltimo token analizado
	 */
	private Token prevToken;

	/**
	 * Siguiente token de la cadena de entrada
	 */
	private Token nextToken;

	public TrabajoParser(FileInputStream fis) 
	{
		this.lexer = new TrabajoLexer(fis);
		this.prevToken = null;
		this.nextToken = lexer.getNextToken();
		this.errorCount = 0;
		this.errorMsg = "";
	}
	
	
	/**
	 * M�todo de an�lisis de un fichero
	 * 
	 * @param file Fichero a analizar
	 * @return Resultado del an�lisis sint�ctico
	 */
	public boolean parse(File file) throws IOException, SintaxException 
	{
		this.lexer = new TrabajoLexer(file);
		this.nextToken = lexer.getNextToken();
		//parseCompilationUnit();
		if(nextToken.getKind() == EOF) return true;
		else return false;
	}
	

	//----------------------------------------------------------------//
	//      Miembros privados dedicados al tratamiento de errores     //
	//----------------------------------------------------------------//

	/**
	 * Contador de errores
	 */
	private int errorCount;

	/**
	 * Mensaje de errores
	 */
	private String errorMsg;

	//----------------------------------------------------------------//
	//       M�todos relacionados con el tratamiento de errores       //
	//----------------------------------------------------------------//

	/**
	 * Obtiene el n�mero de errores del an�lisis
	 * @return
	 */
	public int getErrorCount()
	{
		return this.errorCount;
	}

	/**
	 * Obtiene el mensaje de error del an�lisis
	 * @return
	 */
	public String getErrorMsg()
	{
		return this.errorMsg;
	}

	/**
	 * Almacena un error de an�lisis
	 * @param ex
	 */
	private void catchError(Exception ex)
	{
		this.errorCount++;
		this.errorMsg += ex.toString();
	}

	/**
	 * Sincroniza la cadena de tokens
	 * @param left
	 * @param right
	 */
	private void skipTo(int[] left, int[] right) {
		boolean flag = false;
		if(prevToken.getKind() == EOF || nextToken.getKind() == EOF) flag = true;
		for(int i=0; i<left.length; i++) if(prevToken.getKind() == left[i]) flag = true;
		for(int i=0; i<right.length; i++) if(nextToken.getKind() == right[i]) flag = true;

		while(!flag) 
		{
			prevToken = nextToken;
			nextToken = lexer.getNextToken();
			if(prevToken.getKind() == EOF || nextToken.getKind() == EOF) flag = true;
			for(int i=0; i<left.length; i++) if(prevToken.getKind() == left[i]) flag = true;
			for(int i=0; i<right.length; i++) if(nextToken.getKind() == right[i]) flag = true;
		}
	}

	/**
	 * M�todo que consume un token de la cadena de entrada
	 * @param kind Tipo de token a consumir
	 * @throws SintaxException Si el tipo no coincide con el token 
	 */
	private void match(int kind) throws SintaxException 
	{
		if(nextToken.getKind() == kind) {
			prevToken = nextToken;
			nextToken = lexer.getNextToken();
		}
		else throw new SintaxException(nextToken,kind);
	}	
	
	public void tryFichero() 
	{
		int[] lsync = { };
		int[] rsync = { EOF };
		try
		{
			parseFichero();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	private void parseFichero() throws SintaxException 
	{
		int[] expected = { IDENTIFIER };
		switch(nextToken.getKind()) 
		{
			case IDENTIFIER:
				match(IDENTIFIER);
				match(EQ);
				tryExpr();
				match(SEMICOLON);
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	public void tryExpr() 
	{
		int[] lsync = {  };
		int[] rsync = { SEMICOLON, RPAREN };
		try
		{
			parseExpr();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	private void parseExpr() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN };
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
			case LPAREN:
				parseOption();
				parseExprPrime();
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	public void tryExprPrime() 
	{
		int[] lsync = { };
		int[] rsync = { SEMICOLON, RPAREN };
		try
		{
			parseExprPrime();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	private void parseExprPrime() throws SintaxException 
	{
		int[] expected = { OR, SEMICOLON, RPAREN };
		switch(nextToken.getKind()) 
		{
			case OR:
				match(OR);
				tryOption();
				tryExprPrime();
				break;
			case SEMICOLON:
			case RPAREN:
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	public void tryOption() 
	{
		int[] lsync = { };
		int[] rsync = { SEMICOLON, RPAREN, OR };
		try
		{
			parseOption();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	private void parseOption() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN };
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
			case LPAREN:
				tryBase();
				tryOptionPrime();
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	public void tryOptionPrime() 
	{
		int[] lsync = { };
		int[] rsync = { SEMICOLON, RPAREN, OR };
		try
		{
			parseOptionPrime();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	private void parseOptionPrime() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN, OR, SEMICOLON, RPAREN };
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
			case LPAREN:
				tryOption();
				break;
			case OR:
			case SEMICOLON:
			case RPAREN:
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	public void tryBase() 
	{
		int[] lsync = { };
		int[] rsync = { SEMICOLON, SYMBOL, LPAREN, OR, RPAREN};
		try
		{
			parseBase();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	
	private void parseBase() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN };
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
				match(SYMBOL);
				break;
			case LPAREN:
				match(LPAREN);
				tryExpr();
				match(RPAREN);
				tryOper();
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	public void tryOper() 
	{
		int[] lsync = { };
		int[] rsync = { SEMICOLON, SYMBOL, LPAREN, OR, RPAREN };
		try
		{
			parseOper();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
	}
	
	private void parseOper() throws SintaxException 
	{
		int[] expected = { STAR, MOD, HOOK, SYMBOL, LPAREN, SEMICOLON, OR, RPAREN };
		switch(nextToken.getKind()) 
		{
			case STAR:
				match(STAR);
				break;
			case MOD:
				match(MOD);
				break;
			case HOOK:
				match(HOOK);
				break;
			case SYMBOL:
			case LPAREN:
			case SEMICOLON:
			case OR:
			case RPAREN:
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
}
