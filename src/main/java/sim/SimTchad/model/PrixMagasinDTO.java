package sim.SimTchad.model;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
public class PrixMagasinDTO {
    
    private Long idPrixMagasin;

    private String codePrix;

    private String uniteMesure;

    private int prixBordChamp;

    private int stockDisponible;

    private String variete; 

    private int age;

    private int prixTransport;

    private int prixVente;

    private String uniteTransport;

    private String moyenTransport;

    private String qualiteProduit;

    private String observation;

    private String statut;

    private String image;

    private String latitude;

    private String longitude;

    private String dateEnregistrement;

    private String dateAjout;

    private String dateModif;

    private String bassinProduction;

    private String produit;

    private String niveau;
}
