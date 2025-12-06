import com.minijsc.error.ErrorReporter;
import com.minijsc.lexer.AnalyseurLexical;
import com.minijsc.parser.AnalyseurSyntaxique;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CompilerGUI extends JFrame implements ActionListener {

    private JTextArea codeInputArea;
    private JTextArea outputArea;
    private JButton compileButton;

    public CompilerGUI() {
        super("MiniJSC Compiler Interface");

        // --- Configuration de la Fenêtre ---
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());

        // --- 1. Zone de Saisie du Code (Nord) ---
        // Code de test avec une erreur subtile pour démontrer l'affichage des erreurs
        codeInputArea = new JTextArea("let age = 20;\n" +
                "                let montant_achat = 150.0;\n" +
                "        var prix_minimum = 100;\n" +
                "        let est_majeur = age > 18;\n" +
                "\n" +
                "// Définition du statut de la commande en utilisant une condition ternaire simple.\n" +
                "        var statut = est_majeur ? \"Commande OK\" : \"Bloquée (Mineur)\";\n" +
                "\n" +
                "// Calcul d'une réduction ternaire (imbriquée simple pour tester expression).\n" +
                "        let reduction = montant_achat > 200 ? 50 : 0;\n" +
                "\n" +
                "// Application de la réduction.\n" +
                "        montant_achat = montant_achat - reduction;\n" +
                "\n" +
                "// Vérification ternaire de l'éligibilité à la livraison gratuite (comparaison).\n" +
                "        var livraison_gratuite = montant_achat > prix_minimum ? true : false;");
        codeInputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane inputScrollPane = new JScrollPane(codeInputArea);
        inputScrollPane.setBorder(BorderFactory.createTitledBorder("Code Source (MiniJS)"));
        add(inputScrollPane, BorderLayout.CENTER);

        // --- 2. Bouton Compiler (Sud) ---
        compileButton = new JButton("Compiler le Code");
        compileButton.addActionListener(this);
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(compileButton);
        add(buttonPanel, BorderLayout.NORTH);

        // --- 3. Zone de Résultat (Sud) ---
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setBorder(BorderFactory.createTitledBorder("Résultat de l'Analyse"));

        JScrollPane outputScrollPane = new JScrollPane(outputArea);
        outputScrollPane.setPreferredSize(new Dimension(800, 150));
        add(outputScrollPane, BorderLayout.SOUTH);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == compileButton) {
            String sourceCode = codeInputArea.getText();
            compile(sourceCode);
        }
    }

    private void compile(String sourceCode) {
        outputArea.setText(""); // Efface les résultats précédents

        try {
            // Ligne 80 : CRÉATION ET INJECTION DE L'ERROR REPORTER
            ErrorReporter reporter = new ErrorReporter();

            // Ligne 81 : Les constructeurs Lexer et Parser prennent maintenant le reporter
            AnalyseurLexical analyseurLexical = new AnalyseurLexical(sourceCode, reporter);
            AnalyseurSyntaxique analyseurSyntaxique = new AnalyseurSyntaxique(analyseurLexical, reporter);

            // Exécution de l'analyse
            boolean success = analyseurSyntaxique.analyser();

            // Ligne 84 : Récupération de la liste des erreurs depuis l'ErrorReporter
            List<String> errors = reporter.getErrorMessages();

            // 4. Affichage du Résultat Final sur l'interface
            if (success) {
                outputArea.append("************************************************\n");
                outputArea.append(" COMPILATION RÉUSSIE : AUCUNE ERREUR TROUVÉE.\n");
                outputArea.append("************************************************\n");
            } else {
                outputArea.append(" ÉCHEC DE LA COMPILATION : " + errors.size() + " ERREUR(S) TROUVÉE(S).\n");
                outputArea.append("------------------------------------------------\n");

                // Affichage détaillé de chaque erreur sur l'interface
                for (int i = 0; i < errors.size(); i++) {
                    outputArea.append(String.format("[%d] %s%n", i + 1, errors.get(i)));
                }
                outputArea.append("------------------------------------------------\n");
            }

        } catch (Exception ex) {
            outputArea.append("--- ERREUR INTERNE DU COMPILATEUR ---\n");
            outputArea.append("Une erreur Java non gérée s'est produite : " + ex.getMessage() + "\n");
            ex.printStackTrace(); // Utile pour le débogage
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CompilerGUI());
    }
}