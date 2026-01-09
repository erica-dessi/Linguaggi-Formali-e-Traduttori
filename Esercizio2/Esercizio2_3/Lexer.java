import java.io.*;
import java.util.*;
import classisupporto.*;


public class Lexer {

    public static int line = 1;
    private char peek = ' ';
    
    private void readch(BufferedReader br) {
        try {
            peek = (char) br.read();
        } catch (IOException exc) {
            peek = (char) -1; // ERROR
        }
    }

    public Token lexical_scan(BufferedReader br) {
        while (peek == ' ' || peek == '\t' || peek == '\n'  || peek == '\r') {
            if (peek == '\n') line++;
            readch(br);
        }
        
        switch (peek) {
            case '!':
                peek = ' ';
                return Token.not;

// ... gestire i casi di ( ) [ ] { } + - * / ; , ... //

            case '(':
                peek = ' ';
                return Token.lpt;

            case ')':
                peek = ' ';
                return Token.rpt;

            case '[':
                peek = ' ';
                return Token.lpq;

            case ']':
                peek = ' ';
                return Token.rpq;

            case '{':
                peek = ' ';
                return Token.lpg;

            case '}':
                peek = ' ';
                return Token.rpg;

            case '+':
                peek = ' ';
                return Token.plus;

            case '-':
                peek = ' ';
                return Token.minus;

            case '*':
                peek = ' ';
                return Token.mult;

            case '/':
                readch(br); 
                switch (peek) {
                    case '/': //commento
                        readch(br);
                        while(!(peek == '\n' || peek == '\r')){
                            readch(br); //leggo il prox carattere finchè non termina con a capo o EOF
                        } 

                        return lexical_scan(br);

                    case '*':
                        boolean commento = true; 
                        while (commento){
                            if (peek == '*') { //potrebbe essere la fine di un commento
                                readch(br);
                                if (peek == '/') //fine commento
                                    commento = false;
                            } else
                              readch(br); 

                            if (peek == (char) -1) {
                                commento = false;
                                System.err.println("Erroneous Comment" + peek );
                                return null;
                            }       
                              
                                        
                        } 
                    
                        peek = ' ';
                        return lexical_scan(br);

                    default:   // token diviso
                        return Token.div;

                }
            
            case ';':
                peek = ' ';
                return Token.semicolon;

            case ',':
                peek = ' ';
                return Token.comma;

	
            case '&':
                readch(br);
                if (peek == '&') {
                    peek = ' ';
                    return Word.and;
                } else {
                    System.err.println("Erroneous character"
                            + " after & : "  + peek );
                    return null;
                }

	// ... gestire i casi di || < > <= >= == <> ... //

            case '|':
                readch(br);
                if (peek == '|'){
                    peek = ' ';
                    return Word.or;
                } else {
                    System.err.println("Erroneous character"
                            + " after | : " + peek);
                    return null;
                }

            case '<':
                readch(br);
                if (peek == '='){
                    peek = ' ';
                    return Word.le;
                } else if (peek == '>') {
                    peek = ' ';
                    return Word.ne;
                } else {
                    peek = ' ';
                    return Word.lt;
                }
            
            case '>':
                readch(br);
                if (peek == '='){
                    peek = ' ';
                    return Word.ge;
                } else {
                    peek = ' ';
                    return Word.gt;
                }

            case '=':
                readch(br);
                if (peek == '='){
                    peek = ' ';
                    return Word.eq;
                }else {
                    System.err.println("Erroneous character"
                            + " after = : " + peek);
                    return null;
                }


            case (char)-1:
                return new Token(Tag.EOF);

            default:
                if (Character.isLetter(peek) || peek == '_') {
	// ... gestire il caso degli identificatori e delle parole chiave //
                    
                    boolean controlloID = false;
                    String s = "";
                    do {
                        if (Character.isLetter(peek) || Character.isDigit(peek)){
                            controlloID = true;
                        }
                        s = s + peek;
                        readch(br);
                    } while (Character.isLetter(peek) || Character.isDigit(peek) || peek == '_');

                    switch(s){
                        case "assign":
                            return Word.assign;
                        case "to":
                            return Word.to;
                        case "conditional":
                            return Word.conditional;
                        case "option":
                            return Word.option;
                        case "do":
                            return Word.dotok;
                        case "else":
                            return Word.elsetok;
                        case "while":
                            return Word.whiletok;
                        case "begin":
                            return Word.begin;
                        case "end":
                            return Word.end;
                        case "print":
                            return Word.print;
                        case "read":
                            return Word.read;
                        default:
                            if (!controlloID) {  //nuova definizione di identidicatori
                                System.err.println("Erroneous String");
                                return null;
                            } else {
                            return new Word(Tag.ID, s); 
                            }
                    }
                } else if (Character.isDigit(peek)) {
	// ... gestire il caso dei numeri ... //
                    String n = "";
                    do {
                        n = n + peek;
                        readch(br);
                    } while (Character.isDigit(peek));
                    return new classisupporto.NumberTok(Tag.NUM, n);

                } else {
                        System.err.println("Erroneous character: "
                                + peek );
                        return null;
                }
         }
    }
		
    public static void main(String[] args) {
        Lexer lex = new Lexer();
        String path = "Lexer.txt"; // il percorso del file da leggere
        try {
            BufferedReader br = new BufferedReader(new FileReader(path));
            Token tok;
            do {
                tok = lex.lexical_scan(br);
                System.out.println("Scan: " + tok);
            } while (tok.tag != Tag.EOF);
            br.close();
        } catch (IOException e) {e.printStackTrace();}    
    }

}