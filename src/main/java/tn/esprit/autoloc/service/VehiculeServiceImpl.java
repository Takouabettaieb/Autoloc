package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.IOffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    static final String PREFIXE_DEFAUT = "DEF";
    static final BigDecimal TARIF_DEFAUT = new BigDecimal("50.00");
    private static final ZoneId ZONE = ZoneId.of("Africa/Tunis");
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    // Spring injecte tous les beans IOffreStrategy : cle = nom du bean (standard, weekend, longueDuree)
    private final Map<String, IOffreStrategy> strategies;

    public VehiculeServiceImpl(IVehiculeRepository repository,
                               IAgenceRepository agenceRepository,
                               IEquipementRepository equipementRepository,
                               Map<String, IOffreStrategy> strategies) {
        super(repository);
        this.vehiculeRepository = repository;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
        this.strategies = strategies;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule entity) {
        return entity.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule e, boolean isNew) {
        return e != null
                && Utils.isNotEmpty(e.getImmatriculation())
                && Utils.isNotEmpty(e.getMarque())
                && Utils.isNotEmpty(e.getModele())
                && e.getCategorie() != null
                && e.getStatut() != null
                && e.getTarifJournalier() != null
                && e.getTarifJournalier().signum() > 0;
    }

    // ---------- Chapitre 8 : tarification ----------

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre) {
        if (nbJours <= 0) {
            throw new BusinessException("Le nombre de jours doit etre positif");
        }
        IOffreStrategy strategy = strategies.get(offre.getBeanName());
        if (strategy == null) {
            throw new BusinessException("Offre non supportee : " + offre);
        }
        return strategy.calculer(vehicule.getTarifJournalier().doubleValue(), nbJours);
    }

    // ---------- Chapitre 9 : affectation / desaffectation ----------

    @Override
    @Transactional
    public Vehicule desaffecter(Long idVehicule) {
        Vehicule vehicule = findById(idVehicule);
        vehicule.setAgence(null);
        return vehicule;
    }

    @Override
    @Transactional
    public Vehicule affecterAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + idAgence));
        vehicule.setAgence(agence);
        return vehicule;
    }

    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable : " + idEquipement));
        if (!equipement.getVehicules().contains(vehicule)) {
            equipement.getVehicules().add(vehicule);     // cote proprietaire (table de jointure)
            vehicule.getEquipements().add(equipement);   // cote inverse (coherence en memoire)
        }
        return vehicule;
    }

    // ---------- Chapitre 11 : JPA Keywords ----------

    @Override
    public List<Vehicule> findByTarifMin(BigDecimal tarifMin) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarifMin);
    }

    // ---------- Chapitre 11 : JPQL ----------

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        return vehiculeRepository.rechercherParImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), "immatriculation", immatriculation));
    }

    @Override
    public List<Vehicule> findByEffectifAgenceMin(int effectifMin) {
        return vehiculeRepository.rechercherParEffectifAgenceMin(effectifMin);
    }

    @Override
    public List<String> findAllMarques() {
        return vehiculeRepository.findAllMarques();
    }

    @Override
    public List<Vehicule> findTarifSuperieurMoyenne() {
        return vehiculeRepository.rechercherTarifSuperieurMoyenne();
    }

    @Override
    public Vehicule ajouterVehiculeParDefaut() {
        // ex. DEF20261209143005 : la date et l'heure en cours rendent l'immatriculation unique
        String immatriculation = PREFIXE_DEFAUT + LocalDateTime.now(ZONE).format(FORMAT_DATE);
        Vehicule vehicule = Vehicule.builder()
                .immatriculation(immatriculation)
                .marque("Defaut")
                .modele("Standard")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(TARIF_DEFAUT)
                .statut(StatutVehicule.DISPONIBLE)
                .build();
        return create(vehicule);
    }
}
