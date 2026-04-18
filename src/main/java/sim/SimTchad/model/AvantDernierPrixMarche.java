package sim.SimTchad.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "avant_dernier_prix_marche")
@Data
public class AvantDernierPrixMarche {

    @Id
    private Long id;

    @Column(name = "nom_produit")
    private String nomProduit;

    @Column(name = "image_produit")
    private String imageProduit;

    @Column(name = "nom_marche")
    private String nomMarche;

    @Column(name = "date_collecte")
    private String dateCollecte;

    @Column(name = "unite_mesure_locale")
    private String uniteMesureLocale;

    @Column(name = "prix_uml")
    private Double prixUml;

    @Column(name = "prix_kg_litre")
    private Double prixKgLitre;
}