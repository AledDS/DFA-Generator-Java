package trabajo.afd;

import trabajo.ast.ConcatList;
import trabajo.ast.Expresion;

public class Punto extends Expresion{ 
	// Cada punto guarda a la concatList a la que hace referencia
	// ab.cd -> El punto guarda cd


	private static final long serialVersionUID = 1L;
    ConcatList concatList;
	
	public Punto(ConcatList cL) {
		this.concatList = cL;
	}
	
	public Expresion delante() {
		int posPunto = concatList.list.indexOf(this);
		if(posPunto + 1 >= concatList.list.size()) return null;
		return concatList.list.get(posPunto + 1);
	}
	
	@Override
	public String toString() {
		return ".";
	}
	
}
