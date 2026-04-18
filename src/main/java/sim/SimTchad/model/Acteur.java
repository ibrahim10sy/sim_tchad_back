package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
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
public class Acteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idActeur;

    @Column(nullable = true, unique = true)
    private String codeActeur;

    @Column(nullable = false)
    private String nomActeur;

    @Column(nullable = true)
    private String email;

    @Column(nullable = true)
    private String lien;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = true)
    private String logo;

    @Column(nullable = true)
    private String logoUrl;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = false)
    private String localite;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = true)
    private String whatsApp;

    @Column(nullable = true)
    private String password;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    private Boolean statutActeur = true;

    @Column(nullable = true)
    private String latitude;

    @Column(nullable = true)
    private String longitude;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "acteur_type_acteur",
            joinColumns = @JoinColumn(name = "id_acteur"),
            inverseJoinColumns = @JoinColumn(name = "id_type_acteur"))
    private List<TypeActeur> typeActeur;

    @ManyToMany(mappedBy = "acteur")
    @JsonIgnore
    private List<Marche> marche;

    @OneToMany(mappedBy = "acteur")
    @JsonIgnore
    private List<Enqueteur> enqueteur;
   
    @OneToMany(mappedBy = "acteur")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;

    @OneToMany(mappedBy = "acteur")
    @JsonIgnore
    private List<Magasin> magasin;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "acteur_categorie_produit",
            joinColumns = @JoinColumn(name = "id_acteur"),
            inverseJoinColumns = @JoinColumn(name = "id_categorie_produit"))
    List<CategorieProduit> categorieProduit;


}
