package edu.compiler.interpreter;

import edu.compiler.parser.*;
import edu.compiler.lexer.TokenType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Interpreter {
    private final Map<String, Integer> variables = new HashMap<>();
    public static final boolean DEBUG = false;
    private static class BreakSignal extends RuntimeException {}
    public static class ContinueSignal extends RuntimeException {}

    public void execute(List<Statement> statements) {
        for (Statement stmt : statements) {
            executeStatement(stmt);
        }
    }

    private void executeStatement(Statement stmt) {
        if (stmt instanceof LetStatement) {
            LetStatement letStmt = (LetStatement) stmt;
            int value = evaluateExpression(letStmt.value);
            variables.put(letStmt.name, value);

        } else if (stmt instanceof PrintStatement) {
            PrintStatement printStmt = (PrintStatement) stmt;
            int value = evaluateExpression(printStmt.expression);
            System.out.println(value);
        } else if (stmt instanceof IfStatement) {
            IfStatement ifStmt = (IfStatement) stmt;
            int conditionValue = evaluateExpression(ifStmt.condition);
            if(conditionValue!=0){
                executeStatement(ifStmt.thenBranch);
            } else if (ifStmt.elseBranch!=null) {
                executeStatement(ifStmt.elseBranch);
            }
        } else if(stmt instanceof BlockStatement) {
            BlockStatement block = (BlockStatement) stmt;
            for(Statement innerStmt : block.statements) {
                executeStatement(innerStmt);
            }
        } else if (stmt instanceof BreakStatement) {
            throw new BreakSignal();
        } else if(stmt instanceof ContinueStatement) {
            throw new ContinueSignal();
        } else if (stmt instanceof WhileStatement) {
            WhileStatement whileStmt = (WhileStatement) stmt;

            if (DEBUG) System.out.println("---- ENTERING WHILE ----");
            if (DEBUG) System.out.println("Initial condition value: " + evaluateExpression(whileStmt.condition));

            int safety = 0; // just to avoid infinite loops while debugging
            while (evaluateExpression(whileStmt.condition) != 0 && safety<100000 ) {
                try {
                    executeStatement(whileStmt.body);
                }catch (ContinueSignal c){
                    if(whileStmt.body instanceof BlockStatement){
                        java.util.List<Statement> list =(((BlockStatement) whileStmt.body).statements);
                        if(!list.isEmpty()){
                            Statement last =list.get(list.size()-1);
                            if(last instanceof AssignmentStatement){
                                executeStatement(last);
                            }
                        }
                    }
                    safety++;
                    continue;
                }catch (BreakSignal b){
                    break;
                }
                if (DEBUG) System.out.println("Updated x = " + variables.get("x"));
                if (DEBUG) System.out.println("Re-evaluated condition: " + evaluateExpression(whileStmt.condition));
                safety++;
            }

            if (DEBUG) System.out.println("---- EXITING WHILE ----");

            /*
            WhileStatement whileStmt = (WhileStatement) stmt;
            while(evaluateExpression(whileStmt.condition)!=0){
                executeStatement(whileStmt.body);

             */

        } else if (stmt instanceof AssignmentStatement) {
            AssignmentStatement assign = (AssignmentStatement) stmt;
            int value = evaluateExpression(assign.expression);
            variables.put(assign.name, value);
        } else {
            throw new RuntimeException("Unknown statement: " + stmt);
        }
    }

    private int evaluateExpression(Expression expr) {
        if (expr instanceof NumberExpression) {
            return ((NumberExpression) expr).value;

        } else if (expr instanceof VariableExpression) {
            String name = ((VariableExpression) expr).name;
            if (!variables.containsKey(name))
                throw new RuntimeException("Undefined variable: " + name);
            return variables.get(name);

        } else if(expr instanceof UnaryExpression) {
            UnaryExpression unary =  (UnaryExpression) expr;
            int value = evaluateExpression(unary.expression);

            return switch (unary.op.getType()){
                case NOT -> (value==0) ? 1 : 0;
                case MINUS -> -value;
                default -> throw new RuntimeException("Unknown unary operator: " + unary.op.getType());
            };
        } else if (expr instanceof BinaryExpression) {
            BinaryExpression bin = (BinaryExpression) expr;
            int left = evaluateExpression(bin.left);
            int right = evaluateExpression(bin.right);

            //debug print
            if(DEBUG) System.out.println("EVAL BIN op=" + bin.operator.getType()
                    + " left=" + left + " right=" + right);

            return switch (bin.operator.getType()) {
                case PLUS -> left + right;
                case MINUS -> left - right;
                case STAR -> left * right;
                case SLASH -> right != 0 ? left / right : 0;
                case GREATER -> (left > right) ? 1 : 0;
                case LESS -> (left<right) ? 1 : 0;
                case EQUAL -> (left == right) ? 1 : 0;
                case LESS_EQUAL -> (left <= right) ? 1 : 0;
                case GREATER_EQUAL -> (left >= right) ? 1 : 0;
                case NOT_EQUAL -> (left != right) ? 1 : 0;
                case MOD -> right!=0 ? left % right: 0;
                case AND -> left!=0 && right!=0 ? 1 : 0 ;
                case OR -> left!=0 || right!=0 ? 1 : 0;
                default -> throw new RuntimeException("Unsupported operator: " + bin.operator);
            };

        } else {
            throw new RuntimeException("Unknown expression: " + expr);
        }
    }
}