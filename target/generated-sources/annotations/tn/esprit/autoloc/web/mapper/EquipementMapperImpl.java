package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class EquipementMapperImpl implements EquipementMapper {

    @Override
    public EquipementResponse toResponse(Equipement equipement) {
        if ( equipement == null ) {
            return null;
        }

        Long idEquipement = null;
        String libelle = null;

        idEquipement = equipement.getIdEquipement();
        libelle = equipement.getLibelle();

        EquipementResponse equipementResponse = new EquipementResponse( idEquipement, libelle );

        return equipementResponse;
    }

    @Override
    public List<EquipementResponse> toResponseList(List<Equipement> equipements) {
        if ( equipements == null ) {
            return null;
        }

        List<EquipementResponse> list = new ArrayList<EquipementResponse>( equipements.size() );
        for ( Equipement equipement : equipements ) {
            list.add( toResponse( equipement ) );
        }

        return list;
    }
}
