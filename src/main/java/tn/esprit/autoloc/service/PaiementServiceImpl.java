package tn.esprit.autoloc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IPaiementRepository;

/** Service en lecture seule : seules findById et findAll sont autorisées. */
@Service
public class PaiementServiceImpl extends GenericServiceImpl<Paiement, Long> implements IPaiementService {

    public PaiementServiceImpl(IPaiementRepository repository) {
        super(repository);
    }

    @Override
    protected String getEntityName() { return "Paiement"; }

    @Override
    protected Long getId(Paiement entity) { return entity.getIdPaiement(); }

    @Override
    protected void setFields(Paiement source, Paiement target) {
        BeanUtils.copyProperties(source, target, "idPaiement");
    }

    @Override
    public Paiement create(Paiement entity) {
        throw new UnsupportedOperationException("Paiement est en lecture seule");
    }

    @Override
    public Paiement update(Long id, Paiement entity) {
        throw new UnsupportedOperationException("Paiement est en lecture seule");
    }

    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Paiement est en lecture seule");
    }
}
