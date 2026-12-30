package tn.esprit.autoloc.web.mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.AgenceSummary;
import tn.esprit.autoloc.web.dto.EquipementResponse;
import tn.esprit.autoloc.web.dto.VehiculeResponse;
import tn.esprit.autoloc.web.dto.VehiculeSummary;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class VehiculeMapperImpl implements VehiculeMapper {

    @Autowired
    private EquipementMapper equipementMapper;

    @Override
    public VehiculeResponse toResponse(Vehicule vehicule) {
        if ( vehicule == null ) {
            return null;
        }

        AgenceSummary agence = null;
        List<EquipementResponse> equipements = null;
        Long idVehicule = null;
        String immatriculation = null;
        String marque = null;
        String modele = null;
        CategorieVehicule categorie = null;
        BigDecimal tarifJournalier = null;
        StatutVehicule statut = null;

        agence = agenceToAgenceSummary( vehicule.getAgence() );
        equipements = equipementMapper.toResponseList( vehicule.getEquipements() );
        idVehicule = vehicule.getIdVehicule();
        immatriculation = vehicule.getImmatriculation();
        marque = vehicule.getMarque();
        modele = vehicule.getModele();
        categorie = vehicule.getCategorie();
        tarifJournalier = vehicule.getTarifJournalier();
        statut = vehicule.getStatut();

        VehiculeResponse vehiculeResponse = new VehiculeResponse( idVehicule, immatriculation, marque, modele, categorie, tarifJournalier, statut, agence, equipements );

        return vehiculeResponse;
    }

    @Override
    public VehiculeSummary toSummary(Vehicule vehicule) {
        if ( vehicule == null ) {
            return null;
        }

        List<EquipementResponse> equipements = null;
        Long idVehicule = null;
        String immatriculation = null;
        String marque = null;
        String modele = null;
        CategorieVehicule categorie = null;
        BigDecimal tarifJournalier = null;
        StatutVehicule statut = null;

        equipements = equipementMapper.toResponseList( vehicule.getEquipements() );
        idVehicule = vehicule.getIdVehicule();
        immatriculation = vehicule.getImmatriculation();
        marque = vehicule.getMarque();
        modele = vehicule.getModele();
        categorie = vehicule.getCategorie();
        tarifJournalier = vehicule.getTarifJournalier();
        statut = vehicule.getStatut();

        VehiculeSummary vehiculeSummary = new VehiculeSummary( idVehicule, immatriculation, marque, modele, categorie, tarifJournalier, statut, equipements );

        return vehiculeSummary;
    }

    @Override
    public List<VehiculeResponse> toResponseList(List<Vehicule> vehicules) {
        if ( vehicules == null ) {
            return null;
        }

        List<VehiculeResponse> list = new ArrayList<VehiculeResponse>( vehicules.size() );
        for ( Vehicule vehicule : vehicules ) {
            list.add( toResponse( vehicule ) );
        }

        return list;
    }

    @Override
    public List<VehiculeSummary> toSummaryList(List<Vehicule> vehicules) {
        if ( vehicules == null ) {
            return null;
        }

        List<VehiculeSummary> list = new ArrayList<VehiculeSummary>( vehicules.size() );
        for ( Vehicule vehicule : vehicules ) {
            list.add( toSummary( vehicule ) );
        }

        return list;
    }

    protected AgenceSummary agenceToAgenceSummary(Agence agence) {
        if ( agence == null ) {
            return null;
        }

        Long idAgence = null;
        String nom = null;
        String ville = null;
        String adresse = null;
        String telephone = null;
        int effectif = 0;

        idAgence = agence.getIdAgence();
        nom = agence.getNom();
        ville = agence.getVille();
        adresse = agence.getAdresse();
        telephone = agence.getTelephone();
        effectif = agence.getEffectif();

        AgenceSummary agenceSummary = new AgenceSummary( idAgence, nom, ville, adresse, telephone, effectif );

        return agenceSummary;
    }
}
