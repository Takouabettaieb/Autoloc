package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // ---------- Chapitre 11 : JPA Keywords ----------

    /** Vehicules dont le tarif journalier est >= tarif, du plus cher au moins cher. */
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarif);

    // ---------- Chapitre 11 : JPQL ----------

    /** Vehicule par immatriculation (unique en base). */
    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immatriculation")
    Optional<Vehicule> rechercherParImmatriculation(@Param("immatriculation") String immatriculation);

    /** Vehicules dont l'agence a un effectif >= effectifMin. */
    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectifMin ORDER BY v.idVehicule")
    List<Vehicule> rechercherParEffectifAgenceMin(@Param("effectifMin") int effectifMin);

    /** Liste des marques, sans doublon, par ordre alphabetique. */
    @Query("SELECT DISTINCT v.marque FROM Vehicule v ORDER BY v.marque")
    List<String> findAllMarques();

    /** Vehicules dont le tarif journalier est strictement superieur a la moyenne, du plus cher au moins cher. */
    @Query("SELECT v FROM Vehicule v "
            + "WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) "
            + "ORDER BY v.tarifJournalier DESC")
    List<Vehicule> rechercherTarifSuperieurMoyenne();
}
