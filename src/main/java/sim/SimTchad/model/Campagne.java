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
public class Campagne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCampagne;

    @Column(nullable = false, unique = true)
    private String codeCampagne;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String commentaire;
 
    @Column(nullable = true)
    private String ficheRapport;
    
    @Column(nullable = true)
    private String ficheRapportUrl;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String  anneeDebut;

    @Column(nullable = true)
    private String  anneeFin;

    @Column(nullable = true)
    private String dateModif;

    private Boolean statut = true;

    @OneToMany(mappedBy = "campagne")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;
}
