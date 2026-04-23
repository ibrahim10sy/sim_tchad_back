package sim.SimTchad.dto;

import lombok.Data;

@Data
public class CaracteristiqueProduitDTO {

    private Long id;
    private String nom;
    private String type;

    private Long idProduit;
    private String codeProduit;
    private String nomProduit;
}
