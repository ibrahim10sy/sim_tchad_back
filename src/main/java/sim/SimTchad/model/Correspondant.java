package sim.SimTchad.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "correspondant")
public class Correspondant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String Contact;

    @Column(nullable = true)
    private String Noms;

    @Column(nullable = true)
    private String Structure;

    @Column(nullable = true)
    private String Region;
}
