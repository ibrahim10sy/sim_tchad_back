package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class PrixMagasin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPrixMagasin;

    @Column(nullable = false, unique = true)
    private String codePrix;

    @Column(nullable = true)
    private String uniteMesure;

    @Column(nullable = false)
    private int prixBordChamp;

    @Column(nullable = false)
    private int stockDisponible;

    @Column(nullable = true)
    private String variete;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false)
    private int prixTransport;

    @Column(nullable = false)
    private int prixVente;

    @Column(nullable = true)
    private String uniteTransport;

    @Column(nullable = true)
    private String moyenTransport;

    @Column(nullable = true)
    private String qualiteProduit;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    @Column(nullable = true)
    private String statut = "En cours";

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
    private String dateEnregistrement;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @ManyToOne
    @JoinColumn(name = "idBassin")
    private BassinProduction bassinProduction;

    @ManyToOne
    @JoinColumn(name = "idMagasin")
    private Magasin magasin;

    @ManyToOne
    @JoinColumn(name = "idProduit")
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "idNiveau")
    private NiveauApprovisionnement niveau;

    @ManyToOne
    @JoinColumn(name = "idEnqueteur")
    private Enqueteur enqueteur;

    @ManyToOne
    @JoinColumn(name = "num_fiche")
    private EnqueteMagasin enqueteMagasin;

}
