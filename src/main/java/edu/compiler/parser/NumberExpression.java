package edu.compiler.parser;

public class NumberExpression extends Expression {
    public final int value;
    public NumberExpression(int value) {
        this.value=value;
    }
    public NumberExpression(String value){
        this.value=Integer.parseInt(value);
    }
    public double getValue(){
        return value;
    }


    @Override
    public String toString() {
        return Integer.toString(value);
    }

}
