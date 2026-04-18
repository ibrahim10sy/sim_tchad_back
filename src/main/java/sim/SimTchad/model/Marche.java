package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Marche {

   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMarche;

    @Column(nullable = false, unique = true)
    private String codeMarche;

    @Column(nullable = false)
    private String nomMarche;

    @Column(nullable = true)
    private String latitude;

    @Column(nullable = true)
    private String Longitude;

    @Column(nullable = false)
    private String localite;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    private Boolean statut = true;

    @Column(nullable = false)
    private double distanceKm;

    @ElementCollection
    @Column(nullable = true)
    private List<String> jourMarche;

    @ManyToOne
    @JoinColumn(name = "idTypeMarche")
    private TypeMarche typeMarche;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "marche_acteur",
            joinColumns = @JoinColumn(name = "id_marche"),
            inverseJoinColumns = @JoinColumn(name = "id_acteur"))
    private List<Acteur> acteur;

    @ManyToOne
    @JoinColumn(name = "idEnqueteur")
    private Enqueteur enqueteur;

    @ManyToMany(mappedBy = "marche")
    @JsonIgnore
    private List<ChatbotUsers> chat;

    @OneToMany(mappedBy = "marche")
    @JsonIgnore
    private List<PrixMarche> prixMarches;

    @OneToMany(mappedBy = "marche")
    @JsonIgnore
    private List<EnqueteCollecte> enqueteCollecte;

    @ManyToOne
    @JoinColumn(name = "idCommune")
    private Commune commune;

    public Marche() {
    }
}
