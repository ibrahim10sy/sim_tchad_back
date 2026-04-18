package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.model.SuiviFlux;

import java.util.*;

@Repository
public interface SuiviFluxRepository extends JpaRepository<SuiviFlux, Long> {

    SuiviFlux findByCodeSuivi(String codeSuivi);

    List<SuiviFlux> findByEnqueteSuivi_NumFiche(String numFiche);

    List<SuiviFlux> findByEnqueteur_CodeEnqueteurAndStatut(String codeEnqueteur, String string);

    @Query("SELECT COALESCE(MAX(e.idSuivi), 0) FROM SuiviFlux e")
    Long findMaxIdSuivi();
}
