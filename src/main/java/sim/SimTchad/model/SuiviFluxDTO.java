package sim.SimTchad.model;

import lombok.Data;

@Data
public class SuiviFluxDTO {

    private Long idSuivi;

    private String codeSuivi;

    private String observation;

    private double fluxEntrantTonne;

    private double fluxSortantTonne;

    private String disponibilite;

    private String difficulte;

    private String dateCollecte;

    private String dateAjout;

    private String dateModif;

    private String statut;

    private String produit;

    private String niveau;

    private String commune;
}
