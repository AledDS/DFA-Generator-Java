package trabajo.ast;

import java.util.ArrayList;
import java.util.List;


public class OptionList extends Expresion{ // Clase que describe una lista de opciones "a | b | c"
	public List<Expresion> list;
	final long serialVersionUID = 1L;
	
	public OptionList(Expresion exp) {
		this.list = new ArrayList<>();
		this.list.add(exp);
	}
	
	public void addOption(Expresion exp) {
		this.list.add(exp);
	}
	
	public void introducirAlComienzo(Expresion expr) {
		for(Expresion optionMember : list) {
			ConcatList cL = (ConcatList) optionMember;
			cL.introducirAlComienzo(expr);
		}
	}
	
	@Override
	public String toString(){
		
		String s = "";
		if(list.size() == 1) {
			s += list.get(0).toString();
		}else {
			for(int i = 0; i < list.size()-1;i++) {
				s += list.get(i).toString() + " | ";
			}
			s += list.get(list.size()-1);
		}
		
		return s;
	}
}
