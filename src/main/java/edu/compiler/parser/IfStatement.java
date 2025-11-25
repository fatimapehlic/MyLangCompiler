package edu.compiler.parser;

public class IfStatement extends Statement {
    public final Expression condition;
    public final Statement thenBranch;
    public final Statement elseBranch;

    public IfStatement(Expression condition, Statement thenBranch,Statement elseBranch) {
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    @Override
    public String toString(){
        return "If statement(" + condition + " " + thenBranch + " " + elseBranch + ")";
    }


}
