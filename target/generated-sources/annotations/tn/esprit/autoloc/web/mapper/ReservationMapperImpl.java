package tn.esprit.autoloc.web.mapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class ReservationMapperImpl implements ReservationMapper {

    @Override
    public ReservationResponse toResponse(Reservation reservation) {
        if ( reservation == null ) {
            return null;
        }

        Long idClient = null;
        Long idVehicule = null;
        Long idContrat = null;
        Long idReservation = null;
        LocalDate dateDebut = null;
        LocalDate dateFin = null;
        StatutReservation statut = null;

        idClient = reservationClientIdClient( reservation );
        idVehicule = reservationVehiculeIdVehicule( reservation );
        idContrat = reservationContratIdContrat( reservation );
        idReservation = reservation.getIdReservation();
        dateDebut = reservation.getDateDebut();
        dateFin = reservation.getDateFin();
        statut = reservation.getStatut();

        ReservationResponse reservationResponse = new ReservationResponse( idReservation, dateDebut, dateFin, statut, idClient, idVehicule, idContrat );

        return reservationResponse;
    }

    @Override
    public List<ReservationResponse> toResponseList(List<Reservation> reservations) {
        if ( reservations == null ) {
            return null;
        }

        List<ReservationResponse> list = new ArrayList<ReservationResponse>( reservations.size() );
        for ( Reservation reservation : reservations ) {
            list.add( toResponse( reservation ) );
        }

        return list;
    }

    private Long reservationClientIdClient(Reservation reservation) {
        Client client = reservation.getClient();
        if ( client == null ) {
            return null;
        }
        return client.getIdClient();
    }

    private Long reservationVehiculeIdVehicule(Reservation reservation) {
        Vehicule vehicule = reservation.getVehicule();
        if ( vehicule == null ) {
            return null;
        }
        return vehicule.getIdVehicule();
    }

    private Long reservationContratIdContrat(Reservation reservation) {
        Contrat contrat = reservation.getContrat();
        if ( contrat == null ) {
            return null;
        }
        return contrat.getIdContrat();
    }
}
