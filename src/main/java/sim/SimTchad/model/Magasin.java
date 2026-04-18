package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Magasin {

   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMagasin;

    @Column(nullable = false, unique = true)
    private String codeMagasin;

    @Column(nullable = false)
    private String nomMagasin;

    @Column(nullable = true)
    private String latitude;

    @Column(nullable = true)
    private String Longitude;

    @Column(nullable = false)
    private String localite;

    @Column(nullable = false)
    private String contactMagasin;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @Column(nullable = false)
    private double distanceKm;

    @Column(nullable = false)
    private double capacite;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    private Boolean statut = true;

    @ManyToOne
    @JoinColumn(name = "idCommune")
    private Commune commune;

    @ManyToOne
    @JoinColumn(name = "idActeur")
    private Acteur acteur;

    @OneToMany(mappedBy = "magasin")
    @JsonIgnore
    private List<PrixMagasin> prixMagasin;

    @OneToMany(mappedBy = "magasin")
    @JsonIgnore
    private List<EnqueteMagasin> enqueteMagasin;
}
