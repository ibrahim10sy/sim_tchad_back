package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data 
public class UniteConventionnelle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUnite;

    @Column(nullable = true)
    private String libelle;

    @Column(nullable = true)
    private String sigle;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = true)
    private String image;

    @Column(nullable = true)
    private String imageUrl;

    @Column(nullable = true)
    private String conversion;

    @Column(nullable = true,columnDefinition = "TEXT")
    private String description;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    private Boolean uniteStock = true;

    private Boolean statut = true;

    @OneToMany(mappedBy = "uniteConventionnelle")
    @JsonIgnore
    private List<EquivalenceUnite> equivalenceUnites;

}
