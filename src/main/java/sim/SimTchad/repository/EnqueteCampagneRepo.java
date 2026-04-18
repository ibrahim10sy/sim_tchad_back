package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.EnqueteCampagne;

import org.springframework.data.jpa.repository.EntityGraph;
import java.util.*;

@Repository
public interface EnqueteCampagneRepo extends JpaRepository<EnqueteCampagne, String> {
    
    EnqueteCampagne findByNumFiche(String numFiche);

      @Query("SELECT COALESCE(MAX(e.idEnquete), 0) FROM EnqueteCampagne e")
    Long findMaxIdEnquete();

    @EntityGraph(attributePaths = "suiviCampagne")
    @Query("SELECT DISTINCT e FROM EnqueteCampagne e")
    List<EnqueteCampagne> findAllWithSuivi();
}
