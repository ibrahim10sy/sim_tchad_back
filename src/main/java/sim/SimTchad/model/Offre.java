package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.*;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Data
public class Offre {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOffre;

    @Column(nullable = false , unique=true)
    private String codeOffre;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = true)
    private String dateAjout;
    
    @Column(nullable = false)
    private String contact;

    @Column(nullable = false)
    private String dateDisponibilite;

    @Column(nullable = true ,columnDefinition = "TEXT")
    private String observation;

    @Column(nullable = false)
    private  double quanite;

    @Column(nullable = false)
    private int prix;

    private Boolean statut = true;
    
    @ManyToOne
    @JoinColumn(name = "idProduit")
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "idUnite")
    private UniteConventionnelle uniteConventionnelle;
}
