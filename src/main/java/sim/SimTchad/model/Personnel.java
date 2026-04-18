package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Personnel {

   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPersonnel;

    @Column(nullable = false, unique = true)
    private String codePersonnel;

    @Column(nullable = false)
    private String nomPersonnel;

    @Column(nullable = false)
    private String role;

    @Column(nullable = true)
    private String email;

    @Column(nullable = false)
    private String adresse;

    @Column(nullable = false)
    private String localite;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = true)
    private String whatsApp;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String dateModif;

    private Boolean statutPersonnel = true ;

    @OneToMany
    (mappedBy = "personnel")
    @JsonIgnore
    private List<Enqueteur> enqueteur;
}
