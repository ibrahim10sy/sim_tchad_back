package sim.SimTchad.model;

import java.util.List;
import lombok.Data;

@Data
public class EnqueteMagasinDTO {
    
    private Long idEnquete;
    private String numFiche;
    private String dateEnquete;
    private String dateEnregistrement;
    private String magasin;
    private String enqueteur;
    private String superviseur;
    private String contactEnqueteur;
    private String contactSuperviseur;
    private List<PrixMagasinDTO> prixMagasin;
}
