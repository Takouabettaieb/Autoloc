package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceVehiculesDto;

import java.util.List;

/** Chapitre 11 : recherches sur les agences (interface separee, ISP). */
public interface IAgenceRechercheService {

    /**
     * Agence dont le nom est exactement celui fourni.
     * ResourceNotFoundException si aucune, MultipleChoicesException si plusieurs.
     */
    Agence findByNom(String nom);

    /** Agences dont l'adresse contient le texte fourni. */
    List<Agence> findByAdresse(String partieAdresse);

    /** Agences avec leur nombre de vehicules. */
    List<AgenceVehiculesDto> findAllWithNbVehicules();
}
