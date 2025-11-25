package edu.compiler.parser;

public class AssignmentStatement extends Statement {
    public final String name;
    public final Expression expression;

    public AssignmentStatement(String name, Expression expression) {
        this.name = name;
        this.expression = expression;
    }
}
