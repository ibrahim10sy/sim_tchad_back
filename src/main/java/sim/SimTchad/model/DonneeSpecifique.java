package sim.SimTchad.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class DonneeSpecifique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 lien vers la collecte
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "prix_marche_id")
    private PrixMarche prixMarche;

    @ManyToOne
    @JoinColumn(name = "caracteristique_id")
    private CaracteristiqueProduit caracteristique;

    @Column(columnDefinition = "TEXT")
    private String valeur;

    // ✅ 🔥 AJOUT CRUCIAL
    @JsonProperty("caracteristiqueId")
    public void setCaracteristiqueId(Long id) {
        if (id != null) {
            CaracteristiqueProduit c = new CaracteristiqueProduit();
            c.setId(id);
            this.caracteristique = c;
        }
    }
}