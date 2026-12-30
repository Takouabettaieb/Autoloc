package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion : Contrats")
public class ContratController {

    private final IContratService contratService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister : Contrats")
    @GetMapping
    public List<ContratResponse> findAll() {
        return contratService.findAll().stream().map(mapper::toContratResponse).toList();
    }

    @Operation(summary = "Consulter : Contrats")
    @GetMapping("/{id}")
    public ContratResponse findById(@PathVariable Long id) {
        return mapper.toContratResponse(contratService.findById(id));
    }

    @Operation(summary = "Ajouter : Contrats")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse create(@RequestBody @Valid ContratRequest request) {
        return mapper.toContratResponse(contratService.create(mapper.toEntity(request)));
    }

    @Operation(summary = "Modifier : Contrats")
    @PutMapping("/{id}")
    public ContratResponse update(@PathVariable Long id, @RequestBody @Valid ContratRequest request) {
        return mapper.toContratResponse(contratService.update(id, mapper.toEntity(request)));
    }

    @Operation(summary = "Lister les contrats signes dans l'annee en cours")
    @GetMapping("/annee-en-cours")
    public List<ContratResponse> findSignesAnneeEnCours() {
        return contratService.findSignesAnneeEnCours().stream().map(mapper::toContratResponse).toList();
    }

    @Operation(summary = "Supprimer : Contrats")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }
}
