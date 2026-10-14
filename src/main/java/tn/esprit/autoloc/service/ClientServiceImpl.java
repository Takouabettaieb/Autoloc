package tn.esprit.autoloc.service;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.repository.IClientRepository;

@Service
public class ClientServiceImpl extends GenericServiceImpl<Client, Long> implements IClientService {

    public ClientServiceImpl(IClientRepository repository) {
        super(repository);
    }

    @Override
    protected String getEntityName() { return "Client"; }

    @Override
    protected Long getId(Client entity) { return entity.getIdClient(); }

    @Override
    protected void setFields(Client source, Client target) {
        BeanUtils.copyProperties(source, target, "idClient", "reservations");
    }

    @Override
    public boolean check(Client e, boolean isNew) {
        return e != null
                && Utils.isNotEmpty(e.getNom())
                && Utils.isNotEmpty(e.getPrenom());
    }
}