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
public class EquivalenceUnite {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double equivalenceUnite;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idUnite", nullable = false)
    private UniteConventionnelle uniteConventionnelle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idProduit", nullable = false)
    private Produit produit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idCommune", nullable = false)
    private Commune commune;
}
