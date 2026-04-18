
package sim.SimTchad.model;

import java.util.List;

import lombok.Data;


@Data
public class EnqueteSuiviDTO{
 
    private Long idEnquete;
    private String numFiche;
    private String dateEnquete;
    private String dateEnregistrement;
    private String enqueteur;
    private String superviseur;
    private String contactEnqueteur;
    private String commune;
    private String contactSuperviseur;
    private List<SuiviFluxDTO> suiviFlux;
}
