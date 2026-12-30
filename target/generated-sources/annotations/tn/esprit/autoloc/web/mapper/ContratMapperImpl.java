package tn.esprit.autoloc.web.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class ContratMapperImpl implements ContratMapper {

    @Autowired
    private PaiementMapper paiementMapper;

    @Override
    public ContratResponse toResponse(Contrat contrat) {
        if ( contrat == null ) {
            return null;
        }

        Long idReservation = null;
        List<PaiementResponse> paiements = null;
        Long idContrat = null;
        LocalDate dateSignature = null;
        BigDecimal montantTotal = null;
        boolean valide = false;

        idReservation = contratReservationIdReservation( contrat );
        paiements = paiementMapper.toResponseList( contrat.getPaiements() );
        idContrat = contrat.getIdContrat();
        dateSignature = contrat.getDateSignature();
        montantTotal = contrat.getMontantTotal();
        valide = contrat.isValide();

        ContratResponse contratResponse = new ContratResponse( idContrat, dateSignature, montantTotal, valide, idReservation, paiements );

        return contratResponse;
    }

    @Override
    public List<ContratResponse> toResponseList(List<Contrat> contrats) {
        if ( contrats == null ) {
            return null;
        }

        List<ContratResponse> list = new ArrayList<ContratResponse>( contrats.size() );
        for ( Contrat contrat : contrats ) {
            list.add( toResponse( contrat ) );
        }

        return list;
    }

    private Long contratReservationIdReservation(Contrat contrat) {
        Reservation reservation = contrat.getReservation();
        if ( reservation == null ) {
            return null;
        }
        return reservation.getIdReservation();
    }
}
