package tn.esprit.autoloc.web.mapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class ClientMapperImpl implements ClientMapper {

    @Override
    public ClientResponse toResponse(Client client) {
        if ( client == null ) {
            return null;
        }

        Long idClient = null;
        String nom = null;
        String prenom = null;
        String email = null;
        String telephone = null;
        String numPermis = null;
        LocalDate dateInscription = null;

        idClient = client.getIdClient();
        nom = client.getNom();
        prenom = client.getPrenom();
        email = client.getEmail();
        telephone = client.getTelephone();
        numPermis = client.getNumPermis();
        dateInscription = client.getDateInscription();

        ClientResponse clientResponse = new ClientResponse( idClient, nom, prenom, email, telephone, numPermis, dateInscription );

        return clientResponse;
    }

    @Override
    public List<ClientResponse> toResponseList(List<Client> clients) {
        if ( clients == null ) {
            return null;
        }

        List<ClientResponse> list = new ArrayList<ClientResponse>( clients.size() );
        for ( Client client : clients ) {
            list.add( toResponse( client ) );
        }

        return list;
    }
}
