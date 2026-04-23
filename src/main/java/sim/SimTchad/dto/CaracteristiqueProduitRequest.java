package sim.SimTchad.dto;

import lombok.Data;

@Data
public class CaracteristiqueProduitRequest {

    private String nom;
    private String type;

    private Long idProduit;
}
