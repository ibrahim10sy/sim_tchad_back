package sim.SimTchad.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class CaracteristiqueProduit {

    @Id
    @GeneratedValue
    private Long id;

    private String nom; // couleur, taille, race

    private String type; 
    // TEXTE, NOMBRE, 

    @ManyToOne
    private Produit produit;
}