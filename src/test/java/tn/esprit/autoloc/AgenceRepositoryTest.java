package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
class AgenceRepositoryTest {

    @Autowired
    private AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    // Chapitre 5, étape 12 : le type est l'interface du service
    @Autowired
    private IAgenceService agenceService;

    // ---------- Ajout (chapitre 4) ----------

    private void addAgence(CrudRepository<Agence, Long> repository) {
        int suffixe = Math.abs((int) System.currentTimeMillis() % 100000);

        Agence agence = Agence.builder()
                .nom("Agence ariana")
                .ville("Tunis")
                .adresse("Rue Hedi")
                .telephone("71585874")
                .build();

        Vehicule v1 = Vehicule.builder()
                .immatriculation("785414TU96" + suffixe)
                .marque("Isuzu").modele("DMax")
                .categorie(CategorieVehicule.SUV)
                .tarifJournalier(new BigDecimal("100.00"))
                .statut(StatutVehicule.MAINTENANCE)
                .build();
        Vehicule v2 = Vehicule.builder()
                .immatriculation("785414TU95" + suffixe)
                .marque("Toyota").modele("Yaris")
                .categorie(CategorieVehicule.UTILITAIRE)
                .tarifJournalier(new BigDecimal("80.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build();

        v1.setAgence(agence);
        v2.setAgence(agence);
        agence.getVehicules().add(v1);
        agence.getVehicules().add(v2);

        repository.save(agence);
    }

    @Test
    void basicAddAgence() {
        addAgence(basicAgenceRepository);
    }

    @Test
    void fullAddAgence() {
        addAgence(fullAgenceRepository);
    }

    // ---------- Chargement (chapitre 4) ----------

    private void loadAgence(CrudRepository<Agence, Long> repository, String typeDepot) {
        StringBuilder sb = new StringBuilder("\n");
        sb.append("Depot utilise : ").append(typeDepot).append("\n");
        for (Agence a : repository.findAll()) {
            sb.append("Agence id=").append(a.getIdAgence())
                    .append(" | nom=").append(a.getNom())
                    .append(" | nb vehicules=").append(a.getVehicules().size()).append("\n");
            for (Vehicule v : a.getVehicules()) {
                sb.append("   - vehicule id=").append(v.getIdVehicule())
                        .append(" | immat=").append(v.getImmatriculation()).append("\n");
            }
        }
        fail(sb.toString());
    }

    @Test
    void basicLoadAgence() {
        loadAgence(basicAgenceRepository, "CrudRepository (basic)");
    }

    @Test
    void fullLoadAgence() {
        loadAgence(fullAgenceRepository, "JpaRepository (full)");
    }

    // ---------- Tri (chapitre 4) ----------

    @Test
    void loadSortedAgences() {
        List<Agence> agences = fullAgenceRepository.findAll(Sort.by(Sort.Direction.DESC, "idAgence"));

        StringBuilder sb = new StringBuilder("\n");
        for (Agence a : agences) {
            sb.append("Agence id=").append(a.getIdAgence())
                    .append(" | nom=").append(a.getNom())
                    .append(" | ville=").append(a.getVille()).append("\n");
        }
        fail(sb.toString());
    }

    // ---------- Pagination (chapitre 4) ----------

    @Test
    void loadPagedAgences() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "idAgence"));
        Page<Agence> page = fullAgenceRepository.findAll(pageable);

        StringBuilder sb = new StringBuilder("\n");
        sb.append("Nombre total de pages : ").append(page.getTotalPages()).append("\n");
        sb.append("Page en cours : ").append(page.getNumber()).append("\n");
        for (Agence a : page.getContent()) {
            sb.append("Agence id=").append(a.getIdAgence())
                    .append(" | nom=").append(a.getNom())
                    .append(" | ville=").append(a.getVille()).append("\n");
        }
        fail(sb.toString());
    }

    // ---------- Service (chapitre 5, étape 13) ----------

    @Test
    void createAgence() {
        Agence agence = Agence.builder()
                .nom("Agence Sfax")
                .ville("Sfax")
                .adresse("Avenue Hedi Chaker")
                .telephone("74000000")
                .build();

        Agence saved = agenceService.create(agence);

        assertNotNull(saved.getIdAgence());
    }
}

// Chapitre 5, étape 11 : annotation Bean la plus adaptée pour un accès aux données
@Repository
interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
}