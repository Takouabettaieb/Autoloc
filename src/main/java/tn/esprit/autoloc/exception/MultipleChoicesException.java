package tn.esprit.autoloc.exception;

/**
 * Chapitre 11 : une recherche qui devait donner un seul resultat en a trouve plusieurs.
 * Traitee globalement avec le statut HTTP 300 (Multiple Choices).
 */
public class MultipleChoicesException extends RuntimeException {

    public MultipleChoicesException(String message) {
        super(message);
    }

    /**
     * Exemple : new MultipleChoicesException("Agence", "nom", "Agence Lac", 2)
     * donne "2 resultats Agence trouves avec nom = 'Agence Lac' : un seul etait attendu".
     */
    public MultipleChoicesException(String ressource, String attribut, Object valeur, long nbResultats) {
        super(nbResultats + " resultats " + ressource + " trouves avec " + attribut + " = '" + valeur
                + "' : un seul etait attendu");
    }
}
