package sim.SimTchad.model;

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
public class SuiviFlux {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSuivi;

    @Column(nullable = true, unique = true)
    private String codeSuivi;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    @Column(nullable = false)
    private double fluxEntrantTonne;

    @Column(nullable = false)
    private double fluxSortantTonne;

    @Column(nullable = true)
    private String disponibilite;

    @Column(nullable = true)
    private String difficulte;

    @Column(nullable = true)
    private String uniteMesure;

    @Column(nullable = true)
    private String dateCollecte;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @Column(nullable = true)
    private String statut = "En cours";

    @Column(nullable = true)
    private String latitude;

    @Column(nullable = true)
    private String longitude;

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
    private EnqueteSuivi enqueteSuivi;
 
    @ManyToOne
    @JoinColumn(name = "idCommune")
    private Commune commune;

}
