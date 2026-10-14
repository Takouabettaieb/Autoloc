package tn.esprit.autoloc.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @Column(length = 20)
    private String statut;

    // ATTENTION : le nom doit être exactement "vehicule" (mappedBy dans Vehicule)
    @ManyToOne
    @JoinColumn(name = "id_vehicule")
    private Vehicule vehicule;

    // ATTENTION : le nom doit être exactement "client" (mappedBy dans Client)
    @ManyToOne
    @JoinColumn(name = "id_client")
    private Client client;

    // La clé étrangère est dans la table reservation
    @OneToOne
    @JoinColumn(name = "id_contrat")
    private Contrat contrat;
}