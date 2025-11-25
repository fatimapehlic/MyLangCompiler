package edu.compiler.parser;

public class LetStatement extends Statement {
    public final String name;
    public final Expression value;

    public LetStatement(String name, Expression value) {
        this.name = name;
        this.value = value;
    }
    @Override
    public String toString(){
        return "Let(" + name + "=" + value + ")";
    }


}
