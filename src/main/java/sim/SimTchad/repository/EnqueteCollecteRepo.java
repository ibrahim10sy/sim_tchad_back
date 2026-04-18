package sim.SimTchad.repository;


import org.springframework.data.jpa.repository.Query;

import java.util.*;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.EnqueteCollecte;

@Repository
public interface EnqueteCollecteRepo  extends JpaRepository<EnqueteCollecte,String>{

    EnqueteCollecte findByNumFiche(String numFiche);

    // Optional<EnqueteCollecte> findByNumFiches(String numFiche);

    @EntityGraph(attributePaths = "prixMarches")
    Optional<EnqueteCollecte> findWithPrixMarchesByNumFiche(String numFiche);

    // @EntityGraph(attributePaths = "prixMarches")
    // List<EnqueteCollecte> findWithPrixMarches();
    
    // @EntityGraph(attributePaths = "prixMarches")
    // @Query("SELECT DISTINCT e FROM EnqueteCollecte e")
    // List<EnqueteCollecte> findAllWithPrixMarches();
    @EntityGraph(attributePaths = "prixMarches")
    @Query("SELECT DISTINCT e FROM EnqueteCollecte e")
    List<EnqueteCollecte> findAllWithPrixMarches();

    @Query("SELECT COALESCE(MAX(e.idEnquete), 0) FROM EnqueteCollecte e")
    Long findMaxIdEnquete();


}
