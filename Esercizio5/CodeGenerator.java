import java.util.LinkedList;
import java.io.*;

public class CodeGenerator {

    LinkedList <Instruction> instructions = new LinkedList <Instruction>();

    int label=0;

    public void emit(OpCode opCode) { 
    //emettiamo un'istruzione che ha OpCode come argomento
        instructions.add(new Instruction(opCode));
        //aggiungiamo alla fine del linkedList un nuovo oggetto della classe instruction
        //a cui passiamo OpCode
    }

    public void emit(OpCode opCode , int operand) {
        instructions.add(new Instruction(opCode, operand));
        //aggiungiamo una nuova istruzione a cui passiamo opcode, operand
    }

    public void emitLabel(int operand) {
        //creazione di una nuova etichetta
        emit(OpCode.label, operand);
        //creiamo una nuova etichetta, e passiamo operand che corrisponde 
        //al numero dell'etichetta L1/27..
    }

    public int newLabel() { //creiamo una nuova etichetta
        return label++;
    }

    public void toJasmin() throws IOException{
    //crea il file .j
        PrintWriter out = new PrintWriter(new FileWriter("Output.j")); //scriviamo sul file .j
        String temp = ""; 
        temp = temp + header; 
        while(instructions.size() > 0){
            Instruction tmp = instructions.remove();
            temp = temp + tmp.toJasmin();
        }
        temp = temp + footer;
        out.println(temp);
        out.flush();
        out.close();
    }

    private static final String header = ".class public Output \n"
        + ".super java/lang/Object\n"
        + "\n"
        + ".method public <init>()V\n"
        + " aload_0\n"
        + " invokenonvirtual java/lang/Object/<init>()V\n"
        + " return\n"
        + ".end method\n"
        + "\n"
        + ".method public static print(I)V\n"
        + " .limit stack 2\n"
        + " getstatic java/lang/System/out Ljava/io/PrintStream;\n"
        + " iload_0 \n"
        + " invokestatic java/lang/Integer/toString(I)Ljava/lang/String;\n"
        + " invokevirtual java/io/PrintStream/println(Ljava/lang/String;)V\n"
        + " return\n"
        + ".end method\n"
        + "\n"
        + ".method public static read()I\n"        
        + " .limit stack 3\n"        
        + " new java/util/Scanner\n"        
        + " dup\n"        
        + " getstatic java/lang/System/in Ljava/io/InputStream;\n"        
        + " invokespecial java/util/Scanner/<init>(Ljava/io/InputStream;)V\n"        
        + " invokevirtual java/util/Scanner/next()Ljava/lang/String;\n"        
        + " invokestatic java/lang/Integer.parseInt(Ljava/lang/String;)I\n"        
        + " ireturn\n"        
        + ".end method\n"
        + "\n"
        + ".method public static run()V\n"
        + " .limit stack 1024\n"
        + " .limit locals 256\n";

    private static final String footer = " return\n"
        + ".end method\n"
        + "\n"
        + ".method public static main([Ljava/lang/String;)V\n"
        + " invokestatic Output/run()V\n"
        + " return\n"
        + ".end method\n";
}