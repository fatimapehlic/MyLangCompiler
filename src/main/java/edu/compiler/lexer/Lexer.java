package edu.compiler.lexer;

import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private static final boolean DEBUG=false;
    private final String input;
    private int pos = 0;

    public Lexer(String input) {
        this.input = input;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < input.length()) {
            char c = input.charAt(pos);

            if (Character.isWhitespace(c)) {
                pos++;
                continue;
            }

            if (Character.isDigit(c)) {
                tokens.add(readNumber());
                continue;
            }

            if (Character.isLetter(c)) {
                tokens.add(readIdentifier());
                continue;
            }

            switch (c) {
                case '=' -> {
                    if(peekNext() == '='){
                        tokens.add(new Token(TokenType.EQUAL, "=="));
                        pos+=2;
                    } else {
                        tokens.add(new Token(TokenType.ASSIGN, "="));
                        pos++;
                    }
                }
                case '+' -> {tokens.add(new Token(TokenType.PLUS, "+")); pos++;}
                case '-' -> {tokens.add(new Token(TokenType.MINUS, "-"));pos++;}
                case '*' -> {tokens.add(new Token(TokenType.STAR, "*")); pos++;}
                case '/' -> {tokens.add(new Token(TokenType.SLASH, "/")); pos++;}
                case '%' -> {tokens.add(new Token(TokenType.MOD,"%")); pos++;}
                case '(' -> {tokens.add(new Token(TokenType.LPAREN, "(")); pos++;}
                case ')' -> {tokens.add(new Token(TokenType.RPAREN, ")")); pos++;}
                case '{' -> {tokens.add(new Token(TokenType.LBRACE, "{")); pos++;}
                case '}' -> {tokens.add(new Token(TokenType.RBRACE, "}")); pos++;}
                case ';' -> {tokens.add(new Token(TokenType.SEMICOLON, ";")); pos++;}
                case '<' -> {
                    if(peekNext()== '=') {
                        tokens.add(new Token(TokenType.LESS_EQUAL, "<="));
                        pos+=2;
                    } else {
                        tokens.add(new Token(TokenType.LESS, "<"));
                        pos++;
                    }
                }
                case '>' -> {
                    if(peekNext()== '=') {
                        tokens.add(new Token(TokenType.GREATER_EQUAL, ">="));
                        pos+=2;
                    } else {
                        tokens.add(new Token(TokenType.GREATER, ">"));
                        pos++;
                    }
                }
                case '!' -> {
                    if(peekNext()== '=') {
                        tokens.add(new Token(TokenType.NOT_EQUAL, "!="));
                        pos+=2;
                    } else{
                        tokens.add(new Token(TokenType.NOT,"!"));
                        pos++;
                    }
                }
                case '&' -> {
                    if(peekNext()=='&'){
                        tokens.add(new Token(TokenType.AND, "&&"));
                        pos+=2;
                    } else{
                        throw new RuntimeException("Unexpected single '&' ");
                    }
                }
                case '|' -> {
                    if(peekNext()== '|'){
                        tokens.add(new Token(TokenType.OR, "||"));
                        pos+=2;
                    } else {
                        throw new RuntimeException("Unexpected single '|' ");
                    }
                }
                default -> throw new RuntimeException("Unexpected character: '" + c + "'");
            }
        }

        tokens.add(new Token(TokenType.EOF, ""));


        if (DEBUG) {
            for (Token t : tokens) {
                System.out.println(t.getType() + " --> " + t.getValue());
            }
        }

        return tokens;
    }

    private Token readNumber() {
        int start = pos;
        while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
            pos++;
        }
        return new Token(TokenType.NUMBER, input.substring(start, pos));
    }

    private Token readIdentifier() {
        int start = pos;
        while (pos < input.length() && Character.isLetter(input.charAt(pos))) {
            pos++;
        }
        String text = input.substring(start, pos);

        return switch (text) {
            case "let" -> new Token(TokenType.LET, text);
            case "print" -> new Token(TokenType.PRINT, text);
            case "if" -> new Token(TokenType.IF, text);
            case  "else" -> new Token(TokenType.ELSE, text);
            case "while" -> new Token(TokenType.WHILE, text);
            case "for" -> new Token(TokenType.FOR, text);
            case "break" -> new Token(TokenType.BREAK, text);
            case "continue" -> new Token(TokenType.CONTINUE, text);
            default -> new Token(TokenType.IDENTIFIER, text);
        };
    }
    private char peekNext(){
        if (pos + 1 >= input.length()) return '\0';
        return input.charAt(pos + 1);
    }
}