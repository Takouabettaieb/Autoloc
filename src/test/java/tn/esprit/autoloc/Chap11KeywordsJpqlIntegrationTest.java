package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.AgenceVehiculesDto;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Chapitre 11 : JPA Keywords et JPQL, verifies sur une base H2 en memoire,
 * des depots jusqu'aux reponses HTTP (equivalent automatise des tests Postman).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:autoloc-chap11;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class Chap11KeywordsJpqlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private IAgenceRepository agenceRepository;
    @Autowired
    private IVehiculeRepository vehiculeRepository;
    @Autowired
    private IContratRepository contratRepository;

    private Agence lac;
    private Agence sfax;
    private Agence sousse;

    /*
     * Agence Lac    (effectif 5) : Isuzu 150, Toyota 80
     * Agence Sfax   (effectif 2) : Kia 120
     * Agence Sousse (effectif 0) : aucun vehicule
     * Sans agence                : Toyota 50
     * Moyenne des tarifs = (150 + 80 + 120 + 50) / 4 = 100
     */
    @BeforeEach
    void setUp() {
        lac = agenceRepository.save(agence("Agence Lac", "Les Berges du Lac", 5));
        sfax = agenceRepository.save(agence("Agence Sfax", "Route de Gabes", 2));
        sousse = agenceRepository.save(agence("Agence Sousse", "Avenue Bourguiba", 0));
        vehiculeRepository.save(vehicule("1111TU1", "Isuzu", "150.00", lac));
        vehiculeRepository.save(vehicule("2222TU2", "Toyota", "80.00", lac));
        vehiculeRepository.save(vehicule("3333TU3", "Kia", "120.00", sfax));
        vehiculeRepository.save(vehicule("4444TU4", "Toyota", "50.00", null));
    }

    private static Agence agence(String nom, String adresse, int effectif) {
        return Agence.builder().nom(nom).ville("Tunis").adresse(adresse).effectif(effectif).build();
    }

    private static Vehicule vehicule(String immatriculation, String marque, String tarif, Agence agence) {
        return Vehicule.builder().immatriculation(immatriculation).marque(marque).modele("Modele")
                .categorie(CategorieVehicule.BERLINE).tarifJournalier(new BigDecimal(tarif))
                .statut(StatutVehicule.DISPONIBLE).agence(agence).build();
    }

    private static Contrat contrat(LocalDate dateSignature) {
        return Contrat.builder().dateSignature(dateSignature).montantTotal(new BigDecimal("300.00")).valide(true).build();
    }

    // ---------- I. Recherche d'une agence par nom exact (3 cas) ----------

    @Test
    void findByNomReturnsAgenceWhenUnique() throws Exception {
        mockMvc.perform(get("/agences/recherche/nom").param("nom", "Agence Lac"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(lac.getIdAgence()))
                .andExpect(jsonPath("$.nom").value("Agence Lac"));
    }

    @Test
    void findByNomReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/agences/recherche/nom").param("nom", "Agence Inconnue"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Agence introuvable avec nom = 'Agence Inconnue'"));
    }

    @Test
    void findByNomReturns300WhenNotUnique() throws Exception {
        agenceRepository.save(agence("Agence Lac", "Lac 2", 1));

        mockMvc.perform(get("/agences/recherche/nom").param("nom", "Agence Lac"))
                .andExpect(status().isMultipleChoices())
                .andExpect(jsonPath("$.status").value(300))
                .andExpect(jsonPath("$.message").value(containsString("2 resultats Agence")));
    }

    @Test
    void findByNomReturns400WhenParameterMissing() throws Exception {
        mockMvc.perform(get("/agences/recherche/nom"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parametre manquant : nom"));
    }

    // ---------- I. Autres recherches par mots-cles ----------

    @Test
    void findByAdresseMatchesPartOfAddressIgnoringCase() throws Exception {
        mockMvc.perform(get("/agences/recherche/adresse").param("adresse", "LAC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom", contains("Agence Lac")));
    }

    @Test
    void findByTarifMinReturnsVehiculesSortedDescending() throws Exception {
        mockMvc.perform(get("/vehicules/tarif-min").param("tarif", "80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].immatriculation", contains("1111TU1", "3333TU3", "2222TU2")));
    }

    // ---------- II. JPQL ----------

    @Test
    void findByImmatriculationReturnsVehicule() throws Exception {
        mockMvc.perform(get("/vehicules/immatriculation/{immat}", "3333TU3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marque").value("Kia"))
                .andExpect(jsonPath("$.agence.nom").value("Agence Sfax"));
    }

    @Test
    void findByImmatriculationReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/vehicules/immatriculation/{immat}", "9999TU9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Vehicule introuvable avec immatriculation = '9999TU9'"));
    }

    @Test
    void findByEffectifAgenceMinKeepsOnlyVehiculesOfLargeAgences() throws Exception {
        mockMvc.perform(get("/vehicules/effectif-agence").param("min", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].immatriculation", contains("1111TU1", "2222TU2")));

        mockMvc.perform(get("/vehicules/effectif-agence").param("min", "2"))
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void findAllMarquesReturnsDistinctSortedBrands() throws Exception {
        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", contains("Isuzu", "Kia", "Toyota")));
    }

    @Test
    void findTarifSuperieurMoyenneReturnsVehiculesAboveAverageSortedDescending() throws Exception {
        mockMvc.perform(get("/vehicules/tarif-superieur-moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].immatriculation", contains("1111TU1", "3333TU3")));
    }

    @Test
    void findAllWithNbVehiculesCountsVehiculesOfEachAgence() throws Exception {
        assertEquals(List.of(
                        new AgenceVehiculesDto(lac.getIdAgence(), "Agence Lac", "Tunis", 2),
                        new AgenceVehiculesDto(sfax.getIdAgence(), "Agence Sfax", "Tunis", 1),
                        new AgenceVehiculesDto(sousse.getIdAgence(), "Agence Sousse", "Tunis", 0)),
                agenceRepository.findAllWithNbVehicules());

        mockMvc.perform(get("/agences/nb-vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nbVehicules", contains(2, 1, 0)));
    }

    @Test
    void ajouterVehiculeParDefautUsesCurrentDate() throws Exception {
        mockMvc.perform(post("/vehicules/defaut"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehicule").isNumber())
                .andExpect(jsonPath("$.immatriculation").value(matchesPattern("DEF\\d{14}")))
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"));
    }

    @Test
    void findSignesAnneeEnCoursIgnoresOtherYears() throws Exception {
        // H2 evalue CURRENT_DATE dans le fuseau de la JVM
        LocalDate aujourdhui = LocalDate.now(ZoneId.systemDefault());
        Contrat cetteAnnee = contratRepository.save(contrat(aujourdhui.withDayOfYear(1)));
        contratRepository.save(contrat(aujourdhui.minusYears(1)));
        contratRepository.save(contrat(aujourdhui.plusYears(1).withDayOfYear(1)));

        mockMvc.perform(get("/contrats/annee-en-cours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idContrat", contains(cetteAnnee.getIdContrat().intValue())));
    }
}
