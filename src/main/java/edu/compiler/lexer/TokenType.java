package edu.compiler.lexer;

public enum TokenType {
    // Keywords
    LET, PRINT, IF, WHILE, ELSE,FOR,BREAK, CONTINUE,

    //Boolean
    AND, OR, NOT,

    // Identifiers and literals
    IDENTIFIER, NUMBER,

    // Operators
    ASSIGN, PLUS, MINUS, STAR, SLASH,MOD, GREATER, LESS, EQUAL, LESS_EQUAL, GREATER_EQUAL , NOT_EQUAL,

    // Delimiters
    LPAREN, RPAREN, LBRACE, RBRACE, SEMICOLON,

    // Special
    EOF
}
