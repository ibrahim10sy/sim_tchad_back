package sim.SimTchad.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class CaracteristiqueProduit {

    @Id
    @GeneratedValue
    private Long id;

    private String nom; // couleur, taille, race

    private String type; 
    // text, number, select, boolean

    private boolean obligatoire;

    @ManyToOne
    private Produit produit;
}