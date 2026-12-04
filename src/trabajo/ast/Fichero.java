package trabajo.ast;

public class Fichero {
	public String id;
	public Expresion expr;
	
	public Fichero() {
		
	}
	
	public Fichero(String id, Expresion expr) {
		this.id = id;
		this.expr = expr;
	}
	
	public boolean valido() {
		return(id != null || expr != null);
	}

	public String getId() {
		return id;
	}

	public Expresion getExpr() {
		return expr;
	}

}
