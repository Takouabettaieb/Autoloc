package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.AgenceEffectifDto;
import tn.esprit.autoloc.repository.AgenceVehiculesDto;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Locale;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService, IAgenceSimulationService, IAgenceEmployeService, IAgenceRechercheService {

    private final IAgenceRepository agenceRepository;
    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository repository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(repository);
        this.agenceRepository = repository;
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence entity) {
        return entity.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence e, boolean isNew) {
        return e != null
                && Utils.isNotEmpty(e.getNom())
                && Utils.isNotEmpty(e.getVille())
                && Utils.isNotEmpty(e.getAdresse());
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    // ---------- Chapitre 8 : simulation ----------

    @Override
    @ReportBehavior(type = ReportType.STRING)
    public String simuler(Long idAgence, int nbJours, VehiculeOffre offre) {
        Agence agence = findById(idAgence);
        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }
        String entete = "Agence #" + agence.getIdAgence()
                + " - " + agence.getNom()
                + " - Tel : " + agence.getTelephone()
                + "\nSimulation : " + nbJours + " jour(s), offre " + offre;
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader(entete);
        reporter.putTarif("\nTotal des tarifs : " + String.format(Locale.US, "%.2f", total) + " TND");
        return reporter.getString();
    }

    // ---------- Chapitre 9 : agence + employes ----------

    @Override
    // @Transactional   // <-- A decommenter a l'etape 17 pour corriger l'incoherence
    public Agence updateAvecEmployes(Long idAgence, Agence agence) {
        Agence updated = update(idAgence, agence);                 // 1. mise a jour de l'agence
        for (Employe employe : agence.getEmployes()) {
            updated.addEmploye(employe);                           // symetrie agence <-> employe
            employeService.create(employe);                        // 2. insertion via le service des employes
        }
        updated.setEffectif(agence.getEmployes().size());          // 3. mise a jour de l'effectif
        return repository.save(updated);
    }

    // ---------- Chapitre 12 : rapport periodique ----------

    @Override
    @Scheduled(fixedRate = 15_000)   // toutes les 15 secondes
    @ReportBehavior(type = ReportType.LOGGER)
    public void controlerEffectif() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("Controle de l'effectif des agences");
        for (AgenceEffectifDto agence : agenceRepository.findAllWithNbEmployes()) {
            if (!agence.estCoherent()) {
                reporter.putEffectif(agence.messageIncoherence());
            }
        }
    }

    // ---------- Chapitre 11 : recherches ----------

    @Override
    public Agence findByNom(String nom) {
        List<Agence> agences = agenceRepository.findByNom(nom);
        if (agences.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "nom", nom);
        }
        if (agences.size() > 1) {
            throw new MultipleChoicesException(getEntityName(), "nom", nom, agences.size());
        }
        return agences.get(0);
    }

    @Override
    public List<Agence> findByAdresse(String partieAdresse) {
        return agenceRepository.findByAdresseContainingIgnoreCase(partieAdresse);
    }

    @Override
    public List<AgenceVehiculesDto> findAllWithNbVehicules() {
        return agenceRepository.findAllWithNbVehicules();
    }
}
