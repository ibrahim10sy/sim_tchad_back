package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.EnqueteMagasin;

@Repository
public interface EnqueteMagasinRepo extends JpaRepository<EnqueteMagasin,String> {
    
    EnqueteMagasin findByNumFiche(String numFiche);

    @Query("SELECT COALESCE(MAX(e.idEnquete), 0) FROM EnqueteMagasin e")
    Long findMaxIdEnquete();

    @EntityGraph(attributePaths = "prixMagasin")
    @Query("SELECT DISTINCT e FROM EnqueteMagasin e")
    List<EnqueteMagasin> findAllWithPrixMagasins();

}
