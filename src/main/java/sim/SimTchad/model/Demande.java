package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import jakarta.persistence.*;

@Entity
@Data
public class Demande {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDemande;

    @Column(nullable = false, unique = true)
    private String codeDemande;
   
    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = false)
    private String contact;

    @Column(nullable = false)
    private String dateDemande;

    @Column(nullable = false)
    private double quanite;

     private Boolean statut = true;
     
    @ManyToOne
    @JoinColumn(name = "idProduit")
    private Produit produit;

}
