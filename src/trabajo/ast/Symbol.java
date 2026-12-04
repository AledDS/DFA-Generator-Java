package trabajo.ast;

public class Symbol extends Expresion{
	private char symbol;
	
	public Symbol(char s) {
		this.symbol = s;
	}
	
	public char getSymbol() {
		return symbol;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        
        Symbol aux = (Symbol) obj;
        
        if(symbol != aux.getSymbol()) return false;
        return true;
	}
	
	@Override
	public String toString() {
		
		String s = "";
		s += "'"+symbol+"'";
		return s;
		
	}

}
