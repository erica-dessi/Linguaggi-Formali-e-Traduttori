import java.io.*;
import classisupporto.*;

/*
prog ::= statlist EOF
statlist ::= stat statlistp
statlistp ::= ; stat statlistp | epsilon
stat ::= assign expr to idlist
    | print [exprlist]
    | read [idlist]
    | while (bexpr) stat
    | conditional [optlist] end
    | conditional [optlist] else stat end
    | {statlist}
idlist ::= ID idlist
idilistp ::= , ID idlistp | epsilon //lista di id
optlist ::= optitem optlistp 
optlistp ::= optitem optlistp | epsilom
optitem ::= option (bexpr) do stat
bexpr ::= RELOP expr expr 
expr ::=
    | + (exprlist)
    | - (exprlist)
    | * (exprlist)
    | / (exprlist)
    | NUM
    | ID
exprlist ::= expr exprlistp
exprlistp ::= , expr exprlistp | epsilon*/ //lista di expr

public class Parser {
    private Lexer lex;
    private BufferedReader pbr;
    private Token look;

    public Parser(Lexer l, BufferedReader br) {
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

    public void prog() {
        switch (look.tag) {

            case Tag.ASSIGN:
            case Tag.PRINT:
            case Tag.READ:
            case Tag.WHILE:
            case Tag.COND:
            case '{':
                statlist();
                match(Tag.EOF);
	            break;

            default:
                error("Error in prog");
                
        }
    }

    private void statlist() {
        switch (look.tag) {
            case Tag.ASSIGN:
            case Tag.PRINT:
            case Tag.READ:
            case Tag.WHILE:
            case Tag.COND:
            case '{':
                stat();
                statlistp();
                break;

            default:
                error("Error in statlist");
        }
    }

    private void statlistp() {
        switch (look.tag) {
            case ';':
                match(';');
                stat();
                statlistp();
                break;

            case '}':
            case Tag.EOF:
                break;

            default:
                error("Error in statlistp");
        }
    }

    private void stat() {
        switch (look.tag) {
            case Tag.ASSIGN:
                match(Tag.ASSIGN);
                expr();
                match(Tag.TO);
                idlist();
                break;

            case Tag.PRINT:
                match(Tag.PRINT);
                match('[');
                exprlist();
                match(']');
                break;

            case Tag.READ:
                match(Tag.READ);
                match('[');
                idlist();
                match(']');
                break;

            case Tag.WHILE:
                match(Tag.WHILE);
                match('(');
                bexpr();
                match(')');
                stat();
                break;

            case Tag.COND:
                match(Tag.COND);
                match('[');
                optlist();
                match(']');
                statp();
                break;
        

            case '{':
                match('{');
                statlist();
                match('}');
                break;

            default:
                error("Error in stat");
        }
    }

    private void statp() {
        switch(look.tag) {
            case Tag.ELSE:
                match(Tag.ELSE);
                stat();
                match (Tag.END);
            break;

            case Tag.END:
                match(Tag.END);
             break;

            default:
                error("Error in statp");
        }
    }

    private void idlist() {
         switch(look.tag) {
            case Tag.ID:
                match(Tag.ID);
                idlistp();
                break;

            default:
                error("Error in idlist");
        }
    }

    private void idlistp() {
        switch(look.tag) {
            case ',':
                match (',');
                match(Tag.ID);
                idlistp();

            case ']':
            case '}':
            case ';':
            case Tag.END:
            case Tag.OPTION:
            case Tag.EOF:
                break;

            default:
                error("Error in idlistp");
        }
    }

    private void optlist () {
         switch(look.tag) {
            case Tag.OPTION:
                optitem();
                optlistp();
                break;
            
            default:
                error("Error in optlist");
        }
    }

    private void optlistp () {
         switch(look.tag) {
            case Tag.OPTION:
                optitem();
                optlistp();

            case ']':
                break;
            
            default:
                error("Error in optlistp");
        }
    }

    private void optitem (){ 
         switch(look.tag) {
            case Tag.OPTION:
                match(Tag.OPTION);
                match('(');
                bexpr();
                match(')');
                match(Tag.DO);
                stat();
                break;
            
            default:
                error("Error in optitem");
        }
    }

    private void bexpr (){ 
         switch(look.tag) {
            case Tag.RELOP: //comparazione
                match(Tag.RELOP);
                expr();
                expr();
                break;
            
            default:
                error("Error in bexpr");
        }
    }

    private void expr() {
        switch (look.tag) {
            case '+':
                match('+');
                match('(');
                exprlist();
                match(')');
                break;

            case '-':
                match('-');
                expr();
                expr();
                break;

            case '*':
                match('*');
                match('(');
                exprlist();
                match(')');
                break;

            case '/':
                match('/');
                expr();
                expr();
                break;

            case Tag.NUM:
                match(Tag.NUM);
                break;

            case Tag.ID:
                match(Tag.ID);
                break;

            default:
                error("Error in expr");
        }
    }

    private void exprlist () {
         switch(look.tag) {
            case '+':

            case '-':

            case '*':

            case '/':

            case Tag.NUM:

            case Tag.ID:
                expr();
                exprlistp();
                break;
            
            default:
                error("Error in exprlist");
        }
    }

    private void exprlistp () {
         switch(look.tag) {
            case ',':
                match(',');
                expr();
                exprlistp();

            case ')':
            case ']':
                break;
            
            default:
                error("Error in exprlistp");
        }
    }
		
    public static void main(String[] args) {
        Lexer lex = new Lexer();
        String path = "parser2.txt"; // il percorso del file da leggere
        try {
            BufferedReader br = new BufferedReader(new FileReader(path));
            Parser parser = new Parser(lex, br);
            parser.prog();
            System.out.println("Input OK");
            br.close();
        } catch (IOException e) {e.printStackTrace();}
    }
}