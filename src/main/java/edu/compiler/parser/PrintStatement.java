package edu.compiler.parser;

public class PrintStatement extends Statement {
    public final Expression expression;
    public PrintStatement(Expression expression) {
        this.expression = expression;
    }
    @Override
    public String toString(){
        return "Print(" + expression + ")";
    }
}
