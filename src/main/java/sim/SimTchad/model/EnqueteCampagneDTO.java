package sim.SimTchad.model;

import java.util.List;

import lombok.Data;

@Data
public class EnqueteCampagneDTO {
    private Long idEnquete;
    private String numFiche;
    private String dateEnquete;
    private String dateEnregistrement;
    private String commune;
    private String enqueteur;
    private String superviseur;
    private String contactEnqueteur;
    private String contactSuperviseur;
    private List<SuiviCampagneDTO> suiviCampagne;
}
