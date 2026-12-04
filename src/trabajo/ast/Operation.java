package trabajo.ast;

import trabajo.afd.ExpresionRegular;

public class Operation extends Expresion{
	// Clase que describe una operación de clausura “ ( a )* ”,
	// clausura positiva “ ( a )+ ”, o una opcionalidad “ ( a )? ”
	final long serialVersionUID = 1L;
	/**
	 * Operador: STAR
	 */
	public static final int STAR = 1;

	/**
	 * Operador: PLUS
	 */
	public static final int PLUS = 2;

	/**
	 * Operador: HOOK
	 */
	public static final int HOOK = 3;
	/**
	 * C�digo del operador
	 */
	 
	private int operator;
	private Expresion operand;
	public ExpresionRegular expresionRegular; //Expresion regular donde se encuentra esta operación.
	public ConcatList cL; //ConcatList donde se encuentra esta operación.
	
	
	public Operation(int op, Expresion exp) {
		this.operator = op;
		this.operand = exp;
	}

	public int getOperator() {
		return operator;
	}

	public Expresion getOperand() {
		return operand;
	}
	
	@Override
	 public String toString() {		 
		 String s = "( ";
		 s += operand.toString() + " )";
		 switch(operator) {
		 case 1: s += "*";
		 	break;
		 case 2: s += "+";
		 	break;
		 case 3: s += "?";
		 	break;
		 }
		 return s;
	 }
		
	
	public boolean equals(Object obj) {
		 if (this == obj) {
		     return true; // Si las referencias son iguales
		 }
		 if (obj == null || getClass() != obj.getClass()) {
		     return false; // Si el objeto es null o no es de la misma clase
		 }
		 Operation oper = (Operation) obj;
		 String s1 = oper.toString();
		 String s2 = this.toString();
		 return s1.equals(s2);
	}
	
	

}
