package tn.esprit.autoloc.repository;

/** Chapitre 11 : projection d'une agence avec son nombre de vehicules. */
public record AgenceVehiculesDto(
        Long idAgence,
        String nom,
        String ville,
        long nbVehicules
) {}
