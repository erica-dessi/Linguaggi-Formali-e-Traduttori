import java.io.*; 
import classisupporto.*;

public class Valutatore {
    private Lexer lex;
    private BufferedReader pbr;
    private Token look;

    public Valutatore(Lexer l, BufferedReader br) { 
	lex = l; 
	pbr = br;
	move(); 
    }
   
    void move() { 
	 look = lex.lexical_scan(pbr);
        System.out.println("token = " + look);
    }

    void error(String s) { 
	throw new Error("near line " + lex.line + ": " + s);
    }

    void match(int t) {
		if (look.tag == t) {
	    if (look.tag != Tag.EOF) move();
	} else error("syntax error");
    }

    public void start() { 
    int expr_val;
	switch(look.tag){
            case '(': //terminale
            case Tag.NUM:
                expr_val = expr();  //inizio la parsificazione top-down a discesa ricorsiva */
                match(Tag.EOF);
                System.out.println(expr_val);   //stampo il risultato della valuzione
                break;
            
            default:
                error("Error in start");

        }
    }

    private int expr() { 
	int term_val, exprp_val = 0;
    switch(look.tag) {
        case '(':
        case Tag.NUM:
            term_val = term();    
            exprp_val = exprp(term_val);
            break;
        
        default:
            error("Error in expr");
    } 
	    return exprp_val; //sintetizzato
    }

    private int exprp(int exprp_i) { //ereditato
	int term_val, exprp_val = 0;
	    switch (look.tag) {
	        case '+':
                match('+');
                term_val = term();
                exprp_val = exprp(exprp_i + term_val);
                break;
            
                case '-':
                match('-');
                term_val = term();
                exprp_val = exprp(exprp_i - term_val);
                break;

            case ')':
            case Tag.EOF:
                exprp_val = exprp_i;  //si applica il valore di ritorno del metodo diventa uguale a quello passato come parametro del metodo stesso
                break;

            default:
                error("Error in exprp");
        }
        return exprp_val; //sintetizzato
    }

    private int term() { 
	int fact_val, termp_val = 0;
        switch (look.tag) {

            case '(':
            case Tag.NUM:
                fact_val = fact();
                termp_val = termp(fact_val);
                break;

            default:
                error("Error in term");
        }
        return termp_val; //sint
    }
    
    private int termp(int termp_i) { //ered
	int fact_val, termp_val = 0;
        switch (look.tag) {

            case '*':
                match('*');
                fact_val = fact();
                termp_val = termp(termp_i * fact_val);
                break;

            case '/':
                match('/');
                fact_val = fact();
                termp_val = termp(termp_i / fact_val);
                ;
                break;

            case '+':
            case '-':
            case ')':
            case Tag.EOF:
                termp_val = termp_i;
                break;

            default:
                error("Error in termp");
        }
        return termp_val;//sint
    }
    
    private int fact() { 
	int fact_val = 0;
        switch (look.tag) {

            case '(':
                match('(');
                fact_val = expr();
                match(')');
                break;

            case Tag.NUM:
                fact_val = Integer.parseInt(((classisupporto.NumberTok) look).lexeme);
                //converto il numero contenuto nella stringa in un intero
                match(Tag.NUM);
                break;

            default:
                error("Error in fact");
        }
        return fact_val; //sint
    }

    public static void main(String[] args) {
        Lexer lex = new Lexer();
        String path = "valutatore.txt"; // il percorso del file da leggere
        try {
            BufferedReader br = new BufferedReader(new FileReader(path));
            Valutatore valutatore = new Valutatore(lex, br);
            valutatore.start();
            br.close();
        } catch (IOException e) {e.printStackTrace();}
    }
}