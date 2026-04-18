package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.EnqueteSuivi;

import java.util.*;

@Repository  
public interface EnqueteSuiviRepo  extends JpaRepository<EnqueteSuivi, String>{

    EnqueteSuivi findByNumFiche(String numFiche);
    
      @Query("SELECT COALESCE(MAX(e.idEnquete), 0) FROM EnqueteSuivi e")
    Long findMaxIdEnquete();

    @EntityGraph(attributePaths = "suiviFlux")
    @Query("SELECT DISTINCT e FROM EnqueteSuivi e")
    List<EnqueteSuivi> findAllWithSuivi();
}
