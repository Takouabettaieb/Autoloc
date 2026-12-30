package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.LogCapture;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.repository.AgenceEffectifDto;
import tn.esprit.autoloc.repository.AgenceVehiculesDto;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;
    @Mock
    private IVehiculeService vehiculeService;
    @Mock
    private IEmployeService employeService;

    private AgenceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AgenceServiceImpl(repository, vehiculeService, employeService);
    }

    private Agence valid() {
        return Agence.builder().idAgence(1L).nom("Agence Lac").ville("Tunis")
                .adresse("Berges du Lac").telephone("71000111").build();
    }

    // ---------- check / generic behaviour ----------

    @Test
    void checkAcceptsValidAgence() {
        assertTrue(service.check(valid(), true));
    }

    @Test
    void checkRejectsNullAndMissingFields() {
        assertFalse(service.check(null, true));

        Agence sansNom = valid();
        sansNom.setNom(null);
        assertFalse(service.check(sansNom, true));

        Agence sansVille = valid();
        sansVille.setVille(" ");
        assertFalse(service.check(sansVille, true));

        Agence sansAdresse = valid();
        sansAdresse.setAdresse("");
        assertFalse(service.check(sansAdresse, true));
    }

    @Test
    void createRejectsAgenceWithId() {
        Agence agence = valid();
        assertThrows(IllegalArgumentException.class, () -> service.create(agence));
        verify(repository, never()).save(any());
    }

    @Test
    void createSavesAgenceWithoutId() {
        Agence a = valid();
        a.setIdAgence(null);
        when(repository.save(a)).thenReturn(a);

        assertSame(a, service.create(a));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Agence introuvable : 99", ex.getMessage());
    }

    @Test
    void updateCopiesFieldsButNotEffectif() {
        Agence existing = valid();
        existing.setEffectif(7);
        Agence source = Agence.builder().nom("Agence Sfax").ville("Sfax").adresse("Route Gabes").telephone("74000222").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Agence result = service.update(1L, source);

        assertEquals("Agence Sfax", result.getNom());
        assertEquals("Sfax", result.getVille());
        assertEquals("Route Gabes", result.getAdresse());
        assertEquals("74000222", result.getTelephone());
        assertEquals(7, result.getEffectif());
    }

    @Test
    void hasVehiculesReflectsVehiculeList() {
        Agence pleine = valid();
        pleine.getVehicules().add(new Vehicule());
        when(repository.findById(1L)).thenReturn(Optional.of(pleine));

        assertTrue(service.hasVehicules(1L));
    }

    // ---------- Chapitre 8 : simulation ----------

    @Test
    void simulerSumsTarifsOfAllVehiculesAndBuildsReport() {
        Agence agence = valid();
        Vehicule v1 = new Vehicule();
        Vehicule v2 = new Vehicule();
        agence.getVehicules().add(v1);
        agence.getVehicules().add(v2);
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeService.calculTarif(v1, 5, VehiculeOffre.WEEKEND)).thenReturn(100.0);
        when(vehiculeService.calculTarif(v2, 5, VehiculeOffre.WEEKEND)).thenReturn(60.0);

        String rapport = service.simuler(1L, 5, VehiculeOffre.WEEKEND);

        assertEquals("""
                Agence #1 - Agence Lac - Tel : 71000111
                Simulation : 5 jour(s), offre WEEKEND
                Total des tarifs : 160.00 TND""", rapport);
    }

    @Test
    void simulerPropagatesBusinessExceptionFromVehiculeService() {
        Agence agence = valid();
        Vehicule v = new Vehicule();
        agence.getVehicules().add(v);
        when(repository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeService.calculTarif(v, 0, VehiculeOffre.STANDARD))
                .thenThrow(new BusinessException("Le nombre de jours doit etre positif"));

        assertThrows(BusinessException.class, () -> service.simuler(1L, 0, VehiculeOffre.STANDARD));
    }

    // ---------- Chapitre 9 : agence + employes ----------

    @Test
    void updateAvecEmployesCreatesEmployesAndUpdatesEffectif() {
        Agence existing = valid();
        Agence source = Agence.builder().nom("Agence Lac 2").ville("Tunis").adresse("Berges").telephone("71000999").build();
        Employe e1 = Employe.builder().nom("Gharbi").prenom("Ahmed").role(RoleEmploye.AGENT).build();
        Employe e2 = Employe.builder().nom("Saidi").prenom("Mona").role(RoleEmploye.MANAGER).build();
        source.getEmployes().add(e1);
        source.getEmployes().add(e2);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence result = service.updateAvecEmployes(1L, source);

        assertSame(existing, result);
        assertEquals("Agence Lac 2", result.getNom());
        assertEquals(2, result.getEffectif());
        assertEquals(2, result.getEmployes().size());
        assertSame(existing, e1.getAgence());
        assertSame(existing, e2.getAgence());
        verify(employeService, times(2)).create(any(Employe.class));
    }

    @Test
    void updateAvecEmployesWithoutEmployesSetsEffectifToZero() {
        Agence existing = valid();
        existing.setEffectif(4);
        Agence source = Agence.builder().nom("Agence Lac").ville("Tunis").adresse("Berges").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence result = service.updateAvecEmployes(1L, source);

        assertEquals(0, result.getEffectif());
        verify(employeService, never()).create(any());
    }

    // ---------- Chapitre 12 : rapport periodique ----------

    @Test
    void controlerEffectifReportsOnlyIncoherentAgences() {
        when(repository.findAllWithNbEmployes()).thenReturn(List.of(
                new AgenceEffectifDto(1L, "Agence Lac", 2, 2),
                new AgenceEffectifDto(2L, "Agence Sfax", 3, 1)));

        try (LogCapture logs = LogCapture.of(AgenceLoggerReporter.class)) {
            service.controlerEffectif();

            assertEquals(List.of(
                    "Controle de l'effectif des agences",
                    "\nIncoherence - Agence #2 (Agence Sfax) : effectif = 3, nombre d'employes = 1"),
                    logs.messages());
        }
    }

    @Test
    void controlerEffectifOnlyLogsHeaderWhenAllCoherent() {
        when(repository.findAllWithNbEmployes()).thenReturn(List.of(
                new AgenceEffectifDto(1L, "Agence Lac", 0, 0)));

        try (LogCapture logs = LogCapture.of(AgenceLoggerReporter.class)) {
            service.controlerEffectif();

            assertEquals(List.of("Controle de l'effectif des agences"), logs.messages());
        }
    }

    // ---------- Chapitre 11 : recherches ----------

    @Test
    void findByNomReturnsUniqueAgence() {
        Agence agence = valid();
        when(repository.findByNom("Agence Lac")).thenReturn(List.of(agence));

        assertSame(agence, service.findByNom("Agence Lac"));
    }

    @Test
    void findByNomThrowsNotFoundWhenNoAgence() {
        when(repository.findByNom("Inconnue")).thenReturn(List.of());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findByNom("Inconnue"));
        assertEquals("Agence introuvable avec nom = 'Inconnue'", ex.getMessage());
    }

    @Test
    void findByNomThrowsMultipleChoicesWhenSeveralAgences() {
        when(repository.findByNom("Agence Lac")).thenReturn(List.of(valid(), valid()));

        MultipleChoicesException ex =
                assertThrows(MultipleChoicesException.class, () -> service.findByNom("Agence Lac"));
        assertEquals("2 resultats Agence trouves avec nom = 'Agence Lac' : un seul etait attendu", ex.getMessage());
    }

    @Test
    void findByAdresseDelegatesToContainingIgnoreCase() {
        List<Agence> agences = List.of(valid());
        when(repository.findByAdresseContainingIgnoreCase("lac")).thenReturn(agences);

        assertSame(agences, service.findByAdresse("lac"));
    }

    @Test
    void findAllWithNbVehiculesDelegatesToRepository() {
        List<AgenceVehiculesDto> dtos = List.of(new AgenceVehiculesDto(1L, "Agence Lac", "Tunis", 2));
        when(repository.findAllWithNbVehicules()).thenReturn(dtos);

        assertSame(dtos, service.findAllWithNbVehicules());
    }
}
