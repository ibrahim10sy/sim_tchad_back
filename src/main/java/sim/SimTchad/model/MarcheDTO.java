package sim.SimTchad.model;

import java.util.List;
import lombok.Data;

@Data
public class MarcheDTO {
    
    private Long idMarche;
    private String codeMarche;
    private String nomMarche;
    private String localite;
    private String dateAjout;
    private String dateModif;
    private String observation;
    private double distanceKm;
    private List<String> jourMarche;
}
