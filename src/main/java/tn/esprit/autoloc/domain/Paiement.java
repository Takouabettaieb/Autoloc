package tn.esprit.autoloc.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPaiement;

    @Column(precision = 10, scale = 2)
    private BigDecimal montant;

    private LocalDate datePaiement;

    @Column(length = 30)
    private String modePaiement;

    // ATTENTION : le nom doit être exactement "contrat" (mappedBy dans Contrat)
    @ManyToOne
    @JoinColumn(name = "id_contrat")
    private Contrat contrat;
}