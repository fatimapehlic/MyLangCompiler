package edu.compiler.parser;

import edu.compiler.lexer.*;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    public static final boolean DEBUG=false;
    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Token peek() {
        if(pos>=tokens.size()){
            return new Token(TokenType.EOF, "");
        }
        return tokens.get(pos);
    }
    private Token peekNext() {
        if(pos+1>=tokens.size()){
            return new Token(TokenType.EOF, "");
        }
        return tokens.get(pos+1);
    }

    private Token consume() {
        return tokens.get(pos++);
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw new RuntimeException(message + " Found: " + peek().getType());
    }

    /*
    private boolean match(TokenType type) {
        if (peek().getType() == type) {
            pos++;
            return true;
        }
        return false;
    }
    */

    public List<Statement> parse() {
        List<Statement> statements = new ArrayList<>();
        while (peek().getType() != TokenType.EOF) {
            Statement s = parseStatement();
            if(s == null) break;
            statements.add(s);
        }
        return statements;
    }

    private Statement parseStatement() {
        if(DEBUG) System.out.println("parseStatement peek:" + peek().getType());
        if(DEBUG) System.out.println("parseStatement peekNext:" + peekNext().getType());

        if (peek().getType() == TokenType.RBRACE || peek().getType() == TokenType.EOF) {
            return null;
        }

        Token token = peek();
        if (token.getType() == TokenType.LET) {
            return parseLet();
        } else if (token.getType() == TokenType.PRINT) {
            return parsePrint();
        } else if (token.getType() == TokenType.IF) {
            return parseIf();
        } else if (token.getType() == TokenType.RBRACE) {
            return null;
        } else if (token.getType()==TokenType.LBRACE){
            return parseBlock();
        } else if (token.getType() == TokenType.WHILE) {
            return parseWhile();
        } else if(token.getType()==TokenType.FOR){
            return parseFor();
        } else if (token.getType()==TokenType.BREAK){
            return parseBreak();
        } else if(token.getType()==TokenType.CONTINUE){
            consume();
            if(!match(TokenType.SEMICOLON)){
                throw new RuntimeException("Expected ';' after continue");
            }
            return new ContinueStatement();
        }
        else if(token.getType() == TokenType.IDENTIFIER){
            if(pos + 1 <tokens.size() && tokens.get(pos+1).getType()==TokenType.ASSIGN){
                return parseAssignment();
            } else {
                throw new RuntimeException("Unexpected expression starting with identifier: " + token.getValue());
            }
        } else {
            System.out.println("Unexpected token in statement: " + token.getType() + " (" + token.getValue() + ")");
            throw new RuntimeException("Unexpected statement: " + token.getType());
        }
    }

    private Token lookAhead(int offset){
        int index = pos + offset;
        if(index >= tokens.size()) return new Token(TokenType.EOF, "");
        return tokens.get(index);
    }

    private AssignmentStatement parseAssignment(){
        Token name = consume();

        if(!match(TokenType.ASSIGN)){
            throw new RuntimeException("Expected '=' after variable name");
        }
        Expression expr = parseExpression();
        if(!match(TokenType.SEMICOLON)){
            throw new RuntimeException("Expected ';' after assignment");
        }
        return new AssignmentStatement(name.getValue(),expr);
    }

    private AssignmentStatement parseAssignmentStatementNoSemicolon(){
        Token name = consume(TokenType.IDENTIFIER,"Expected variable name");
        consume(TokenType.ASSIGN,"Expected '=' in assignment");
        Expression expr = parseExpression();
        return new AssignmentStatement(name.getValue(),expr);
    }

    private LetStatement parseLet() {
        consume(); // consume 'let'
        if (peek().getType() != TokenType.IDENTIFIER)
            throw new RuntimeException("Expected identifier after 'let'");
        Token name = consume(); // variable name

        if (!match(TokenType.ASSIGN))
            throw new RuntimeException("Expected '=' after identifier");

        Expression expr = parseAddition();
        if(DEBUG) System.out.println("After parseExpression, next token is: " + peek().getType());

        if (peek().getType()!= TokenType.SEMICOLON) {
            if(DEBUG) System.out.println("Expected ';', but got '" + peek().getType() + "'");
            throw new RuntimeException("Expected ';' after expression, got '" + peek().getType() + "'");
        }
        consume();

        return new LetStatement(name.getValue(), expr);
    }

    private PrintStatement parsePrint() {
        consume(); // consume 'print'
        if (!match(TokenType.LPAREN))
            throw new RuntimeException("Expected '(' after print");

        Expression expr = parseExpression();

        if (!match(TokenType.RPAREN))
            throw new RuntimeException("Expected ')' after expression");

        if (!match(TokenType.SEMICOLON))
            throw new RuntimeException("Expected ';' after print");

        return new PrintStatement(expr);
    }
