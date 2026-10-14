package tn.esprit.autoloc;

public final class Utils {

    private Utils() {
    }

    /** true si la chaîne est valide (non nulle et non vide) */
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}