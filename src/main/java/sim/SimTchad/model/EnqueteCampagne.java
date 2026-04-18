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
public class EnqueteCampagne {
    
    // @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEnquete;

    @Id
    @Column(nullable = false, unique = true)
    private String numFiche;

    @Column(nullable = true)
    private String dateEnquete;

    @Column(nullable = true)
    private String dateEnregistrement;

    @Column(nullable = true)
    private String dateModif;

    @ManyToOne
    @JoinColumn(name = "idCommune")
    private Commune commune;

    @ManyToOne
    @JoinColumn(name = "idEnqueteur")
    private Enqueteur enqueteur;

    @OneToMany(mappedBy = "enqueteCampagne")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;
}
