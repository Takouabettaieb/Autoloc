package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {

    double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre);

    Vehicule desaffecter(Long idVehicule);

    Vehicule affecterAgence(Long idVehicule, Long idAgence);

    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    // ---------- Chapitre 11 ----------

    /** Vehicules dont le tarif journalier est >= tarifMin, du plus cher au moins cher. */
    List<Vehicule> findByTarifMin(BigDecimal tarifMin);

    /** Vehicule par immatriculation ; ResourceNotFoundException s'il est introuvable. */
    Vehicule findByImmatriculation(String immatriculation);

    /** Vehicules dont l'agence a un effectif >= effectifMin. */
    List<Vehicule> findByEffectifAgenceMin(int effectifMin);

    /** Liste des marques (sans doublon). */
    List<String> findAllMarques();

    /** Vehicules dont le tarif journalier depasse la moyenne, du plus cher au moins cher. */
    List<Vehicule> findTarifSuperieurMoyenne();

    /** Ajoute un vehicule par defaut dont l'immatriculation contient la date en cours. */
    Vehicule ajouterVehiculeParDefaut();
}
