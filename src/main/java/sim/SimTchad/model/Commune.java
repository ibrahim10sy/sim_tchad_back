package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Commune {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCommune;
    
    @Column(nullable = false, unique = true)
    private String codeCommune;

    @Column(nullable = false)
    private String nom;
 
    @Column(nullable = true)
    private String description;

    @ManyToOne
    @JoinColumn(name = "idDepartement")
    private Departement departement;

    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<Magasin> magasin;
    
    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;

    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<Marche> marche;
   
    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<EnqueteCollecte> enquetes;
   
    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<EnqueteCampagne> enqueteCampagnes;
    
    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<EnqueteSuivi> enqueteSuivi;
    
    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<EnqueteMagasin> enqueteMagasins;
   
    @OneToMany
    (mappedBy = "commune")
    @JsonIgnore
    private List<Enqueteur> enqueteur;
    
    @OneToMany(mappedBy = "commune")
    @JsonIgnore
    private List<SuiviFlux> suiviFlux;

    @OneToMany(mappedBy = "commune")
    @JsonIgnore
    private List<EquivalenceUnite> equivalences;

    public Commune() {}
}
