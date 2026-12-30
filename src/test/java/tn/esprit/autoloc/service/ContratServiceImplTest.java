package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.BusinessException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository repository;

    private ContratServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ContratServiceImpl(repository);
    }

    private Contrat valid() {
        return Contrat.builder().dateSignature(LocalDate.of(2026, 2, 10)).montantTotal(new BigDecimal("450.00")).valide(true).build();
    }

    // ---------- check ----------

    @Test
    void checkAcceptsValidEntity() {
        assertTrue(service.check(valid(), true));
    }

    @Test
    void checkRejectsNull() {
        assertFalse(service.check(null, true));
    }

    @Test
    void checkRejectsMissingDateSignature() {
        Contrat e = valid();
        e.setDateSignature(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsMissingMontant() {
        Contrat e = valid();
        e.setMontantTotal(null);

        assertFalse(service.check(e, true));
    }

    @Test
    void checkRejectsNegativeMontant() {
        Contrat e = valid();
        e.setMontantTotal(new BigDecimal("-1"));

        assertFalse(service.check(e, true));
    }

    @Test
    void checkAcceptsZeroMontant() {
        Contrat e = valid();
        e.setMontantTotal(BigDecimal.ZERO);

        assertTrue(service.check(e, true));
    }

    // ---------- create ----------

    @Test
    void createSavesValidEntity() {
        Contrat e = valid();
        when(repository.save(e)).thenReturn(e);

        assertSame(e, service.create(e));
        verify(repository).save(e);
    }

    @Test
    void createRejectsEntityWithId() {
        Contrat e = valid();
        e.setIdContrat(5L);

        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInvalidEntity() {
        Contrat e = valid();
        e.setDateSignature(null);

        assertThrows(BusinessException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    // ---------- find ----------

    @Test
    void findByIdReturnsEntity() {
        Contrat e = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.findById(1L));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
        assertEquals("Contrat introuvable : 99", ex.getMessage());
    }

    @Test
    void findAllReturnsRepositoryContent() {
        List<Contrat> all = List.of(valid(), valid());
        when(repository.findAll()).thenReturn(all);

        assertEquals(2, service.findAll().size());
    }

    // ---------- update ----------

    @Test
    void updateCopiesFieldsOnExistingEntity() {
        Contrat existing = valid();
        existing.setIdContrat(1L);
        Contrat source = Contrat.builder().dateSignature(LocalDate.of(2026, 4, 1)).montantTotal(new BigDecimal("900.00")).valide(false).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Contrat result = service.update(1L, source);

        assertSame(existing, result);
        assertEquals(LocalDate.of(2026, 4, 1), existing.getDateSignature());
        assertEquals(new BigDecimal("900.00"), existing.getMontantTotal());
        assertFalse(existing.isValide());
    }

    @Test
    void updateRejectsInvalidEntity() {
        Contrat existing = valid();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        Contrat e = valid();
        e.setDateSignature(null);

        assertThrows(BusinessException.class, () -> service.update(1L, e));
        verify(repository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void deleteByIdDeletesWhenEntityExists() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
        verify(repository, never()).deleteById(any());
    }

    // ---------- Chapitre 11 ----------

    @Test
    void findSignesAnneeEnCoursDelegatesToRepository() {
        List<Contrat> contrats = List.of(valid());
        when(repository.rechercherSignesAnneeEnCours()).thenReturn(contrats);

        assertSame(contrats, service.findSignesAnneeEnCours());
    }
}
