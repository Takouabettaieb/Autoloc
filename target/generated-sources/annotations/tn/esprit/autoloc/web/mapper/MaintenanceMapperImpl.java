package tn.esprit.autoloc.web.mapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.MaintenanceResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:40+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class MaintenanceMapperImpl implements MaintenanceMapper {

    @Override
    public MaintenanceResponse toResponse(Maintenance maintenance) {
        if ( maintenance == null ) {
            return null;
        }

        Long idVehicule = null;
        Long idMaintenance = null;
        LocalDate dateDebut = null;
        LocalDate dateFin = null;
        String description = null;

        idVehicule = maintenanceVehiculeIdVehicule( maintenance );
        idMaintenance = maintenance.getIdMaintenance();
        dateDebut = maintenance.getDateDebut();
        dateFin = maintenance.getDateFin();
        description = maintenance.getDescription();

        MaintenanceResponse maintenanceResponse = new MaintenanceResponse( idMaintenance, dateDebut, dateFin, description, idVehicule );

        return maintenanceResponse;
    }

    @Override
    public List<MaintenanceResponse> toResponseList(List<Maintenance> maintenances) {
        if ( maintenances == null ) {
            return null;
        }

        List<MaintenanceResponse> list = new ArrayList<MaintenanceResponse>( maintenances.size() );
        for ( Maintenance maintenance : maintenances ) {
            list.add( toResponse( maintenance ) );
        }

        return list;
    }

    private Long maintenanceVehiculeIdVehicule(Maintenance maintenance) {
        Vehicule vehicule = maintenance.getVehicule();
        if ( vehicule == null ) {
            return null;
        }
        return vehicule.getIdVehicule();
    }
}
