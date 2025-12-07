package com.minijsc.lexer;

public enum TokenType {

    //Mot-cles de declaration de structure
    VAR, LET, CONST, FUNCTION, CLASS, NEW , THIS, SUPER,IMPORT, EXPORT,
    //Mot-cles de contrtole de donnees
    IF, ELSE, WHILE, DO, FOR, SWITCH, CASE, BREAK, CONTINUE, RETURN,
    //Mot-cles d'exception et de gestion d'erreur
    TRY, CATCH, FINALLY, THROW,
    //Mot-cles de valeur
    TRUE, FALSE, NULL, UNDEFINED,
    //Autres mot-cles
    TYPEOF, INSTANCEOF, VOID, DELETE, IN, WITH, YIELD, AWAIT,

    //Type de donnees
    STRING, NUMBER, IDENTIFIER,

    //Operateurs aritmethique et ponctuations
    ASSIGN, SEMICOLON, LPAREN, RPAREN, LBRACE, RBRACE, PLUS, MINUS, STAR, SLASH,DOT,

    //Operateurs logiques et comparaisons
    EQ_EQ,LESS_THAN, GREATER_THAN, INC, DEC, GREATER_THAN_EQ, LESS_THAN_EQ,

    //Operateur terner
    QMARK, COLON,

    //Fin de fichier et Erreur
    EOF,ERROR,

    //Mon nom et prenom
    ISLEM, BENZAID
}
