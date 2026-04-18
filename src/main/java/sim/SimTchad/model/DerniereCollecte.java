package sim.SimTchad.model;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "derniere_collecte")
@Data
public class DerniereCollecte {

    @Id
    private Long id;

    private Long maxid;

    @Column(name = "id_marche")
    private Long idMarche;

    @Column(name = "id_produit")
    private Long idProduit;
}