package com.minijsc.lexer;

import com.minijsc.error.ErrorReporter;

public class AnalyseurLexical {
    private final String source;
    private final ErrorReporter reporter;
    private int start = 0;
    private int current = 0;
    private int line = 1;
    private int column = 0;
    private static final char EOF = '\0';


    public AnalyseurLexical(String source, ErrorReporter reporter) {
        this.source = source;
        this.reporter = reporter;
    }

    private boolean estFini() {
        return current >= source.length();
    }

    private boolean estChiffre(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean estAlphabetique(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private boolean estAlphanumerique(char c) {
        return estAlphabetique(c) || estChiffre(c);
    }

    private char avancer() {
        column++;
        return source.charAt(current++);
    }

    private char regarder() {
        if (estFini()) return EOF;
        return source.charAt(current);
    }

    private char regarderProchain() {
        if (current + 1 >= source.length()) return EOF;
        return source.charAt(current + 1);
    }

    private TokenType verifierMotCle(String text) {
        switch (text) {
            case "var": return TokenType.VAR;
            case "let": return TokenType.LET;
            case "const": return TokenType.CONST;
            case "if": return TokenType.IF;
            case "else": return TokenType.ELSE;
            case "while": return TokenType.WHILE;
            case "return": return TokenType.RETURN;
            case "true": return TokenType.TRUE;
            case "false": return TokenType.FALSE;
            default: return TokenType.IDENTIFIER;
        }
    }

    private void sauterEspacesEtCommentaires() {
        while (true) {
            char c = regarder();

            if (c == EOF) break;

            if (c == ' ' || c == '\r' || c == '\t') {
                avancer();
            } else if (c == '\n') {
                line++;
                column = 0;
                avancer();
            } else if (c == '/' && regarderProchain() == '/') {
                avancer();
                avancer();
                while (regarder() != '\n' && regarder() != EOF) {
                    avancer();
                }
            } else {
                break;
            }
            start = current;
        }
    }

    public Token analyserJeton() {
        sauterEspacesEtCommentaires();
        start = current;

        if (estFini()) return new Token(TokenType.EOF, "", null, line, column);

        int startColumn = column;
        char c = avancer();

        switch (c) {
            case '(': return new Token(TokenType.LPAREN, "(", null, line, startColumn);
            case ')': return new Token(TokenType.RPAREN, ")", null, line, startColumn);
            case '{': return new Token(TokenType.LBRACE, "{", null, line, startColumn);
            case '}': return new Token(TokenType.RBRACE, "}", null, line, startColumn);
            case ';': return new Token(TokenType.SEMICOLON, ";", null, line, startColumn);
            case ':': return new Token(TokenType.COLON, ":", null, line, startColumn);
            case '?': return new Token(TokenType.QMARK, "?", null, line, startColumn);
            case '.': return new Token(TokenType.DOT, ".", null, line, startColumn);

            case '=':
                if (regarder() == '=') { avancer(); return new Token(TokenType.EQ_EQ, "==", null, line, startColumn); }
                return new Token(TokenType.ASSIGN, "=", null, line, startColumn);
            case '+':
                if (regarder() == '+') { avancer(); return new Token(TokenType.INC, "++", null, line, startColumn); }
                return new Token(TokenType.PLUS, "+", null, line, startColumn);
            case '-':
                if (regarder() == '-') { avancer(); return new Token(TokenType.DEC, "--", null, line, startColumn); }
                return new Token(TokenType.MINUS, "-", null, line, startColumn);
            case '*': return new Token(TokenType.STAR, "*", null, line, startColumn);
            case '/': return new Token(TokenType.SLASH, "/", null, line, startColumn);
            case '<':
                if (regarder() == '=') {
                    avancer();
                    return new Token(TokenType.LESS_THAN_EQ, "<=", null, line, startColumn);
                }
                return new Token(TokenType.LESS_THAN, "<", null, line, startColumn);
            case '>':
                if (regarder() == '=') {
                    avancer();
                    return new Token(TokenType.GREATER_THAN_EQ, ">=", null, line, startColumn);
                }
                return new Token(TokenType.GREATER_THAN, ">", null, line, startColumn);
            case '"':
                return jetonChaine(startColumn);
            default:
                if (estChiffre(c)) {
                    return jetonNombre(startColumn);
                }
                if (estAlphabetique(c)) {
                    return jetonIdentificateur(startColumn);
                }

                return signalerErreurLexicale("Caractère non reconnu", String.valueOf(c), startColumn);
        }
    }

    private Token signalerErreurLexicale(String message, String lexeme, int startColumn) {
        String errorMsg = String.format("ERREUR LEXICALE : %s ('%s') à Ligne %d, Colonne %d.",
                message, lexeme, line, startColumn);

        reporter.report(errorMsg);

        return new Token(TokenType.ERROR, lexeme, null, line, startColumn);
    }

    private Token jetonChaine(int startColumn) {
        while (regarder() != '"' && regarder() != EOF) {
            if (regarder() == '\n') line++;
            avancer();
        }

        if (regarder() == EOF) {
            return new Token(TokenType.ERROR, source.substring(start, current), null, line, startColumn);
        }

        avancer();
        String literal = source.substring(start + 1, current - 1);
        return new Token(TokenType.STRING, literal, literal, line, startColumn);
    }

    private Token jetonNombre(int startColumn) {
        while (estChiffre(regarder())) avancer();

        if (regarder() == '.' && estChiffre(regarderProchain())) {
            avancer();
            while (estChiffre(regarder())) avancer();
        }

        String numLexeme = source.substring(start, current);
        return new Token(TokenType.NUMBER, numLexeme, Double.parseDouble(numLexeme), line, startColumn);
    }

    private Token jetonIdentificateur(int startColumn) {
        while (estAlphanumerique(regarder())) avancer();

        String text = source.substring(start, current);
        TokenType type = verifierMotCle(text);

        return new Token(type, text, null, line, startColumn);
    }
}