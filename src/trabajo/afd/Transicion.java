package trabajo.afd;

import java.io.Serializable;

import trabajo.ast.Symbol;

public class Transicion implements Serializable{
	private static final long serialVersionUID = 1L;
	Estado estadoActual;
	Symbol simbolo;
	Estado estadoSiguiente;
	
	
	public Transicion(Estado estadoActual, Symbol simbolo, Estado estadoSiguiente) {
		this.estadoActual = estadoActual;
		this.simbolo = simbolo;
		this.estadoSiguiente  = estadoSiguiente;
	}
	
	@Override
	public String toString() {
		String s = "";
		s += estadoActual.id + " -> " + simbolo + " -> " + estadoSiguiente.id;
		return s;
	}

}
