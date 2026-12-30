package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Chapitre 11 : ressource introuvable pour n'importe quel attribut et n'importe quelle valeur.
     * Exemple : new ResourceNotFoundException("Agence", "nom", "Agence Lac")
     * donne "Agence introuvable avec nom = 'Agence Lac'".
     */
    public ResourceNotFoundException(String ressource, String attribut, Object valeur) {
        super(ressource + " introuvable avec " + attribut + " = '" + valeur + "'");
    }
}
