package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class AgenceMapperImpl implements AgenceMapper {

    @Override
    public AgenceDto toDto(Agence agence) {
        if ( agence == null ) {
            return null;
        }

        Long idAgence = null;
        String nom = null;
        String ville = null;
        String adresse = null;
        String telephone = null;
        int effectif = 0;

        idAgence = agence.getIdAgence();
        nom = agence.getNom();
        ville = agence.getVille();
        adresse = agence.getAdresse();
        telephone = agence.getTelephone();
        effectif = agence.getEffectif();

        AgenceDto agenceDto = new AgenceDto( idAgence, nom, ville, adresse, telephone, effectif );

        return agenceDto;
    }

    @Override
    public Agence toEntity(AgenceDto dto) {
        if ( dto == null ) {
            return null;
        }

        Agence.AgenceBuilder agence = Agence.builder();

        agence.idAgence( dto.idAgence() );
        agence.nom( dto.nom() );
        agence.ville( dto.ville() );
        agence.adresse( dto.adresse() );
        agence.telephone( dto.telephone() );
        agence.effectif( dto.effectif() );

        return agence.build();
    }

    @Override
    public List<AgenceDto> toDtoList(List<Agence> agences) {
        if ( agences == null ) {
            return null;
        }

        List<AgenceDto> list = new ArrayList<AgenceDto>( agences.size() );
        for ( Agence agence : agences ) {
            list.add( toDto( agence ) );
        }

        return list;
    }
}
