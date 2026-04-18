package sim.SimTchad.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.CategorieProduit;

@Repository
public interface CategorieProduitRepository  extends JpaRepository<CategorieProduit, Long>{

    CategorieProduit findBylibelle(String libelle);

    List<CategorieProduit> findByFiliereIdFiliere(Long id);

    List<CategorieProduit> findByFiliereLibelle(String libelle);

    CategorieProduit findByCodeCategorie(String libelle);
    
    @Query("SELECT COALESCE(MAX(e.idCategorieProduit), 0) FROM CategorieProduit e")
    Long findMaxIdCategorieProduit();

    List<CategorieProduit> findByFiliereCodeFiliere(String code);

    // CategorieProduit findByIdCategorie(Long idCategorie);
}
