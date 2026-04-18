package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import sim.SimTchad.model.Produit;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    
    Produit findByIdProduit(Long idProduit);

    Produit findByCodeProduit(String codeProduit);
    
    List<Produit> findByCategorieProduit_libelle(String libelle);
    // List<Produit> findByFormeProduit_libelle(String libelle);

    @Query("SELECT COALESCE(MAX(e.idProduit), 0) FROM Produit e")
    Long findMaxIdProduit();
}
