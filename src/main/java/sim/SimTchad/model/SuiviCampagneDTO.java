package sim.SimTchad.model;

import java.util.List;
import lombok.Data;

@Data

public class SuiviCampagneDTO {

    private Long idSuiviCampagne;

    private String codeSuiviCampagne;

    private String commentaire;

    private String dateSemi;

    private double superficieHa;

    private double quantiteProduit;

    private String dateAjout;

    private String dateModif;

    private String statut;

    private String produit;

    private String bassinProduction;

    private String campagne;

    private String variete;
    private String uniteMesure;


    private String commune;

}
