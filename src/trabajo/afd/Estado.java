package trabajo.afd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import trabajo.ast.Expresion;
import trabajo.ast.Operation;
import trabajo.ast.Symbol;


public class Estado implements Serializable{
	//Cada estado tiene un id, boolean que indica si es final, una lista de expresiones regulares y un conjunto de transiciones 
	private static final long serialVersionUID = 1L;
	int id;
	boolean esFinal;
	List<ExpresionRegular> expresiones_regulares;
	List<Transicion> conjunto_transiciones;
	
	
public Estado(int id, List<ExpresionRegular> expresiones_regulares) {
		this.id = id;
		this.esFinal = false;
		this.expresiones_regulares = expresiones_regulares;
		this.conjunto_transiciones = new ArrayList<>();
	}
	
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true; // Si las referencias son iguales
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false; // Si el objeto es null o no es de la misma clase
        }
        Estado est = (Estado) obj;
        if(expresiones_regulares.size() != est.expresiones_regulares.size()) {
			return false;
		}
        for(ExpresionRegular e : expresiones_regulares) {
        	if(!est.expresiones_regulares.contains(e)) {
        		return false;
        	}
        }
		return true;
    }
	
 	private void añadirExpresiones(List<ExpresionRegular> expresionesReguladas) {
 		//Añade expresiones reguladas si no estan en la lista
		for(ExpresionRegular e: expresionesReguladas) {
			if(!expresiones_regulares.contains(e)) 
				expresiones_regulares.add(e);
		}
	}
	
	public boolean corregirEstado() {
		
		//Expando cada una de las expresiones regulares que no tengan delante un simbolo
		//.(a)*(bc) -> (.a)*(bc), (a)*(.bc)
		
		for(int i = 0; i < expresiones_regulares.size(); i++) {
			ExpresionRegular expReg = expresiones_regulares.get(i);
			Expresion delante = expReg.p.delante();
			if(!(delante instanceof Symbol)) {
				añadirExpresiones(expReg.corregirPunto(delante));
			}	
		}
		//Elimino las expresiones que tengan delante una operacion o que esten al final pero no sean completas
		//(a)*.(bc)
		List<ExpresionRegular> eliminar = new ArrayList<>();
		for(ExpresionRegular e : expresiones_regulares) {
			Expresion delante = e.p.delante();
			if(delante instanceof Operation || (delante == null && !e.completa)) {
				eliminar.add(e);
			}	
		}
		expresiones_regulares.removeAll(eliminar);
		if(expresiones_regulares.isEmpty()) return false;
		
		//Si queda alguna expresion con el punto al final, el estado es final
		//(a)(bc). -> esFinal
		this.esFinal = false;
		for(ExpresionRegular e : expresiones_regulares) {
			if(e.completa) this.esFinal = true;
		}
		return true;
	}
	
	
	public boolean consumirSimbolo(Symbol simbolo) {
		//Elimino aquellas expresiones que no pueden transicionar
		//con el símbolo pasado por argumento.
		List<ExpresionRegular> eliminar = new ArrayList<>();
		for(ExpresionRegular e : expresiones_regulares) {
			Symbol delante = (Symbol) e.p.delante();
			if(delante == null || !delante.equals(simbolo)) 
				eliminar.add(e);
		}
		expresiones_regulares.removeAll(eliminar);
		if(expresiones_regulares.isEmpty()) return false;
		for(ExpresionRegular e : expresiones_regulares) 
			e.consumir();
		
		return true;
	}

}
