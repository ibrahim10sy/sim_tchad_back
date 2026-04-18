package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.SuiviCampagne;

@Repository
public interface SuiviCampagneRepository extends JpaRepository<SuiviCampagne, Long> {

    SuiviCampagne findByCodeSuiviCampagne(String codeSuiviCampagne);

    List<SuiviCampagne> findByEnqueteCampagne_NumFiche(String numFiche);

    List<SuiviCampagne> findByEnqueteur_CodeEnqueteurAndStatut(String codeEnqueteur, String string);

    @Query("SELECT COALESCE(MAX(e.idSuiviCampagne), 0) FROM SuiviCampagne e")
    Long findMaxIdSuiviCampagne();
}
