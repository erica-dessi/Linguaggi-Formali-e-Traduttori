import java.io.*;
import java.util.*;
import classisupporto.*;

public class Lexer {

    public static int line = 1; //line per tenere traccia su quale riga di 
                                //input stiamo analizzando
    private char peek = ' '; 
    
    private void readch(BufferedReader br) {
    //legge il flusso di simboli in input br,
        try {
            peek = (char) br.read(); //se c'è il prossimo carattere da leggere viene assegnato a peek
        } catch (IOException exc) {
            peek = (char) -1; // ERROR, altrimenti viene assegnato -1
        }
    }

    public Token lexical_scan(BufferedReader br) {
    //il metodo lexical scan ogni volta che viene chiamato restituisce un token    
        while (peek == ' ' || peek == '\t' || peek == '\n'  || peek == '\r') {
        //ciclo while per gestire lo spazio bianco o tabulazioni     
            if (peek == '\n') line++; //fine riga incrementiamo line
            readch(br); //leggo il prossimo simbolo, li ignoro
        }
        
        switch (peek) {
            case '!':
                peek = ' '; //dopo aver letto ! vogliamo leggere il prox simbolo
                            //con peek=' ' entro all'interno del while e dopo readch(br)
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
                peek = ' ';
                return Token.div;
            
            case ';':
                peek = ' ';
                return Token.semicolon;

            case ',':
                peek = ' ';
                return Token.comma;

	
            case '&':
                readch(br);//leggiamo un altro simbolo e verifichiamo che sia un'altra &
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


            case (char)-1: //raggiungiamo la fine dell'input
                return new Token(Tag.EOF); //end of file

            default: //se non appartiene a nessuno di questi casi entriamo di default 
                    //nel caso in cui peek è una lettera o un numero 
                if (Character.isLetter(peek)) {
                    
	// ... gestire il caso degli identificatori e delle parole chiave //
                    String s = "";
                    do {
                        s = s + peek;
                        readch(br);
                    } while (Character.isLetter(peek) || Character.isDigit(peek));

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
                            return new Word(Tag.ID, s); 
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
            //codice per leggere il flusso
            Token tok;
            do {
                tok = lex.lexical_scan(br);
                System.out.println("Scan: " + tok);
            } while (tok.tag != Tag.EOF);
            //ciclo do while che assegna al token tok il valore restituito dal lexical scan
            //fino a quando il token restituito non è End Of File
            br.close();
        } catch (IOException e) {e.printStackTrace();}    
    }

}