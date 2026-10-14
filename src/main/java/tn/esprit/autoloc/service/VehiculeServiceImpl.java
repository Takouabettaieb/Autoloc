package tn.esprit.autoloc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.GenericServiceImpl;
import tn.esprit.autoloc.service.IVehiculeService;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    public VehiculeServiceImpl(IVehiculeRepository repository) {
        super(repository);
    }

    @Override
    protected String getEntityName() { return "Vehicule"; }

    @Override
    protected Long getId(Vehicule entity) { return entity.getIdVehicule(); }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        // copie de tous les champs sauf l'identifiant et les collections d'associations
        BeanUtils.copyProperties(source, target, "idVehicule", "reservations", "maintenances", "equipements");
    }

    @Override
    public boolean check(Vehicule e, boolean isNew) {
        return e != null
                && Utils.isNotEmpty(e.getImmatriculation())
                && Utils.isNotEmpty(e.getMarque())
                && Utils.isNotEmpty(e.getModele())
                && e.getCategorie() != null
                && e.getTarifJournalier() != null
                && e.getStatut() != null;
    }
}
