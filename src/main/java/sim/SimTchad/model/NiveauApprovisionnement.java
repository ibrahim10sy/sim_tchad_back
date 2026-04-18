package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
@Data
public class NiveauApprovisionnement {
    

   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNiveauApprovisionnement;

    @Column(nullable = false, unique = true)
    private String codeNiveau;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = true,columnDefinition = "TEXT")
    private String description;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    private Boolean statut = true ;

    @OneToMany
    (mappedBy = "niveau")
    @JsonIgnore
    private List<PrixMarche> prixMarches;

    @OneToMany
    (mappedBy = "niveau")
    @JsonIgnore
    private List<PrixMagasin> prixMagasin;

    @OneToMany
    (mappedBy = "niveau")
    @JsonIgnore
    private List<SuiviFlux> suiviFluxs;
}
