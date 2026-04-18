package sim.SimTchad.model;



import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Validation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idValidation;

    @Column(nullable = true)
    private String numFiche;

    @Column(nullable = true)
    private String province;

    @Column(nullable = true)
    private String departement;

    @Column(nullable = true)
    private String commune;

    @Column(nullable = true)
    private String codeProvince;

    @Column(nullable = true)
    private String localite;

    @Column(nullable = true)
    private String marche;

    @Column(nullable = true)
    private String categorie;

    @Column(nullable = true)
    private String sousCategorie;

    @Column(nullable = true)
    private Long idProduit;

    @Column(nullable = true)
    private String codeProduit;

    @Column(nullable = true)
    private String produit;

    @Column(nullable = true)
    private String qualiteProduit;

    @Column(nullable = true)
    private String photo;

    @Column(nullable = true)
    private String dateCollecte;

    @Column(nullable = true)
    private String dateEnregistrement;
    
    @Column(nullable = true)
    private String dateValidation;

    @Column(nullable = true)
    private String prix;

    @Column(nullable = true)
    private String uniteEquivalence;
    
    @Column(nullable = true)
    private String uniteLocal;

    @Column(nullable = true)
    private String variete;

    @Column(nullable = true)
    private String niveauApprovisionnement;

    @Column(nullable = true)
    private String enqueteur;

    @Column(nullable = true)
    private String codeEnqueteur;

    @Column(nullable = true)
    private String numeroEnqueteur;

    @Column(nullable = true)
    private String superviseur;

    @Column(nullable = true)
    private String numeroSuperviseur;
}
