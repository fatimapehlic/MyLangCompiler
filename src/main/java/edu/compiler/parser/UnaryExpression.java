package edu.compiler.parser;

import edu.compiler.lexer.Token;

public class UnaryExpression extends Expression{

    public final Token op;
    public final Expression expression;

    public UnaryExpression(Token op, Expression expression){
        this.op = op;
        this.expression = expression;
    }

}
