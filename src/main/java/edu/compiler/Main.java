package edu.compiler;

import edu.compiler.interpreter.Interpreter;
import edu.compiler.lexer.*;
import edu.compiler.parser.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;


public class Main {
    private static final boolean DEBUG = false;
    public static void main(String[] args) throws IOException {

        String code = Files.readString(Path.of("test.mylang"));

        //Display the input from test.mylang
        System.out.println("Input: ");
        System.out.println(code.trim());
        System.out.println();


        Lexer lexer = new Lexer(code);
        List<Token> tokens = lexer.tokenize();


        if(DEBUG) {
            System.out.println("========TOKEN STREAM=========");
            for (Token token : tokens) {
                System.out.println(token.getType() + " -> " + token.getValue() + "'");
            }
            System.out.println("=============================");
        }

        Parser parser = new Parser(tokens);
        List<Statement> statements = parser.parse();

        /*  //Display parsed AST
        System.out.println("Parsed AST: ");
        for(Statement stmt : statements) {
        System.out.println(stmt);
        }
        System.out.println();
        */

        System.out.println("Output: ");
        Interpreter interpreter = new Interpreter();
        interpreter.execute(statements);



    }
}
