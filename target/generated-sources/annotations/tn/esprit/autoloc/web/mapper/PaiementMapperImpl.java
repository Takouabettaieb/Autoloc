package tn.esprit.autoloc.web.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class PaiementMapperImpl implements PaiementMapper {

    @Override
    public PaiementResponse toResponse(Paiement paiement) {
        if ( paiement == null ) {
            return null;
        }

        Long idContrat = null;
        Long idPaiement = null;
        BigDecimal montant = null;
        LocalDate datePaiement = null;
        ModePaiement modePaiement = null;

        idContrat = paiementContratIdContrat( paiement );
        idPaiement = paiement.getIdPaiement();
        montant = paiement.getMontant();
        datePaiement = paiement.getDatePaiement();
        modePaiement = paiement.getModePaiement();

        PaiementResponse paiementResponse = new PaiementResponse( idPaiement, montant, datePaiement, modePaiement, idContrat );

        return paiementResponse;
    }

    @Override
    public List<PaiementResponse> toResponseList(List<Paiement> paiements) {
        if ( paiements == null ) {
            return null;
        }

        List<PaiementResponse> list = new ArrayList<PaiementResponse>( paiements.size() );
        for ( Paiement paiement : paiements ) {
            list.add( toResponse( paiement ) );
        }

        return list;
    }

    private Long paiementContratIdContrat(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        if ( contrat == null ) {
            return null;
        }
        return contrat.getIdContrat();
    }
}
