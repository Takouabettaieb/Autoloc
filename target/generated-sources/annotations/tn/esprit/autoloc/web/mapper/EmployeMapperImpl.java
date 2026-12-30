package tn.esprit.autoloc.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.web.dto.EmployeResponse;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-30T12:02:41+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 17.0.18 (Microsoft)"
)
@Component
public class EmployeMapperImpl implements EmployeMapper {

    @Override
    public EmployeResponse toResponse(Employe employe) {
        if ( employe == null ) {
            return null;
        }

        Long idAgence = null;
        Long idEmploye = null;
        String nom = null;
        String prenom = null;
        RoleEmploye role = null;

        idAgence = employeAgenceIdAgence( employe );
        idEmploye = employe.getIdEmploye();
        nom = employe.getNom();
        prenom = employe.getPrenom();
        role = employe.getRole();

        EmployeResponse employeResponse = new EmployeResponse( idEmploye, nom, prenom, role, idAgence );

        return employeResponse;
    }

    @Override
    public List<EmployeResponse> toResponseList(List<Employe> employes) {
        if ( employes == null ) {
            return null;
        }

        List<EmployeResponse> list = new ArrayList<EmployeResponse>( employes.size() );
        for ( Employe employe : employes ) {
            list.add( toResponse( employe ) );
        }

        return list;
    }

    private Long employeAgenceIdAgence(Employe employe) {
        Agence agence = employe.getAgence();
        if ( agence == null ) {
            return null;
        }
        return agence.getIdAgence();
    }
}
