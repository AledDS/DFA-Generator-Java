package trabajo.afd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.SerializationUtils;

import trabajo.ast.ConcatList;
import trabajo.ast.Expresion;
import trabajo.ast.Operation;
import trabajo.ast.OptionList;
import trabajo.ast.Symbol;


public class ExpresionRegular implements Serializable{

	private static final long serialVersionUID = 1L;
	Expresion raiz;
	Punto p;
	boolean completa;
	
	public ExpresionRegular(Expresion expr) {
		this.raiz = expr;
		this.completa = false;
	}
	
	public ExpresionRegular(Expresion expr, Punto p) {
		this.raiz = expr;
		this.p = p;
		this.completa = false;
	}
	
	
	public String toString() {
		return raiz.toString();
	}
	
	private ConcatList buscarConcatListConOper(Expresion expresion, Operation operacion) {
		//Busca la concatList de la operacion que le pasas
		
		if(expresion instanceof OptionList) { //Si es una lista de opciones ejecuta este metodo por cada opcion
			OptionList optList = (OptionList) expresion;
			for(Expresion e : optList.list) {
				ConcatList resultado = buscarConcatListConOper(e, operacion);
				if(resultado != null) 
					return resultado;
			}
		}
		if(expresion instanceof ConcatList) {
			ConcatList concatList = (ConcatList) expresion;
			for(Expresion e : concatList.list) {
				if(e instanceof Operation) {
					Operation oper2 = (Operation) e;
					if(oper2.equals(operacion)) 
						return concatList;
				}
			}
		}
		return null;
	}

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true; // Si las referencias son iguales
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false; // Si el objeto es null o no es de la misma clase
        }
        ExpresionRegular expresionRegular = (ExpresionRegular) obj;

        return this.toString().equals(expresionRegular.toString());
    }
	
	public Expresion delantePunto() {
		return p.delante();
	}
	
	public List<ExpresionRegular> introducirPunto(){
		//Devuelve una serie de expresiones regulares resultantes de introducir un punto a la expresion regular
		//.(a|b|c) -> (.a|b|c), (a|.b|c), (a|b|.c)
		
		
		List<ExpresionRegular> expresionesRegulares = new ArrayList<>();//Array vacio donde introducire las expresiones resultantes
		OptionList optionList = (OptionList) raiz;//Paso la expresion regular a una lista de opciones
		
		//Dependiendo del numero de opciones generare una serie de expresiones regulares
		List<Expresion> lista_clones_raiz = new ArrayList<>();
		for(int i = 0; i < optionList.list.size(); i++) {
			lista_clones_raiz.add(SerializationUtils.clone(raiz));
		}
		
		for(int i = 0; i < optionList.list.size(); i++) {//Creo cada expresion regular con el punto al comienzo
			OptionList oL = (OptionList) lista_clones_raiz.get(i);
			ConcatList cL = (ConcatList) oL.list.get(i);
			p = new Punto(cL);//Creo un punto asociado a la concatList de la expresion
			cL.introducirAlComienzo(p);//Lo introduzco en la primera posicion de la concatList
			expresionesRegulares.add(new ExpresionRegular(oL, p));
		}
		
		return expresionesRegulares;
	}
	
	public List<ExpresionRegular> meterPtoEnOper(Operation oper){
		//Devuelvo las expresiones resultantes del punto delante de una operacion
		List<ExpresionRegular> expresionesCorregidas = new ArrayList<>();
		
		switch(oper.getOperator()) {
		case 1: //STAR
		case 3: //HOOK
			//.(a|bc)*?
			
		    //Primero la expresion con el punto detras (a|bc)*?.
			ConcatList concatListPunto = p.concatList;//Obtenemos (a|bc)
			//Guardo las posiciones de la operacion y el punto para intercambiarlos
			int posOper = concatListPunto.list.indexOf(oper);
			int posPunto = concatListPunto.list.indexOf(this.p);
	
			ExpresionRegular exprAux = SerializationUtils.clone(this);
			
			concatListPunto = exprAux.p.concatList;
			Expresion tmp1 = exprAux.p;
			concatListPunto.list.set(posPunto, oper);
			concatListPunto.list.set(posOper, tmp1);
			
			expresionesCorregidas.add(exprAux);
			
			//Por cada opcion, coloco un punto delante (.a|bc)*?, (a|.bc)*?
			OptionList optionListStarHook = SerializationUtils.clone((OptionList) oper.getOperand());
			//Indico el operador de todas las opciones de la lista
			for(Expresion option : optionListStarHook.list) {
				ConcatList concatList = (ConcatList) option;
				concatList.oper = oper;
			}
			
			//Creo las expresiones regulares e introduzco el punto
			ExpresionRegular auxStarHook = new ExpresionRegular(optionListStarHook);
			expresionesCorregidas.addAll(auxStarHook.introducirPunto());		
			return expresionesCorregidas;
		case 2: //PLUS
			//Indico que todos los concatList de la operación están en una operación.
			OptionList optListOperPlus = SerializationUtils.clone((OptionList) oper.getOperand());
			for(Expresion optMember : optListOperPlus.list) {
				ConcatList ctList = (ConcatList) optMember;
				ctList.oper = oper;
			}
			
			//Creo una nueva expresión regular a la que le introduzco el punto
			ExpresionRegular auxPlus = new ExpresionRegular(optListOperPlus);
			expresionesCorregidas.addAll(auxPlus.introducirPunto());		
			return expresionesCorregidas;
		}
		return null;		
	}
	
	public List<ExpresionRegular> sacarPtoDeOper(){
		//Devuelvo las expresiones resultantes del punto fuera de una operacion
		List<ExpresionRegular> expresionesCorregidas = new ArrayList<>();
		
		Operation oper = p.concatList.oper;
		ConcatList cL_oper = oper.cL;
		ExpresionRegular expReg_oper = oper.expresionRegular;
		
		switch(oper.getOperator()) {
		case 1: //STAR
		case 2: //PLUS
			//(a|bc)*+.(d) -> (.a|bc)*+d, (a|.bc)*+d, 
			ExpresionRegular detrasOper = SerializationUtils.clone(expReg_oper);
			cL_oper = detrasOper.buscarConcatListConOper(detrasOper.raiz, oper);
			//Busco la concatList de la operacion
			
			detrasOper.p = new Punto(cL_oper);
			//Llamo al metodo que introduce el punto detras de la operacion
			cL_oper.introducirTrasOper(oper, detrasOper.p);
			
			expresionesCorregidas.add(detrasOper);
			
			//(a|bc)*+.(d) -> (a|bc)*+(.d)
			ExpresionRegular delanteOper =  SerializationUtils.clone(expReg_oper);
			cL_oper = delanteOper.buscarConcatListConOper(delanteOper.raiz, oper);
			//Busco la concatList de la operacion
			
			delanteOper.p = new Punto(cL_oper);
			//Llamo al metodo que introduce el punto antes de la operacion
			cL_oper.introducirAntesOper(oper, delanteOper.p);
			
			expresionesCorregidas.add(delanteOper);
			return expresionesCorregidas;		
			
		case 3: //HOOK
			//(a|bc)?.(d) -> (a|bc)?(.d)
			ExpresionRegular detrasOperHook = SerializationUtils.clone(expReg_oper);
			cL_oper = detrasOperHook.buscarConcatListConOper(detrasOperHook.raiz, oper);
			//Busco la concatList de la operacion
			
			detrasOperHook.p = new Punto(cL_oper);
			//Llamo al metodo que introduce el punto detras de la operacion
			cL_oper.introducirTrasOper(oper, detrasOperHook.p);
			
			expresionesCorregidas.add(detrasOperHook);
			return expresionesCorregidas;
		}
		return null;
	}
	
	public List<ExpresionRegular> corregirPunto(Expresion delante){
		
		List<ExpresionRegular> expresionesCorregidas = new ArrayList<>();
		if(delante instanceof Operation) { //Si delante del punto hay una operacion
			Operation oper = (Operation) delante;
			ExpresionRegular expresionOper = SerializationUtils.clone(this);
			
			ConcatList concatListPunto = expresionOper.p.concatList; //Obtengo la concatList asociada al punto
			concatListPunto.list.remove(expresionOper.p);//Elimino el punto de la concatList
			
			oper.expresionRegular = expresionOper;
			oper.cL = buscarConcatListConOper(expresionOper.raiz, oper);
			expresionesCorregidas.addAll(meterPtoEnOper(oper));//Llamo al metodo meter punto en la operacion
		}
		if(delante == null) {
			if(p.concatList.oper != null) {
				//Si estoy al final pero hay un operador, llamo al metodo sacar punto de la operacion
				expresionesCorregidas.addAll(sacarPtoDeOper());
			}else {
				//Si no hay operador, estoy al final y es completa
				completa = true;
			}
		}
		return expresionesCorregidas;
	}
	
	public void consumir() {//Consumo el simbolo y adelanto el punto
		//(.abc) -> (a.bc)
		Symbol delante = (Symbol) p.delante();
		ConcatList cLPunto = (ConcatList) p.concatList;
		//Obtenemos el concatList asociado al punto -> (abc)
		//Guardamos los indices para intercambiar las posiciones
		int posSimbolo = cLPunto.list.indexOf(delante);
		int posPunto = cLPunto.list.indexOf(p);
		
		Expresion tmp1 = p;
		cLPunto.list.set(posPunto, delante);
		cLPunto.list.set(posSimbolo, tmp1);//Intercambio posiciones
		
	}
}
