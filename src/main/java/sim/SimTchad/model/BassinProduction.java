package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class BassinProduction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBassin;

    @Column(nullable = false, unique = true)
    private String codeBassin;

    @Column(nullable = true)
    private String libelle;

    @Column(nullable = true)
    private String latitude;

    @Column(nullable = true)
    private String longitude;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String observation;

    private Boolean statut = true;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "bassin_production_filiere",
            joinColumns = @JoinColumn(name = "id_bassin"),
            inverseJoinColumns = @JoinColumn(name = "id_filiere"))
    List<Filiere> filiere;

    @OneToMany(mappedBy = "bassinProduction")
    @JsonIgnore
    private List<SuiviCampagne> suiviCampagne;

    @OneToMany(mappedBy = "bassinProduction")
    @JsonIgnore
    private List<PrixMagasin> prixMagasin;
}
