package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /** Chapitre 12 : toutes les agences avec leur effectif et leur nombre reel d'employes. */
    @Query("SELECT new tn.esprit.autoloc.repository.AgenceEffectifDto("
            + "a.idAgence, a.nom, a.effectif, COUNT(e)) "
            + "FROM Agence a LEFT JOIN a.employes e "
            + "GROUP BY a.idAgence, a.nom, a.effectif")
    List<AgenceEffectifDto> findAllWithNbEmployes();

    // ---------- Chapitre 11 : JPA Keywords ----------

    /**
     * Agences dont le nom est exactement celui fourni.
     * Une liste (et non un Optional) : le service distingue 0, 1 ou plusieurs resultats.
     */
    List<Agence> findByNom(String nom);

    /** Agences dont l'adresse contient le texte fourni (sans tenir compte de la casse). */
    List<Agence> findByAdresseContainingIgnoreCase(String adresse);

    // ---------- Chapitre 11 : JPQL ----------

    /** Chaque agence avec son nombre de vehicules (0 compris grace au LEFT JOIN). */
    @Query("SELECT new tn.esprit.autoloc.repository.AgenceVehiculesDto("
            + "a.idAgence, a.nom, a.ville, COUNT(v)) "
            + "FROM Agence a LEFT JOIN a.vehicules v "
            + "GROUP BY a.idAgence, a.nom, a.ville "
            + "ORDER BY a.idAgence")
    List<AgenceVehiculesDto> findAllWithNbVehicules();
}
