package trabajo.ast;

import java.io.File;
import java.io.IOException;

import trabajo.lexer.Token;
import trabajo.lexer.TokenConstants;
import trabajo.lexer.TrabajoLexer;
import trabajo.parser.SintaxException;


public class TrabajoHeaderParser implements TokenConstants{

	//----------------------------------------------------------------//
	//           Miembros privados dedicados al an�lisis              //
	//----------------------------------------------------------------//
	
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
	//              M�todos relacionados con el an�lisis              //
	//----------------------------------------------------------------//

	/**
	 * Constructor
	 * @throws IOException 
	 */
	public TrabajoHeaderParser(File fis) throws IOException 
	{
		this.lexer = new TrabajoLexer(fis);
		this.prevToken = null;
		this.nextToken = lexer.getNextToken();
	}
	
	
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
	private void catchError(Throwable ex)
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
	
	public Fichero parse(File file) throws IOException, SintaxException 
	{
		this.lexer = new TrabajoLexer(file);
		this.nextToken = lexer.getNextToken();
		Fichero f = tryFichero();
		if(nextToken.getKind() == EOF) return f;
		else return null;
	}

	//----------------------------------------------------------------//
	//     Métodos relacionados con el análisis de la gramática       //
	//----------------------------------------------------------------//
	
	/**
	 * Método que consume un token de la cadena de entrada
	 * @param kind Tipo de token a consumir
	 * @throws SintaxException Si el tipo no coincide con el token 
	 */
	private Token match(int kind) throws SintaxException 
	{
		if(nextToken.getKind() == kind) {
			prevToken = nextToken;
			nextToken = lexer.getNextToken();
			return prevToken;
		}
		else throw new SintaxException(nextToken,kind);
	}
	
	private Fichero tryFichero(){
		int[] lsync = { };
		int[] rsync = { EOF };
		Fichero f = new Fichero();
		try
		{
			f = parseFichero();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
		return f;
	}
	/**
	 * Analiza el símbolo <Fichero>
	 * @throws SintaxException
	 */
	private Fichero parseFichero() throws SintaxException 
	{
		int[] expected = { IDENTIFIER };
		Fichero f = new Fichero();
		switch(nextToken.getKind()) 
		{
			case IDENTIFIER:;
			f.id = match(IDENTIFIER).getLexeme();
			match(ASSIGN);
			f.expr = tryExpresion();
			match(SEMICOLON);
			break;
			default:
				throw new SintaxException(nextToken,expected);
		}
		return f;
	}
	
	private Expresion tryExpresion() {
		
		int[] lsync = { };
		int[] rsync = { SEMICOLON, RPAREN };
		Expresion exp = null;
		try
		{
			exp = parseExpresion();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
		return exp;
	}

	/**
	 * Analiza el símbolo <Expr>
	 * @throws SintaxException
	 */
	private Expresion parseExpresion() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN };
		Expresion exp;
		switch(nextToken.getKind()) 
		{
			case LPAREN:
			case SYMBOL:
				Expresion option = tryOption();
				exp = new OptionList(option);
				tryExprPrime((OptionList)exp);
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
		return exp;
	}
	
	private void tryExprPrime(OptionList OptList) {
		
		int[] lsync = { };
		int[] rsync = { SEMICOLON, RPAREN };
		
		try
		{
			parseExprPrime(OptList);
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
		
	}

	/**
	 * Analiza el símbolo <ExprPrime>
	 * @throws SintaxException
	 */
	private void parseExprPrime(OptionList optionList) throws SintaxException  
	{
		int[] expected = { OR, SEMICOLON, RPAREN };
		switch(nextToken.getKind()) 
		{
			case OR:
				match(OR);
				Expresion option = tryOption();
				optionList.addOption(option);
				tryExprPrime(optionList);
				break;
			case SEMICOLON:
			case RPAREN:
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	private ConcatList tryOption() {
			
			int[] lsync = { };
			int[] rsync = { OR, SEMICOLON, RPAREN };
			ConcatList concatList = null;
			try
			{
				concatList = parseOption();
			}
			catch(Exception ex)
			{
				catchError(ex);
				skipTo(lsync,rsync);
			}
			return concatList;
		}


	/**
	 * Analiza el símbolo <Option>
	 * @throws SintaxException
	 */
	private ConcatList parseOption() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN };
		ConcatList concatList;
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
			case LPAREN:
				Expresion base_S = tryBase();
				concatList = new ConcatList(base_S);
				tryOptionPrime(concatList);
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
		return concatList;
	}
	
	private void tryOptionPrime(ConcatList concatList) {
		
		int[] lsync = { };
		int[] rsync = { OR, SEMICOLON, RPAREN };

		try
		{
			parseOptionPrime(concatList);
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
		
	}
	
	/**
	 * Analiza el símbolo <OptionPrime>
	 * @throws SintaxException
	 */
	private void parseOptionPrime(ConcatList concatList) throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN, OR, SEMICOLON, RPAREN };
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
			case LPAREN:
				Expresion base = tryBase();
				concatList.concat(base);
				tryOptionPrime(concatList);
				break;
			case OR:
			case SEMICOLON:
			case RPAREN:
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
	}
	
	private Expresion tryBase() {
		
		int[] lsync = { };
		int[] rsync = { SYMBOL, LPAREN, OR, SEMICOLON, RPAREN };
		Expresion exp = null;
		try
		{
			exp = parseBase();
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
		return exp;
	}

	/**
	 * Analiza el símbolo <Base>
	 * @throws SintaxException
	 */
	private Expresion parseBase() throws SintaxException 
	{
		int[] expected = { SYMBOL, LPAREN };
		Expresion base = null;
		switch(nextToken.getKind()) 
		{
			case SYMBOL:
				base = new Symbol(match(SYMBOL).getLexeme().charAt(1));
				break;
			case LPAREN:
				match(LPAREN);
				Expresion expr = tryExpresion();
				match(RPAREN);
				base = tryOper(expr);
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
		return base;
	}

	private Operation tryOper(Expresion exp) {
		
		int[] lsync = { };
		int[] rsync = { SYMBOL, LPAREN, OR, SEMICOLON, RPAREN  };
		Operation oper = null;
		try
		{
			oper = parseOper(exp);
		}
		catch(Exception ex)
		{
			catchError(ex);
			skipTo(lsync,rsync);
		}
		return oper;
	}

	/**
	 * Analiza el símbolo <Oper>
	 * @throws SintaxException
	 */
	private Operation parseOper(Expresion exp) throws SintaxException 
	{
		int[] expected = { STAR, PLUS, HOOK, SYMBOL, LPAREN, OR, SEMICOLON,RPAREN  };
		Operation oper; 
		switch(nextToken.getKind()) 
		{
			case STAR:
				match(STAR);
				oper = new Operation(Operation.STAR, exp);
				break;
			case PLUS:
				match(PLUS);
				oper = new Operation(Operation.PLUS, exp);
				break;
			case HOOK:
				match(HOOK);
				oper = new Operation(Operation.HOOK, exp);
				break;
			case SYMBOL:
			case LPAREN:
			case OR:
			case SEMICOLON:
			case RPAREN:
				oper = (Operation) exp;
				break;
			default:
				throw new SintaxException(nextToken,expected);
		}
		return oper;
	}
	
	
}
