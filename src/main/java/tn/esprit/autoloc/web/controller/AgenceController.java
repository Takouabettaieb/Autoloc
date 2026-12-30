package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.repository.AgenceVehiculesDto;
import tn.esprit.autoloc.service.IAgenceEmployeService;
import tn.esprit.autoloc.service.IAgenceRechercheService;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulationService;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final IAgenceSimulationService simulationService;
    private final IAgenceEmployeService agenceEmployeService;
    private final IAgenceRechercheService rechercheService;
    private final DtoMapper mapper;

    @GetMapping
    public List<AgenceResponse> findAll() {
        return agenceService.findAll().stream().map(mapper::toAgenceResponse).toList();
    }

    @GetMapping("/{id}")
    public AgenceResponse findById(@PathVariable Long id) {
        return mapper.toAgenceResponse(agenceService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceResponse create(@RequestBody @Valid AgenceRequest request) {
        return mapper.toAgenceResponse(agenceService.create(mapper.toEntity(request)));
    }

    @PutMapping("/{id}")
    public AgenceResponse update(@PathVariable Long id, @RequestBody @Valid AgenceRequest request) {
        return mapper.toAgenceResponse(agenceService.update(id, mapper.toEntity(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    // Chapitre 8 : GET /agences/2/simuler?jours=5&offre=WEEKEND
    @GetMapping(value = "/{id}/simuler", produces = MediaType.TEXT_PLAIN_VALUE)
    public String simuler(@PathVariable Long id,
                          @RequestParam int jours,
                          @RequestParam VehiculeOffre offre) {
        return simulationService.simuler(id, jours, offre);
    }

    // Chapitre 9 : mise a jour de l'agence avec une liste imbriquee d'employes
    @PutMapping("/{id}/avec-employes")
    public AgenceResponse updateAvecEmployes(@PathVariable Long id, @RequestBody @Valid AgenceRequest request) {
        return mapper.toAgenceResponse(
                agenceEmployeService.updateAvecEmployes(id, mapper.toEntityAvecEmployes(request)));
    }

    // Chapitre 11 : GET /agences/recherche/nom?nom=Agence Lac  (200, 404 ou 300)
    @GetMapping("/recherche/nom")
    public AgenceResponse findByNom(@RequestParam String nom) {
        return mapper.toAgenceResponse(rechercheService.findByNom(nom));
    }

    // Chapitre 11 : GET /agences/recherche/adresse?adresse=lac
    @GetMapping("/recherche/adresse")
    public List<AgenceResponse> findByAdresse(@RequestParam String adresse) {
        return rechercheService.findByAdresse(adresse).stream().map(mapper::toAgenceResponse).toList();
    }

    // Chapitre 11 : GET /agences/nb-vehicules
    @GetMapping("/nb-vehicules")
    public List<AgenceVehiculesDto> findAllWithNbVehicules() {
        return rechercheService.findAllWithNbVehicules();
    }
}
