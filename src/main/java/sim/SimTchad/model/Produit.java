package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduit;

    @Column(nullable = false, unique = true)
    private String codeProduit;

    @Column(nullable = false)
    private String nomProduit;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = true)
    private String image;

    @Column(nullable = true)
    private String imageUrl;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    private Boolean statut = true;

    @ManyToOne
    @JoinColumn(name = "idCategorie")
    private CategorieProduit categorieProduit;

    // @ManyToOne
    // @JoinColumn(name = "idForme")
    // private FormeProduit formeProduit;

    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<PrixMarche> prixMarches;
   
    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<EquivalenceUnite> equivalences;

    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<PrixMagasin> prixMagasin;

    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<SuiviFlux> suiviFluxs;
  
    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;

    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<Offre> offres;

    @OneToMany(mappedBy = "produit")
    @JsonIgnore
    private List<Demande> demandes;


    public Produit() {}

}
