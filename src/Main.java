
/*
import com.minijsc.lexer.Lexer;
import com.minijsc.parser.Parser;

public class Main {

    public static void main(String[] args) {

        // --- Jeux de Tests ---

        // 1. TESTS VALIDES (Doivent passer sans erreur)
        String[] validTests = {
                "var a;",                                   // Déclaration simple
                "let x = 10;",                              // Déclaration avec initialisation
                "const y = \"hello\";",                    // Déclaration de chaîne
                "resultat = 5 * (10 + a) / 2;",             // Arithmétique complète
                "is_adult = age > 18;",                     // Comparaison logique
                "var final = a > 0 ? a * 2 : (a + 1);",    // Opérateur Ternaire complet
                "let z = 1 + 2 * (3 - 4); y = z;",          // Multi-instructions
        };

        // 2. TESTS INVALIDES (Doivent générer des erreurs, vérifier la synchronisation)
        String[] invalidTests = {
                "let a = 10",           // ERREUR: Manque le ';' final
                "const x;",             // ERREUR: 'const' non initialisé (si la grammaire est stricte)
                "var = 5;",             // ERREUR: Manque l'identificateur après 'var'
                "x = 10 + ;",           // ERREUR: Manque l'opérande droite
                "x = (1 + 2;",          // ERREUR: Manque ')'
                "x = a ? b;",           // ERREUR: Manque le ':' et l'expression FAUX
                "10 = 5;",              // ERREUR: Un nombre ne peut pas commencer une instruction (pas d'identifiant)
        };


        // --- Exécution des Tests ---

        System.out.println("=========================================");
        System.out.println("          DÉBUT DES TESTS VALIDES        ");
        System.out.println("=========================================");
        runTests(validTests);

        /*System.out.println("\n=========================================");
        System.out.println("        DÉBUT DES TESTS INVALIDES        ");
        System.out.println("=========================================");
        runTests(invalidTests);
    }


    private static void runTests(String[] tests) {
        for (String sourceCode : tests) {


            try {
                // 1. Instanciation du Lexer
                Lexer lexer = new Lexer(sourceCode);

                // 2. Instanciation du Parser
                Parser parser = new Parser(lexer);

                // 3. Exécution de l'analyse
                parser.parse();

            } catch (Exception e) {
                // Pour capturer les éventuelles NullPointerException ou autres erreurs non gérées
                System.err.println("ERREUR NON GÉRÉE DU PARSER : " + e.getMessage());
                // e.printStackTrace(); // Décommenter pour un débug plus profond
            }
        }
    }
}*/