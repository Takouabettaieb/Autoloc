package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /** Chapitre 11 (JPQL) : contrats signes pendant l'annee en cours. */
    @Query("SELECT c FROM Contrat c "
            + "WHERE YEAR(c.dateSignature) = YEAR(CURRENT_DATE) "
            + "ORDER BY c.dateSignature")
    List<Contrat> rechercherSignesAnneeEnCours();
}
