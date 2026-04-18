package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Messages {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMessage;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String text;

    @Column(nullable = true)
    private String phoneNumber;

    @Column(nullable = true)
    private String audio;

    @Column(nullable = true)
    private String dateAjout;

    @Column(nullable = true)
    private String offre;

    @Column(nullable = true)
    private String demande;

}
