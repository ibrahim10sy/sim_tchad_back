package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Magasin;

@Repository
public interface MagasinRepository  extends JpaRepository<Magasin, Long>{
    
    Magasin findByIdMagasin(Long idMagasin);

    // List<Magasin> findByEnqueteurIdEnqueteur(Long id);

    List<Magasin> findByActeurCodeActeur(String codeActeur);
    List<Magasin> findByActeurCodeActeurAndCommuneIdCommune(String codeActeur,Long idCommune);

    List<Magasin> findByPrixMagasin_Produit_NomProduit(String nomProduit);
    // List<Magasin> findByEnqueteurCodeEnqueteur(String codeEnqueteur);

    Magasin findByCodeMagasin(String codeMagasin);

    @Query("SELECT COALESCE(MAX(e.idMagasin), 0) FROM Magasin e")
    Long findMaxIdMagasin();
}
