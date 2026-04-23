package sim.SimTchad.model;

import lombok.Data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Data
public class PrixMarche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPrixMarche;

    @Column(nullable = true, unique = true)
    private String codePrix;

    @Column(nullable = true)
    private String variete;

    @Column(nullable = true)
    private int age;

    @Column(nullable = true)
    private double prixUnite1;

    @Column(nullable = true)
    private int prixUnite2;

    @Column(nullable = true)
    private Integer prixUnite3;

    @Column(nullable = true)
    private String uniteMesure1;

    @Column(nullable = true)
    private String uniteMesure2;

    @Column(nullable = true)
    private String uniteMesure3;

    @Column(nullable = false)
    private int prixTransport;

    @Column(nullable = true)
    private String qualiteProduit;

    @Column(nullable = true)
    private String fournisseur;

    @Column(nullable = true)
    private String clientPrincipal;

    @Column(nullable = true)
    private String uniteTransport;

    @Column(nullable = true)
    private String etatRoute;

    @Column(nullable = true)
    private String origineProduit;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = true)
    private String image;

    @Column(nullable = true)
    private String imageUrl;

    @Column(nullable = true)
    private String latitude;

    @Column(nullable = true)
    private String longitude;

    @Column(nullable = true)
    private String moyenTransport;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    @Column(nullable = true)
    private String statut = "En cours";

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @Column(nullable = true)
    private String dateEnregistrement;

    private String commercant;

    @JsonManagedReference
    @OneToMany(mappedBy = "prixMarche", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DonneeSpecifique> donneesSpecifiques;

    @ManyToOne
    @JoinColumn(name = "idProduit")
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "idNiveau")
    private NiveauApprovisionnement niveau;

    @ManyToOne
    @JoinColumn(name = "idMarche")
    private Marche marche;

    @ManyToOne
    @JoinColumn(name = "idEnqueteur")
    private Enqueteur enqueteur;

    @ManyToOne
    @JoinColumn(name = "num_fiche")
    private EnqueteCollecte enqueteCollecte;

}