/*
    private Expression parseAddition() {

        Expression left = parseTerm();

        while (peek().getType() == TokenType.PLUS ||
                peek().getType() == TokenType.MINUS) {
            Token op = consume();
            Expression right = parseTerm();
            left = new BinaryExpression(left, op, right);
        }
        System.out.println("Returning from parseAddition with peek=" + peek().getType());
        return left;
    }

 */

    /*
    private Expression parseExpression() {
        System.out.println("parseExpression peek:" + peek().getType());
        //System.out.println("parseExpression peek:" + peek().getType());
        Expression left = parseAddition();

        while (peek().getType() == TokenType.PLUS ||
                peek().getType() == TokenType.MINUS ) {
            Token op =consume();
            Expression right = parseTerm();
            left = new BinaryExpression(left, op, right);
        }
        return left;
    }
    */
    private Expression parseExpression(){
        return parseLogicalOr();
    }
    private Expression parseComparison() {
        if(DEBUG) System.out.println("parseComparison peek: " + peek().getType());
        Expression left = parseAddition();
        while (peek().getType() == TokenType.LESS
                || peek().getType() == TokenType.GREATER
                || peek().getType() == TokenType.GREATER_EQUAL
                || peek().getType() == TokenType.LESS_EQUAL) {
            Token op = consume();
            Expression right = parseAddition();
            left = new BinaryExpression(left, op, right);
        }
        return left;
    }

    private Expression parseAddition() {
        Expression left = parseTerm();
        while (peek().getType() == TokenType.PLUS
                || peek().getType() == TokenType.MINUS) {
            Token op = consume();
            Expression right = parseTerm();
            left = new BinaryExpression(left, op, right);
        }
        if(peek().getType() == TokenType.SEMICOLON || peek().getType() == TokenType.RPAREN){
            return left;
        }
        return left;
    }

    private Expression parseTerm() {
        Expression left = parseUnary();
        while (peek().getType() == TokenType.STAR
                || peek().getType() == TokenType.SLASH
                || peek().getType() == TokenType.MOD) {
            Token op = consume();
            Expression right = parseUnary();
            left = new BinaryExpression(left, op, right);
        }
         if(peek().getType() == TokenType.SEMICOLON || peek().getType() == TokenType.RPAREN) {
             return left;
         }
        return left;
    }
    /*
    private Expression parseExpression() {
        Expression left = parseAddition();

        while (peek().getType() == TokenType.LESS ||
                peek().getType() == TokenType.GREATER ||
                peek().getType() == TokenType.EQUAL) {
            Token op = consume();
            Expression right = parseAddition();
            left = new BinaryExpression(left, op, right);
        }

        return left;
    }
    */
    /*
    private Expression parseTerm() {


        //System.out.println("parseTerm peek:" + peek().getType());
        Expression left = parseFactor();

        while (peek().getType() == TokenType.STAR || peek().getType() == TokenType.SLASH) {
            Token op = consume();
            Expression right = parseFactor();
            left = new BinaryExpression(left, op, right);
        }
        System.out.println("Returning from parseTerm with peek=" + peek().getType());
        return left;
    }

     */

    private Expression parseUnary(){
        if(peek().getType() == TokenType.NOT || peek().getType() == TokenType.MINUS){
            Token op = consume();
            Expression right=parseUnary();
            return new UnaryExpression(op,right);
        }
        return parsePrimary();
    }

    private Expression parsePrimary(){

        if(match(TokenType.NUMBER)){
            return  new NumberExpression(previous().getValue());
        }
        if(match(TokenType.IDENTIFIER)){
            return new VariableExpression(previous().getValue());
        }
        if(match(TokenType.LPAREN)){
            Expression expr= parseExpression();
            consume(TokenType.RPAREN,"Expected ')' after expression ");
            return expr;
        }
        throw new RuntimeException("Unexpected token in expression: " + peek().getType());

    }

    private Expression parseFactor() {

        //System.out.println("parseFactor start: " + peek().getType() + " -> " + peek().getValue());
        Token token = peek();

        if(token.getType()==TokenType.SEMICOLON ||  token.getType()==TokenType.RPAREN ){
            throw new RuntimeException("Unexpected end of expression before factor");
        }
        switch (token.getType()) {
            case NUMBER:
                consume();
                return new NumberExpression(Integer.parseInt(token.getValue()));
            case IDENTIFIER:
                consume();
                return new VariableExpression(token.getValue());
            case LPAREN:
                consume();
                Expression expr = parseExpression();
                if (!match(TokenType.RPAREN)) {
                    throw new RuntimeException("Expected ')' after expression");
                }
                System.out.println("parseFactor fail at token :" + peek().getType());
                return expr;

            default:
                throw new RuntimeException("Unexpected token in expression: " + peek().getType());
        }
    }

    private IfStatement parseIf() {
        consume(TokenType.IF,"Expected 'if' keyword");

        consume(TokenType.LPAREN,"Expected '(' after if");
        Expression condition  = parseExpression();
        consume(TokenType.RPAREN,"Expected ')' after if");
        Statement thenBranch = parseStatement();
        Statement elseBranch = null;

        if(match(TokenType.ELSE)){
            elseBranch = parseStatement();
        }
        return new IfStatement(condition,thenBranch,elseBranch);
    }
    /*
    previous parseIf function
        {
        consume();
        if (!match(TokenType.LPAREN)) {
            throw new RuntimeException("Expected '(' after 'if' ");
        }
        Expression condition = parseComparison();
        if (!match(TokenType.RPAREN)) {
            throw new RuntimeException("Expected ')' after condition");
        }
        if (!match(TokenType.LBRACE)) {
            throw new RuntimeException("Expected '{' before if body");
        }
        List<Statement> thenBranch = parseBlock();
        //Statement thenBranch = parseStatement();

        Statement elseBranch = null;
        if (peek().getType() == (TokenType.ELSE)) {
            consume();

            if (peek().getType() == TokenType.IF) {
                elseBranch = parseIf();
            } else {
                if (!match(TokenType.LBRACE)) {
                    throw new RuntimeException("Expected '{' before else body");
                }
                elseBranch = new BlockStatement(parseBlock());
            }
        }
        return new IfStatement(condition, new BlockStatement(thenBranch), elseBranch);
    }
    */

    private Token advance() {
        if (!isAtEnd()) pos++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().getType() == TokenType.EOF;
    }

    private Token previous() {
        return tokens.get(pos - 1);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().getType() == type;
    }

    private boolean match(TokenType type) {
        if (peek().getType() == type) {
            consume();
            return true;
        }
        return false;
    }

    private BlockStatement parseBlock() {
        consume(TokenType.LBRACE,"Expected '{' at beginning of block");

        List<Statement> statements = new ArrayList<>();

        if(DEBUG) System.out.println("Entering parseBlock at pos: " + pos);
        while (peek().getType() != TokenType.RBRACE && peek().getType() != TokenType.EOF) {
            if(DEBUG) System.out.println("parsing token: " + pos);

            Statement stmt = parseStatement();
            if (stmt != null) {
                statements.add(stmt);
            } else {
                break;
            }

        }
        if(DEBUG) System.out.println("parseBlock peek before closing braces :" + peek().getType());
        if (!match(TokenType.RBRACE)) {
            throw new RuntimeException("Expected '}' after block");
        }
        return new BlockStatement(statements);
    }

    private Statement parseFor() {
        consume(TokenType.FOR, "Expected 'for' keyword");

        consume(TokenType.LPAREN, "Expected '(' after for");

        Statement initializer = null;
        if (peek().getType() != (TokenType.SEMICOLON)) {
            if (check(TokenType.LET)) {
                initializer = parseLet();
            } else {
                initializer = parseAssignmentStatementNoSemicolon();
                consume(TokenType.SEMICOLON, "Expected ';' after initializer");
            }
        }
        else {
        consume(TokenType.SEMICOLON, "Expected ';' after initializer");
        }

        //condition
        Expression condition = null;
        if(peek().getType() !=(TokenType.SEMICOLON)){

            condition = parseExpression();
        }
        consume(TokenType.SEMICOLON,"Expected ';' after for condition");

        //increment
        Statement increment = null;
        if(peek().getType()!= (TokenType.RPAREN)){
            increment = parseAssignmentStatementNoSemicolon();
        }
        consume(TokenType.RPAREN,"Expected ')' after for increment");

        //body
        BlockStatement body;
        if(peek().getType()==(TokenType.LBRACE)){
            body = parseBlock();
        } else {
            Statement single = parseStatement();
            body = new BlockStatement(List.of(single));
        }

        //initializer; while(condition){body;increment;}
        if(condition == null){
            condition = new NumberExpression(1);
        }

        List<Statement> loopStatements = new ArrayList<>(body.statements);
        /*
        if(increment!=null) {
            loopStatements.add(increment);
        }
        BlockStatement newBody = new BlockStatement(loopStatements);

        WhileStatement whileLoop = new WhileStatement(condition,newBody);


         */

        BlockStatement loopBody;

        if(increment!=null){
            List<Statement> newBodyStatements= new ArrayList<>(body.statements);
            newBodyStatements.add(increment);
            loopBody = new BlockStatement(newBodyStatements);
        } else{
            loopBody = body;
        }

        WhileStatement whileLoop = new WhileStatement(condition,loopBody);

        if(initializer!=null){
            return new BlockStatement(List.of(initializer,whileLoop));
        } else{
            return whileLoop;
        }
    }

    private WhileStatement parseWhile() {
        consume(TokenType.WHILE,"Expected 'while' keyword");

        if (!match(TokenType.LPAREN)) {
            throw new RuntimeException("Expected '(' after while condition");
        }
        Expression condition = parseExpression();
        if (!match(TokenType.RPAREN)) {
            throw new RuntimeException("Expected ')' after while condition");
        }
        //if (!match(TokenType.LBRACE)) {
          //  throw new RuntimeException("Expected '{' before while body");
        //}
        BlockStatement body = parseBlock();
        return new WhileStatement(condition, body);

    }

    private Expression parseLogicalAnd(){
        Expression expr =  parseEquality();
        while(check(TokenType.AND)){
            Token op = consume();
            Expression right = parseEquality();
            expr = new BinaryExpression(expr, op, right);
        }
        return expr;
    }
    private Expression parseLogicalOr(){
        Expression expr = parseLogicalAnd();
        while(check(TokenType.OR)){
            Token op = consume();
            Expression right = parseLogicalAnd();
            expr = new BinaryExpression(expr, op, right);
        }
        return expr;
    }

    private Expression parseEquality(){
        Expression expr = parseComparison();
        while(check(TokenType.EQUAL) || check(TokenType.NOT_EQUAL)){
            Token op =consume();
            Expression right = parseComparison();
            expr = new BinaryExpression(expr, op, right);
        }
        return expr;
    }

    private BreakStatement parseBreak(){
        consume();
        if(!match(TokenType.SEMICOLON)){
            throw new RuntimeException("Expected ';' after break");
        }
        return new BreakStatement();
    }

}

