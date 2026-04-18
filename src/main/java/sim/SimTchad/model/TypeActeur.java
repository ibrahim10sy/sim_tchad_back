package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class TypeActeur {


   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTypeActeur;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = false, unique = true)
    private String codeTypeActeur;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String descriptionTypeActeur;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @ManyToMany(mappedBy = "typeActeur")
    @JsonIgnore
    private List<Acteur> acteur;
}
