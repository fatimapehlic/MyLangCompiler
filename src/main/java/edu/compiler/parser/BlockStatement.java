package edu.compiler.parser;
import java.util.List;

public class BlockStatement extends Statement {
    public final List<Statement> statements;

    public BlockStatement(List<Statement> statements) {
        this.statements = statements;
    }

    public List<Statement> getStatements(){
        return statements;
    }

    @Override
    public String toString() {
        return "{ " + statements.toString() + " }";
    }
}
