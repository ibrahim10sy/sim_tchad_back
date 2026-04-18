package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.*;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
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
public class SuiviCampagne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSuiviCampagne;

    @Column(nullable = false, unique = true)
    private String codeSuiviCampagne;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String commentaire;

    @Column(nullable = true)
    private String dateSemi;

    @Column(nullable = true)
    private double superficieHa;

    @Column(nullable = true)
    private double quantiteProduit;

    @Column(nullable = true)
    private String uniteMesure;

    @Column(nullable = true)
    private String variete;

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
    @JoinColumn(name = "idBassin")
    private BassinProduction bassinProduction;

    @ManyToOne
    @JoinColumn(name = "idCampagne")
    private Campagne campagne;

    @ManyToOne
    @JoinColumn(name = "idActeur")
    private Acteur acteur;


    @ManyToOne
    @JoinColumn(name = "idEnqueteur")
    private Enqueteur enqueteur;

    @ManyToOne
    @JoinColumn(name = "idCommune")
    private Commune commune;

    @ManyToOne
    @JoinColumn(name = "num_fiche")
    private EnqueteCampagne enqueteCampagne;
}
