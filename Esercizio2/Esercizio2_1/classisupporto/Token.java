package classisupporto;

public class Token {
    public final int tag; //campo intero tag che corrisponde al nome del token

    public Token(int t) { //costruttore del token, prende un argomento cioè il 
						//nome del token assegnato a tag
		tag = t;  
	}
    
	public String toString() { //metodo tostring per stampare token su terminale
		return "<" + tag + ">";
	}
    
	public static final Token //token che non hanno attributo
	not = new Token('!'),
	lpt = new Token('('),
	rpt = new Token(')'),
	lpq = new Token('['),
	rpq = new Token(']'),
	lpg = new Token('{'),
	rpg = new Token('}'),
	plus = new Token('+'),
	minus = new Token('-'),
	mult = new Token('*'),
	div = new Token('/'),
	semicolon = new Token(';'),
	comma = new Token(',');
}