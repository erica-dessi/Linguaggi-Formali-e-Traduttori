import java.io.*;
import classisupporto.*;

public class Translator {
    private Lexer lex;
    private BufferedReader pbr;
    private Token look;
    
    SymbolTable st = new SymbolTable();
    CodeGenerator code = new CodeGenerator();
    int count=0;

    public Translator(Lexer l, BufferedReader br) {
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
                int lnext_prog = code.newLabel();
                statlist(lnext_prog);
                code.emitLabel(lnext_prog);
                match(Tag.EOF);
                try {
                    code.toJasmin();
                } catch (java.io.IOException e) {
                    System.out.println("IO error\n");
                }
                break;
            default:
                error("prog error");

        }
    }

    private void statlist(int lnext_prog) {
        switch (look.tag) {
            case Tag.ASSIGN:
            case Tag.PRINT:
            case Tag.READ:
            case Tag.WHILE:
            case Tag.COND:
            case '{':
                int lnext_stat = code.newLabel(); 
                stat(lnext_stat);
                code.emitLabel(lnext_stat);
                statlistp();
                code.emit(OpCode.GOto,lnext_prog);
                break;

        default:
                error("Error in statlist");
        }
    }

    private void statlistp() {
        switch (look.tag) {
            case ';':
                match(';');
                int lnext_stat = code.newLabel(); 
                stat(lnext_stat);
                code.emitLabel(lnext_stat);
                statlistp();
                break;

            case '}':
            case Tag.EOF:
                break;
            default:
                error("Error in statlistp");
        }
    }

    public void stat(int lnext_stat) {
        switch(look.tag) {
            case Tag.ASSIGN:
                match(Tag.ASSIGN);
                expr();
                match(Tag.TO);
	            idlist(OpCode.istore);
                code.emit(OpCode.GOto,lnext_stat);
                break;

            case Tag.PRINT:
                match(Tag.PRINT);
                match('[');
                exprlist(OpCode.invokestatic);
                match(']');
                code.emit(OpCode.GOto,lnext_stat);
                break;

            case Tag.READ:
                match(Tag.READ);
                match('[');
	            idlist(OpCode.invokestatic);
                match(']');
                code.emit(OpCode.GOto,lnext_stat);
                break;
	
            case Tag.WHILE: 
                match(Tag.WHILE);
                match('(');
                int while_start = code.newLabel(); 
                int while_in = code.newLabel();
                code.emitLabel(while_start); 
                bexpr(while_in, lnext_stat); 
                match(')');
                code.emitLabel(while_in);
                stat(while_start); 
                break;

            case Tag.COND:
                match(Tag.COND);
                int lnext_false = code.newLabel();
                match('[');
                optlist(lnext_stat, lnext_false);
                match(']');
                code.emitLabel(lnext_false); 
                statp(lnext_stat); 
                code.emit(OpCode.GOto,lnext_stat); 
                break;

            case '{':
                match('{');
                statlist(lnext_stat);
                match('}');
                break;

            default:
                error("Error in stat");
        }
     }

    private void statp(int lnext_stat) {
        switch(look.tag) {
            case Tag.ELSE:
                match(Tag.ELSE);
                stat(lnext_stat);
                match (Tag.END);
            break;
            case Tag.END:
                match(Tag.END);
             break;
            default:
                error("Error in statp");
        }
    }


    private void idlist(OpCode op) {
        switch(look.tag) {
	    case Tag.ID:
        	int id_addr = st.lookupAddress(((Word)look).lexeme);
                if (id_addr==-1) {
                    id_addr = count;
                    st.insert(((Word)look).lexeme,count++);
                }
                match(Tag.ID);
                if (op == OpCode.invokestatic){ //se lo passo tramite read
                    code.emit(OpCode.invokestatic,0); 
                    code.emit(OpCode.istore, id_addr);
                }else { //lo passo tramite assign
                    code.emit(OpCode.istore, id_addr);
                }
                idlistp(op, id_addr);
                
                break;

            default:
                error("Error in idlist");
    	}
    }

    private void idlistp(OpCode op, int id_addr) {
        switch(look.tag) {
            case ',':
                match (',');
                int id_add = st.lookupAddress(((Word)look).lexeme);
                if (look.tag == Tag.ID){
                    if (id_add==-1) {
                        id_add = count;
                        st.insert(((Word)look).lexeme,count++);
                    }
                    match(Tag.ID);
                    if (op == OpCode.invokestatic){
                    code.emit(OpCode.invokestatic,0);
                    code.emit(OpCode.istore, id_add);
                    }else {
                        code.emit(OpCode.iload, id_addr);
                        code.emit(OpCode.istore, id_add);
                    }
                    idlistp(op, id_add);
                }
                break;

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
    
    private void optlist (int lnext_stat, int lnext_false) {
         switch(look.tag) {
            case Tag.OPTION:
                int lnext_opt = code.newLabel();
                optitem(lnext_stat, lnext_opt); 
                code.emitLabel(lnext_opt);
                optlistp(lnext_stat, lnext_false);
                break;
            
            default:
                error("Error in optlist");
        }
    }

    private void optlistp (int lnext_stat, int lnext_false) {
         switch(look.tag) {
            case Tag.OPTION:
                int lnext_opt = code.newLabel();
                optitem(lnext_stat, lnext_opt); 
                code.emitLabel(lnext_opt);
                optlistp(lnext_stat, lnext_false);
                break;
            case ']':
                break;
            
            default:
                error("Error in optlistp");
        }
    }

    private void optitem (int lnext_stat, int lnext_opt){ 
         switch(look.tag) {
            case Tag.OPTION:
                match(Tag.OPTION);
                match('(');
                int opt_true = code.newLabel();
                bexpr(opt_true, lnext_opt);
                match(')');
                code.emitLabel(opt_true);
                match(Tag.DO);
                stat(lnext_stat);
                break;
            
            default:
                error("Error in optitem");
        }
    }
    
    private void bexpr(int lnext_iftrue, int lnext_iffalse) {
        if (look.tag == Tag.RELOP) {
            switch (look.tag) {
                case Tag.RELOP:
                    String relop = ((Word) look).lexeme;
                    match(Tag.RELOP);
                    expr();
                    expr();
                    switch (relop) {
                        case ">":
                            code.emit(OpCode.if_icmpgt, lnext_iftrue);
                            break;
                        case "<":
                            code.emit(OpCode.if_icmplt, lnext_iftrue);
                            break;
                        case "==":
                            code.emit(OpCode.if_icmpeq, lnext_iftrue);
                            break;
                        case ">=":
                            code.emit(OpCode.if_icmpge, lnext_iftrue);
                            break;
                        case "<=":
                            code.emit(OpCode.if_icmple, lnext_iftrue);
                            break;
                        case "<>":
                            code.emit(OpCode.if_icmpne, lnext_iftrue);
                            break;
                    }
                    break;
            }
            code.emit(OpCode.GOto, lnext_iffalse);
        }else{
            error("Error in bexpr");
        }
    }

    private void expr( ) {
        switch(look.tag) {
            case '+':
                match('+');
                match('(');
                exprlist(OpCode.iadd);
                match(')');
                break;
            case '-':
                match('-');
                expr();
                expr();
                code.emit(OpCode.isub);
                break;
            case '*':
                match('*');
                match('(');
                exprlist(OpCode.imul);
                match(')');
                break;
            case '/':
                match('/');
                expr();
                expr();
                code.emit(OpCode.idiv);
                break;
            case Tag.NUM:
                code.emit(OpCode.ldc, Integer.parseInt(((NumberTok) look).lexeme));
                match(Tag.NUM);
                break;

            case Tag.ID:
                int id_addr = st.lookupAddress(((Word)look).lexeme);
                if (id_addr==-1) {
                    error("Identifier used but never created: " + look);
                }
                code.emit(OpCode.iload, id_addr);
                match(Tag.ID);
                break;

            default:
                error("Error in expr");
        }
    }

    private void exprlist (OpCode op) {
         switch(look.tag) {
            case '+':
            case '-':
            case '*':
            case '/':
            case Tag.NUM:
            case Tag.ID:
                expr();
                if (op == OpCode.invokestatic){
                    code.emit(OpCode.invokestatic,1);
                }
                exprlistp(op);
                break;
            
            default:
                error("Error in exprlist");
        }
    }
    
    private void exprlistp (OpCode op) {
         switch(look.tag) {
            case ',':
                match(',');
                expr();
                if (op == OpCode.invokestatic){ //se lo passo tramite print
                    code.emit(OpCode.invokestatic,1);
                } else {
                    code.emit(op); //iadd, i mul
                }
                exprlistp(op);
            case ')':
            case ']':
                break;
            
            default:
                error("Error in exprlistp");
        }
    }

    public static void main(String[] args) {
            Lexer lex = new Lexer();
            String path = "translator.lft"; 
            try {
                BufferedReader br = new BufferedReader(new FileReader(path));
                Translator translator = new Translator(lex, br);
                translator.prog();
                System.out.println("File Tradotto Correttamente.");
                br.close();
            } catch (IOException e) {e.printStackTrace();}
        }
    }