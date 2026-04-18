package sim.SimTchad.model;

import lombok.Data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

@Entity
@Data
public class TypeMarche {

   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTypeMarche;

    @Column(nullable = false, unique = true)
    private String codeTypeMarche;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = true,columnDefinition = "TEXT")
    private String description;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @OneToMany
    (mappedBy = "typeMarche")
    @JsonIgnore
    private List<Marche> marches;

    // @ManyToMany(mappedBy = "typeMarche")
    // @JsonIgnore
    // private List<Unite> unite;
}
