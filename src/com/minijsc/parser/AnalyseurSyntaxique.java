package com.minijsc.parser;

import com.minijsc.lexer.AnalyseurLexical;
import com.minijsc.lexer.Token;
import com.minijsc.lexer.TokenType;
import com.minijsc.error.ErrorReporter;

public class AnalyseurSyntaxique {
    private final AnalyseurLexical lexer;
    private final ErrorReporter reporter;
    private Token jetonCourant;
    private Token jetonSuivant;

    public AnalyseurSyntaxique(AnalyseurLexical lexer, ErrorReporter reporter) {
        this.lexer = lexer;
        this.reporter = reporter;
        jetonCourant = obtenirProchainJetonValide();
        jetonSuivant = obtenirProchainJetonValide();
    }

    private Token obtenirProchainJetonValide() {
        Token jetonRecupere;
        do {
            jetonRecupere = lexer.analyserJeton();
        } while (jetonRecupere.type == TokenType.ERROR);
        return jetonRecupere;
    }

    private void avancer() {
        jetonCourant = jetonSuivant;
        jetonSuivant = obtenirProchainJetonValide();
    }

    private Token voirProchain() {
        return jetonSuivant;
    }

    private boolean verifier(TokenType type) {
        return jetonCourant.type == type;
    }

    private Token consommer(TokenType type, String messageErreur) {
        if (verifier(type)) {
            Token jetonConsomme = jetonCourant;
            avancer();
            return jetonConsomme;
        }

        ajouterErreurSyntaxe(messageErreur);
        avancer();
        synchroniser();
        return null;
    }

    private void ajouterErreurSyntaxe(String message) {
        String messageErreur = String.format("ERREUR SYNTAXIQUE : %s. (Ligne %d, Trouvé: %s)",
                message, jetonCourant.line, jetonCourant.type.name());

        reporter.report(messageErreur);
    }

    private void synchroniser() {
        avancer();
        while (!verifier(TokenType.EOF)) {
            // Points de synchronisation : Fin d'instruction ou début d'une nouvelle instruction
            if (verifier(TokenType.SEMICOLON)) {
                avancer();
                return;
            }

            switch (jetonCourant.type) {
                case VAR:
                case LET:
                case CONST:
                case IF:
                case WHILE:
                case RETURN:
                    return;
                default:
                    avancer();
            }
        }
    }

    public boolean analyser() {
        while (!verifier(TokenType.EOF)) {
            instruction();
        }
        // Retourne true si aucune erreur n'a été rapportée.
        return reporter.getErrorMessages().isEmpty();
    }

    // RÈGLES DE GRAMMAIRE

    // Instruction -> Declaration | Affectation | Expression ;
    private void instruction() {
        if (verifier(TokenType.VAR) || verifier(TokenType.LET) || verifier(TokenType.CONST)) {
            declaration();
        } else if (verifier(TokenType.IDENTIFIER) && voirProchain().type == TokenType.ASSIGN) {
            affectation();
        } else {
            expression();
        }
        consommer(TokenType.SEMICOLON, "Attendu un ';' à la fin de l'instruction.");
    }

    // Declaration -> (var | let | const) IDENTIFICATEUR InitOpt ;
    private void declaration() {
        if (verifier(TokenType.VAR)) consommer(TokenType.VAR, "Mot-clé 'var' attendu.");
        else if (verifier(TokenType.LET)) consommer(TokenType.LET, "Mot-clé 'let' attendu.");
        else if (verifier(TokenType.CONST)) consommer(TokenType.CONST, "Mot-clé 'const' attendu.");

        consommer(TokenType.IDENTIFIER, "Attendu un nom de variable après 'var', 'let' ou 'const'.");

        // InitOpt -> = Expression | ϵ
        if (verifier(TokenType.ASSIGN)) {
            consommer(TokenType.ASSIGN, "Attendu '=' après l'identificateur.");
            expression();
        }
    }

    // Affectation -> IDENTIFICATEUR = Expression ;
    private void affectation() {
        consommer(TokenType.IDENTIFIER, "Attendu un identificateur pour l'affectation.");
        consommer(TokenType.ASSIGN, "Attendu '=' pour l'affectation.");
        expression();
    }

    // Expression -> ExpressionLogique TernaryOpt
    private void expression() {
        expressionLogique();
        //  TernaryOpt -> ? Expression : Expression | ϵ
        if (verifier(TokenType.QMARK)) {
            consommer(TokenType.QMARK, "Attendu '?' pour l'opérateur ternaire.");
            expression();
            consommer(TokenType.COLON, "Attendu ':' pour séparer les branches du ternaire.");
            expression();
        }
    }

    // ExpressionLogique -> ExpressionArithmetique LogicOpt
    private void expressionLogique() {
        expressionArithmetique();
        // LogicOpt -> (< | > | ==) ExpressionArithmetique | ϵ
        if (verifier(TokenType.LESS_THAN) || verifier(TokenType.GREATER_THAN) || verifier(TokenType.EQ_EQ) || verifier(TokenType.LESS_THAN_EQ)  || verifier(TokenType.GREATER_THAN_EQ)) {
            avancer();
            expressionArithmetique();
        }
    }

    // ExpressionArithmetique -> Terme ArithmeticOpt (Additions/Soustractions)
    private void expressionArithmetique() {
        terme();
        // ArithmeticOpt -> (+ | -) Terme ArithmeticOpt | ϵ
        while (verifier(TokenType.PLUS) || verifier(TokenType.MINUS)) {
            avancer();
            terme();
        }
    }

    // Terme -> Facteur TermOpt (Multiplications/Divisions).
    private void terme() {
        facteur();
        // TermOpt -> (* | /) Facteur TermOpt | ϵ
        while (verifier(TokenType.STAR) || verifier(TokenType.SLASH)) {
            avancer();
            facteur();
        }
    }

    // Facteur -> IDENTIFICATEUR | NOMBRE | CHAINE | TRUE | FALSE | ( ExpressionArithmetique )
    private void facteur() {
        if (verifier(TokenType.IDENTIFIER) || verifier(TokenType.NUMBER)     || verifier(TokenType.STRING)     || verifier(TokenType.TRUE)       || verifier(TokenType.FALSE) ) {
            avancer();
        } else if (verifier(TokenType.LPAREN)) {
            consommer(TokenType.LPAREN, "Attendu '(' pour une expression groupée.");
            expressionArithmetique();
            consommer(TokenType.RPAREN, "Attendu ')' après une expression groupée.");
        } else {
            ajouterErreurSyntaxe("Attendu une valeur (identificateur, nombre, chaîne, booléen) ou une expression entre parenthèses.");
        }
    }
}