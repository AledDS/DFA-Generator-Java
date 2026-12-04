package trabajo.afd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.SerializationUtils;

import trabajo.ast.ConcatList;
import trabajo.ast.Expresion;
import trabajo.ast.Fichero;
import trabajo.ast.Operation;
import trabajo.ast.OptionList;
import trabajo.ast.Symbol;


public class Automata implements Serializable{

	private static final long serialVersionUID = 1L;
	List<Estado> conjunto_estados;
	List<Symbol> simbolos;
	Expresion expresionRegular;
	int indice;
	
	public Automata(Fichero f) {
		
		this.conjunto_estados = new ArrayList<>();
		this.expresionRegular = f.getExpr();
		this.indice = 0;
		this.simbolos = new ArrayList<>();
		
		analizarSimbolos(expresionRegular);
	}
	
	public List<Estado> getConjEstados(){
		return conjunto_estados;
	}
	
	private Estado yaExiste(Estado state) {
		for(Estado e : conjunto_estados) {		
			if(e.equals(state)) 
				return e;
		}
		return null;
	}
	
	private void analizarSimbolos(Expresion expr) {
		if(expr instanceof OptionList) {
			OptionList optList = (OptionList) expr;
			for(Expresion e : optList.list) 
				analizarSimbolos(e);
		}
		if(expr instanceof ConcatList) {
			ConcatList ctList = (ConcatList) expr;
			for(Expresion e : ctList.list) 
				analizarSimbolos(e);
		}
		if(expr instanceof Operation) {
			Operation oper = (Operation) expr;
			analizarSimbolos(oper.getOperand());
		}
		if(expr instanceof Symbol) {
			Symbol s = (Symbol) expr;
			if(!simbolos.contains(s)) simbolos.add(s);
		}	
	}
	
	public void crearAutomata() {
		ExpresionRegular expresionRegularInicial = new ExpresionRegular(expresionRegular);
		List<ExpresionRegular> listaInicial = expresionRegularInicial.introducirPunto();
		Estado estadoInicial = new Estado(indice, listaInicial);
		indice++;
		estadoInicial.corregirEstado();
		conjunto_estados.add(estadoInicial);
		nuevoEstado(estadoInicial);	
	}
	
	public void nuevoEstado(Estado estadoActual) {
		for(Symbol s : simbolos) {
			Estado estadoSiguiente = SerializationUtils.clone(estadoActual);
			boolean hayTransicion = estadoSiguiente.consumirSimbolo(s);			
			if(hayTransicion) {
				boolean resultado = estadoSiguiente.corregirEstado();	
				if(resultado) {
					Estado existente = yaExiste(estadoSiguiente);		
					if(existente != null) {
						estadoSiguiente = existente;
						Transicion trans = new Transicion(estadoActual, s, estadoSiguiente);
						estadoActual.conjunto_transiciones.add(trans);
					}else {
						Transicion trans = new Transicion(estadoActual, s, estadoSiguiente);
						estadoActual.conjunto_transiciones.add(trans);
						estadoSiguiente.id = indice;
						indice++;
						conjunto_estados.add(estadoSiguiente);
						nuevoEstado(estadoSiguiente);
					}				
				}
			}		
		}	
	}
}
