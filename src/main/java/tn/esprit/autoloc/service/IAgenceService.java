package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IGenericService;

public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
}
