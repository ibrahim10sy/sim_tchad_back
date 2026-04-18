package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.PrixMagasin;
import sim.SimTchad.model.PrixMarche;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

@Repository
public interface PrixMagasinRepository extends JpaRepository<PrixMagasin, Long> {

    // @Query("""
    // SELECT pm FROM PrixMagasin pm
    // WHERE pm.marche.idMarche = :codeMarche
    // AND pm.dateAjout = (SELECT MAX(p.dateAjout) FROM PrixMagasin p WHERE p.produit.nomProduit = pm.produit.nomProduit)
    // """)
    // List<PrixMagasin> findLatestPricesByMarche(@Param("codeMarche") String codeMarche, Pageable pageable);
    //recuperer le dernier prix en fonction du code magasin pour un produit unique 
    @Query("""
    SELECT pm FROM PrixMagasin pm 
    WHERE pm.magasin.codeMagasin = :codeMagasin
    AND pm.statut = 'Valide'
    AND pm.dateAjout = (
        SELECT MAX(p.dateAjout) 
        FROM PrixMagasin p 
        WHERE p.produit.id = pm.produit.id 
        AND p.magasin.codeMagasin = :codeMagasin
        AND p.statut = 'Valide'
    )
    """)
    List<PrixMagasin> findLatestPricesByMagasin(@Param("codeMagasin") String codeMagasin,Pageable pageable);

    // @Query("""
    //         SELECT pm FROM PrixMagasin pm 
    //         WHERE produit.codeProduit = :codeProduit 
    //         AND pm.dateAjout = (
    //             SELECT MAX(p.dateAjout) 
    //             FROM PrixMagasin p 
    //             WHERE p.produit.id = pm.produit.id 
    //             AND p.produit.codeProduit = :codeProduit 
    //         )
    //         """)
    @Query("""
    SELECT pm FROM PrixMagasin pm 
    WHERE pm.produit.codeProduit = :codeProduit 
    AND pm.statut = 'Valide'
    AND pm.dateAjout = (
        SELECT MAX(p.dateAjout) 
        FROM PrixMagasin p  
        WHERE p.produit.id = pm.produit.id 
        AND p.produit.codeProduit = :codeProduit 
        AND p.statut = 'Valide'
    )
""")
    List<PrixMagasin> findLatestPricesByProduit(@Param("codeProduit") String codeProduit, Pageable pageable);

    @Query("SELECT p.codePrix FROM PrixMagasin p")
    List<String> findAllCodesPrix();

    @Query("SELECT COALESCE(MAX(e.idPrixMagasin), 0) FROM PrixMagasin e")
    Long findMaxIdPrixMagasin();

    PrixMagasin findByCodePrix(String codePrix);

    List<PrixMagasin> findByMagasin_CodeMagasin(String codeMagasin);

    List<PrixMagasin> findByProduit_CodeProduit(String codeProduit, Pageable p);

    List<PrixMagasin> findByEnqueteMagasin_NumFiche(String numFiche);

    List<PrixMagasin> findByEnqueteur_CodeEnqueteurAndStatut(String codeEnqueteur, String string);

}
