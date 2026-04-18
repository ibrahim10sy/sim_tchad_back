package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.*;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Province {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProvince;

    @Column(nullable = false, unique = true)
    private String codeProvince;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = true)
    private String description;

    @OneToMany
    (mappedBy = "province")
    @JsonIgnore
    private List<Departement> departement;

}
