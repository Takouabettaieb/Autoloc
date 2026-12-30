package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.LongueDureeOffre;
import tn.esprit.autoloc.calcul.StandardOffre;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.calcul.WeekendOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository repository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IEquipementRepository equipementRepository;

    private VehiculeServiceImpl service;

    @BeforeEach
    void setUp() {
        Map<String, tn.esprit.autoloc.calcul.IOffreStrategy> strategies = Map.of(
                "standard", new StandardOffre(),
                "weekend", new WeekendOffre(),
                "longueDuree", new LongueDureeOffre());
        service = new VehiculeServiceImpl(repository, agenceRepository, equipementRepository, strategies);
    }

    private Vehicule valid() {
        return Vehicule.builder().immatriculation("1234TU100").marque("Toyota").modele("Yaris")
                .categorie(CategorieVehicule.CITADINE).tarifJournalier(new BigDecimal("100.00"))
                .statut(StatutVehicule.DISPONIBLE).build();
    }

    // ---------- check ----------

    @Test
    void checkAcceptsValidVehicule() {
        assertTrue(service.check(valid(), true));
    }

    @Test
    void checkRejectsNullAndMissingFields() {
        assertFalse(service.check(null, true));

        Vehicule v = valid();
        v.setImmatriculation(" ");
        assertFalse(service.check(v, true));

        v = valid();
        v.setMarque(null);
        assertFalse(service.check(v, true));

        v = valid();
        v.setModele("");
        assertFalse(service.check(v, true));

        v = valid();
        v.setCategorie(null);
        assertFalse(service.check(v, true));

        v = valid();
        v.setStatut(null);
        assertFalse(service.check(v, true));
    }

    @Test
    void checkRejectsMissingOrNonPositiveTarif() {
        Vehicule sansTarif = valid();
        sansTarif.setTarifJournalier(null);
        assertFalse(service.check(sansTarif, true));

        Vehicule tarifZero = valid();
        tarifZero.setTarifJournalier(BigDecimal.ZERO);
        assertFalse(service.check(tarifZero, true));
    }

    // ---------- generic CRUD behaviour ----------

    @Test
    void createSavesValidVehicule() {
        Vehicule v = valid();
        when(repository.save(v)).thenReturn(v);

        assertSame(v, service.create(v));
    }

    @Test
    void createRejectsInvalidVehicule() {
        Vehicule v = valid();
        v.setMarque(null);

        assertThrows(BusinessException.class, () -> service.create(v));
        verify(repository, never()).save(any());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Vehicule introuvable : 99", ex.getMessage());
    }

    @Test
    void updateCopiesFields() {
        Vehicule existing = valid();
        existing.setIdVehicule(1L);
        Agence agence = Agence.builder().idAgence(2L).build();
        Vehicule source = Vehicule.builder().immatriculation("9999TU1").marque("Isuzu").modele("DMax")
                .categorie(CategorieVehicule.SUV).tarifJournalier(new BigDecimal("150.00"))
                .statut(StatutVehicule.LOUE).agence(agence).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Vehicule result = service.update(1L, source);

        assertEquals("9999TU1", result.getImmatriculation());
        assertEquals("Isuzu", result.getMarque());
        assertEquals("DMax", result.getModele());
        assertEquals(CategorieVehicule.SUV, result.getCategorie());
        assertEquals(new BigDecimal("150.00"), result.getTarifJournalier());
        assertEquals(StatutVehicule.LOUE, result.getStatut());
        assertSame(agence, result.getAgence());
    }

    // ---------- Chapitre 8 : tarification ----------

    @Test
    void calculTarifStandardMultipliesDailyRate() {
        assertEquals(300.0, service.calculTarif(valid(), 3, VehiculeOffre.STANDARD), 0.001);
    }

    @Test
    void calculTarifWeekendAppliesTwentyPercentDiscount() {
        assertEquals(240.0, service.calculTarif(valid(), 3, VehiculeOffre.WEEKEND), 0.001);
    }

    @Test
    void calculTarifLongueDureeAppliesExtraDiscountAboveThreshold() {
        // 100 * 0.75 * 30 = 2250 > 2000 -> * 0.95
        assertEquals(2137.5, service.calculTarif(valid(), 30, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void calculTarifLongueDureeWithoutExtraDiscountBelowThreshold() {
        // 100 * 0.75 * 10 = 750
        assertEquals(750.0, service.calculTarif(valid(), 10, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void calculTarifRejectsNonPositiveDays() {
        Vehicule v = valid();

        assertThrows(BusinessException.class, () -> service.calculTarif(v, 0, VehiculeOffre.STANDARD));
        assertThrows(BusinessException.class, () -> service.calculTarif(v, -2, VehiculeOffre.STANDARD));
    }

    @Test
    void calculTarifRejectsUnsupportedOffer() {
        VehiculeServiceImpl limited = new VehiculeServiceImpl(repository, agenceRepository, equipementRepository,
                Map.of("standard", new StandardOffre()));
        Vehicule v = valid();

        BusinessException ex = assertThrows(BusinessException.class,
                () -> limited.calculTarif(v, 3, VehiculeOffre.WEEKEND));
        assertTrue(ex.getMessage().contains("Offre non supportee"));
    }

    // ---------- Chapitre 9 : affectation / desaffectation ----------

    @Test
    void desaffecterRemovesAgence() {
        Vehicule v = valid();
        v.setAgence(Agence.builder().idAgence(1L).build());
        when(repository.findById(1L)).thenReturn(Optional.of(v));

        Vehicule result = service.desaffecter(1L);

        assertNull(result.getAgence());
    }

    @Test
    void affecterAgenceSetsAgence() {
        Vehicule v = valid();
        Agence agence = Agence.builder().idAgence(2L).build();
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));

        Vehicule result = service.affecterAgence(1L, 2L);

        assertSame(agence, result.getAgence());
    }

    @Test
    void affecterAgenceThrowsWhenAgenceMissing() {
        when(repository.findById(1L)).thenReturn(Optional.of(valid()));
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.affecterAgence(1L, 99L));
        assertEquals("Agence introuvable : 99", ex.getMessage());
    }

    @Test
    void affecterEquipementLinksBothSidesOnlyOnce() {
        Vehicule v = valid();
        Equipement gps = Equipement.builder().idEquipement(5L).libelle("GPS").build();
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(gps));

        service.affecterEquipement(1L, 5L);
        Vehicule result = service.affecterEquipement(1L, 5L);

        assertEquals(1, gps.getVehicules().size());
        assertEquals(1, result.getEquipements().size());
        assertSame(gps, result.getEquipements().get(0));
    }

    @Test
    void affecterEquipementThrowsWhenEquipementMissing() {
        when(repository.findById(1L)).thenReturn(Optional.of(valid()));
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.affecterEquipement(1L, 99L));
        assertEquals("Equipement introuvable : 99", ex.getMessage());
    }

    // ---------- Chapitre 11 ----------

    @Test
    void findByTarifMinDelegatesToKeywordMethod() {
        List<Vehicule> vehicules = List.of(valid());
        BigDecimal tarif = new BigDecimal("80");
        when(repository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif)).thenReturn(vehicules);

        assertSame(vehicules, service.findByTarifMin(tarif));
    }

    @Test
    void findByImmatriculationReturnsVehicule() {
        Vehicule v = valid();
        when(repository.rechercherParImmatriculation("1234TU100")).thenReturn(Optional.of(v));

        assertSame(v, service.findByImmatriculation("1234TU100"));
    }

    @Test
    void findByImmatriculationThrowsWhenMissing() {
        when(repository.rechercherParImmatriculation("0000TU0")).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findByImmatriculation("0000TU0"));
        assertEquals("Vehicule introuvable avec immatriculation = '0000TU0'", ex.getMessage());
    }

    @Test
    void findByEffectifAgenceMinDelegatesToRepository() {
        List<Vehicule> vehicules = List.of(valid());
        when(repository.rechercherParEffectifAgenceMin(3)).thenReturn(vehicules);

        assertSame(vehicules, service.findByEffectifAgenceMin(3));
    }

    @Test
    void findAllMarquesDelegatesToRepository() {
        when(repository.findAllMarques()).thenReturn(List.of("Isuzu", "Toyota"));

        assertEquals(List.of("Isuzu", "Toyota"), service.findAllMarques());
    }

    @Test
    void findTarifSuperieurMoyenneDelegatesToRepository() {
        List<Vehicule> vehicules = List.of(valid());
        when(repository.rechercherTarifSuperieurMoyenne()).thenReturn(vehicules);

        assertSame(vehicules, service.findTarifSuperieurMoyenne());
    }

    @Test
    void ajouterVehiculeParDefautUsesCurrentDateInImmatriculation() {
        when(repository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));
        String aujourdhui = LocalDate.now(ZoneId.of("Africa/Tunis")).format(DateTimeFormatter.BASIC_ISO_DATE);

        Vehicule result = service.ajouterVehiculeParDefaut();

        assertTrue(result.getImmatriculation().matches("DEF\\d{14}"), result.getImmatriculation());
        assertTrue(result.getImmatriculation().startsWith("DEF" + aujourdhui), result.getImmatriculation());
        assertEquals(StatutVehicule.DISPONIBLE, result.getStatut());
        assertEquals(new BigDecimal("50.00"), result.getTarifJournalier());
        assertNull(result.getAgence());
        assertTrue(service.check(result, true));
    }
}
