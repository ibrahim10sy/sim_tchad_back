package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class CategorieProduit {
     
     
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategorieProduit;

    @Column(nullable = true, unique = true)
    private String codeCategorie;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @ManyToOne
    @JoinColumn(name = "idFiliere")
    private Filiere filiere;

    @OneToMany
    (mappedBy = "categorieProduit")
    @JsonIgnore
    private List<Produit> produit;

    @ManyToMany(mappedBy = "categorieProduit")
    @JsonIgnore
    private List<Acteur> acteur;


}
