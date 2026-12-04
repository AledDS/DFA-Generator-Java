package trabajo.ast;

import java.util.ArrayList;
import java.util.List;


public class ConcatList extends Expresion{// Clase que describe una concatenación de expresiones “ a b c ”
	final long serialVersionUID = 1L;
	public List<Expresion> list;
	public Operation oper;
	
	public ConcatList(Expresion exp) {
		this.list = new ArrayList<>();
		this.list.add(exp);
	}
	
	public void concat(Expresion exp) {
		this.list.add(exp);
	}
	
	public void introducirAlComienzo(Expresion expr) {
		list.add(0, expr);	
	}
	
	public void introducirTrasOper(Operation oper, Expresion expr) {
		int posOper = list.indexOf(oper);
		if(posOper++ >= list.size()) list.add(expr);
		else list.add(posOper++, expr);	
	}
	
	public void introducirAntesOper(Operation oper, Expresion expr) {
		int posOper = list.indexOf(oper);
		list.add(posOper, expr);	
	}
	
	@Override
	public String toString(){
		String s = "";
		for(Expresion expr : list) {
			s += expr.toString() + " ";
		}
		return s;
	}

}
