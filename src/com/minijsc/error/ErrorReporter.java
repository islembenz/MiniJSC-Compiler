package com.minijsc.error;

import java.util.ArrayList;
import java.util.List;

public class ErrorReporter {

    private final List<String> errorMessages = new ArrayList<>();
    private boolean hasErrors = false;

    public void report(String message) {
        errorMessages.add(message);
        hasErrors = true;
    }

    public void displayReport() {
        System.out.println("\n=============================================");
        if (!hasErrors) {
            System.out.println("ANALYSE TERMINÉE : AUCUNE ERREUR trouvée.");
        } else {
            System.out.printf("ANALYSE TERMINÉE : %d ERREUR(S) trouvée(s).%n", errorMessages.size());
            System.out.println("--- RÉCAPITULATIF DES ERREURS ---");
            for (int i = 0; i < errorMessages.size(); i++) {
                System.out.printf("[%d] %s%n", i + 1, errorMessages.get(i));
            }
        }
        System.out.println("=============================================");
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }

    public boolean hasErrors() {
        return hasErrors;
    }
}
