package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Variete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVariete;

    @Column(nullable = false, unique = true)
    private String codeVariete;

    @Column(nullable = true)
    private String libelle;

    @Column(nullable = true,columnDefinition = "TEXT")
    private String observation;

    private Boolean statut = true;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @ManyToOne
    @JoinColumn(name = "codeFiliere")
    private Filiere filiere;
}
