package sim.SimTchad.model;

import lombok.Data;

@Data
public class PrixMarcheDTO {
    private Long idPrixMarche;
    private String codePrix;
    private String variete;
    private int age;
    private double prixUnite1;
    private int prixUnite2;
    private Integer prixUnite3;
    private String uniteMesure2;
    private String uniteMesure3;
    private int prixTransport;
    private String qualiteProduit;
    private String fournisseur;
    private String clientPrincipal;
    private String uniteTransport;
    private String etatRoute;
    private String origineProduit;
    private String image;
    private String latitude;
    private String longitude;
    private String moyenTransport;
    private String observation;
    private String statut;
    private String dateAjout;
    private String dateModif;
    private String produit;
    private String niveau;

}

