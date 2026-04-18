package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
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
public class Enqueteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEnqueteur;

    @Column(nullable = false, unique = true)
    private String codeEnqueteur;

    @Column(nullable = false)
    private String nomEnqueteur;

    @Column(nullable = true)
    private String email;

    @Column(nullable = false)
    private String adresse;

    // @Column(nullable = false)
    // private String localite;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = true)
    private String whatsApp;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    private Boolean statutEnqueteur = true;

    private Boolean isAnader = false;


    private Boolean resetPassword = false;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    @ManyToOne
    @JoinColumn(name = "idActeur")
    private Acteur acteur;

    @ManyToOne
    @JoinColumn(name = "idPersonnel")
    private Personnel personnel;

    @OneToMany
    (mappedBy = "enqueteur")
    @JsonIgnore
    private List<SuiviFlux> suiviFlux;

    @OneToMany(mappedBy = "enqueteur")
    @JsonIgnore
    private List<Marche> marche;

    @OneToMany(mappedBy = "enqueteur")
    @JsonIgnore
    private List<PrixMarche> prixMarche;

    @OneToMany(mappedBy = "enqueteur")
    @JsonIgnore
    private List<PrixMagasin> prixMagasin;

    @OneToMany(mappedBy = "enqueteur")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;

    @OneToMany
    (mappedBy = "enqueteur")
    @JsonIgnore
    private List<EnqueteCollecte> enquetes;

    @ManyToOne
    @JoinColumn(name = "idCommune")
    private Commune commune;
}
