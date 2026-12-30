package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

public interface IContratService extends IGenericService<Contrat, Long> {

    /** Chapitre 11 : contrats signes pendant l'annee en cours. */
    List<Contrat> findSignesAnneeEnCours();
}
