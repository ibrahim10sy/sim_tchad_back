package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
public class Departement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDepartement;
    
    @Column(nullable = false, unique = true)
    private String codeDepartement;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = true)
    private String description;

    @ManyToOne
    @JoinColumn(name = "idProvince")
    private Province province;

    @OneToMany
    (mappedBy = "departement")
    @JsonIgnore
    private List<Commune> communes;
}

