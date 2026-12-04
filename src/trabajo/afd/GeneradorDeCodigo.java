package trabajo.afd;

import java.util.List;

public class GeneradorDeCodigo {

	String idFichero;
	List<Estado> conjunto_estados;
	
	public GeneradorDeCodigo(String idFichero, List<Estado> conjunto_estados) {
		this.idFichero = idFichero;
		this.conjunto_estados = conjunto_estados;
	}
	
	public String generar() {
		
		String s = "";
		
		s += "public class " + idFichero + "{\n";
		s += "\n";
		s += "public int transition(int state, char symbol) {\n";
		s += "switch(state) {\n";
		for(int i = 0 ; i < conjunto_estados.size(); i++) {
			s += "case " + i + ":\n";
			List<Transicion> conj_transiciones = conjunto_estados.get(i).conjunto_transiciones;
			for(int j = 0; j < conj_transiciones.size(); j++) {
				s += " if(symbol == " + conj_transiciones.get(j).simbolo + ") return " + conj_transiciones.get(j).estadoSiguiente.id + ";\n";
			}
			s += "return -1;\n";
		}
		s += "default: \n";
		s += "return -1;\n";
		s += "}\n";
		s += "}\n\n\n";
		
		s += "public boolean isFinal(int state) {\n";
		s += "switch(state) {\n";
		for(int i = 0 ; i < conjunto_estados.size(); i++) {
			s += "case " + i + ": ";
			s += "return " + conjunto_estados.get(i).esFinal + ";\n";
		}
		s += "default: return false\n";
		s += "}\n";
		s += "}\n\n\n";
		s += "}\n}";
		return s;
		
	}
	
}
