package sim.SimTchad.repository;

import org.springframework.stereotype.Repository;

import sim.SimTchad.model.PrixMarche;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface PrixMarcheRepository  extends JpaRepository<PrixMarche , Long>{

    PrixMarcheRepository findByIdPrixMarche(Long idPrixMarche);
    List<PrixMarche> findByMarche_IdMarche(Long idMarche , Pageable pageable);
    // List<PrixMarche> findByMagasin_IdMagasin(Long idMagasin , Pageable pageable);

    List<PrixMarche> findByStatut(String statut);
    List<PrixMarche> findByStatutIn(List<String> statuts);

    List<PrixMarche> findByEnqueteCollecte_IdEnquete(Long idEnquete);
    List<PrixMarche> findByEnqueteCollecte_NumFiche(String numFiche);
    List<PrixMarche> findByProduit_IdProduit(Long idProduit, Pageable pageable);

    List<PrixMarche> findByEnqueteur_CodeEnqueteurAndMarche_IdMarcheAndStatut(String codeEnqueteur, Long idMarche,String statut);

    // List<PrixMarche> findByEnqueteur_CodeEnqueteurAndMarche_IdMarcheAndStatut(String codeEnqueteur, Long idMarche,String statut);

    List<PrixMarche>findByEnqueteur_IdEnqueteurAndStatut(Long idEnqueteur, String statut);

    List<PrixMarche> findByEnqueteurCodeEnqueteurAndMarche_IdMarche(String codeEnqueteur,Long idMarche);

    @Query("SELECT COALESCE(MAX(e.idPrixMarche), 0) FROM PrixMarche e")
    Long findMaxIdPrixMarche();

    @Query("SELECT p.codePrix FROM PrixMarche p")
    List<String> findAllCodesPrix();
    //recuperer le dernier prix en fonction du code marche pour un produit unique 
    // @Query("""
    // SELECT pm FROM PrixMarche pm 
    // WHERE pm.marche.codeMarche = :codeMarche 
    // AND pm.dateAjout = (SELECT MAX(p.dateAjout) FROM PrixMarche p WHERE p.produit.nomProduit = pm.produit.nomProduit)
    // """)

    @Query("""
        SELECT pm FROM PrixMarche pm 
        WHERE pm.marche.codeMarche = :codeMarche
        AND pm.statut = 'Valide'
        AND pm.dateAjout = (
            SELECT MAX(p.dateAjout) 
            FROM PrixMarche p 
            WHERE p.produit.idProduit = pm.produit.idProduit 
            AND p.marche.codeMarche = :codeMarche
            AND p.statut = 'Valide'
        )
        """)
    List<PrixMarche> findLatestPricesByMarche(@Param("codeMarche") String codeMarche, Pageable pageable);
    // @Query("""
    // SELECT pm FROM PrixMarche pm 
    // WHERE pm.marche.idMarche = :codeMarche 
    // AND pm.dateAjout = (SELECT MAX(p.dateAjout) FROM PrixMarche p WHERE p.produit.nomProduit = pm.produit.nomProduit)
    // """)
    // List<PrixMarche> findLatestPricesByMarche(@Param("codeMarche") String codeMarche, Pageable pageable);
    
    // //recuperer le dernier prix en fonction du code magasin pour un produit unique 
    // @Query("""
    // SELECT pm FROM PrixMarche pm 
    // WHERE pm.magasin.codeMagasin = :codeMagasin 
    // AND pm.dateAjout = (
    //     SELECT MAX(p.dateAjout) 
    //     FROM PrixMarche p 
    //     WHERE p.produit.id = pm.produit.id 
    //     AND p.magasin.codeMagasin = :codeMagasin
    // )
    // """)
    // List<PrixMarche> findLatestPricesByMagasin(@Param("codeMagasin") String codeMagasin,Pageable pageable);

    // @Query("""
    // SELECT pm FROM PrixMarche pm 
    // WHERE pm.magasin.codeMagasin = :codeMagasin 
    // AND pm.dateAjout = (SELECT MAX(p.dateAjout) FROM PrixMarche p WHERE p.produit.nomProduit = pm.produit.nomProduit)
    // """)
    // List<PrixMarche> findLatestPricesByMagasin(@Param("codeMagasin") String codeMagasin, Pageable pageable);



    @Query("""
            SELECT pm FROM PrixMarche pm 
            WHERE produit.codeProduit = :codeProduit
            AND pm.statut = 'Valide'
            AND pm.dateAjout = (
                SELECT MAX(p.dateAjout) 
                FROM PrixMarche p 
                WHERE p.produit.id = pm.produit.id 
                AND p.produit.codeProduit = :codeProduit 
                AND p.statut = 'Valide'
            )
            """)
        List<PrixMarche> findLatestPricesByProduit(@Param("codeProduit") String codeProduit, Pageable pageable);
    // @Query("""
    //     SELECT pm FROM PrixMarche pm 
    //     WHERE pm.produit.codeProduit = :codeProduit 
    //     ORDER BY pm.dateAjout DESC
    //     """)
    //     List<PrixMarche> findLatestPricesByProduit(@Param("codeProduit") String codeProduit, Pageable pageable);
    
   
    @Query("""
    SELECT pm FROM PrixMarche pm 
    WHERE pm.produit.categorieProduit.codeCategorie = :codeCategorie  
    AND pm.dateAjout = (
        SELECT MAX(p.dateAjout) 
        FROM PrixMarche p 
        WHERE p.produit.id = pm.produit.id 
        AND p.produit.categorieProduit.codeCategorie = :codeCategorie  
    )
    """)
    List<PrixMarche> findLatestPricesByCategorie(@Param("codeCategorie") String codeCategorie, Pageable pageable);
    // @Query("""
    // SELECT pm FROM PrixMarche pm 
    // WHERE pm.produit.categorieProduit.codeCategorie = :codeCategorie 
    // ORDER BY pm.dateAjout DESC
    // """)
    // List<PrixMarche> findLatestPricesByCategorie(@Param("codeCategorie") String codeCategorie, Pageable pageable);

    @Query("SELECT s FROM PrixMarche s WHERE " +
    "(:marche IS NULL OR s.marche.nomMarche = :marche) AND " +
    "(prixUnite1 IS NULL OR s.prixUnite1 >= prixUnite1) AND " +
    "(prixUnite2 IS NULL OR s.prixUnite2 <= prixUnite2) " +
    "ORDER BY s.dateAjout DESC")
    Page<PrixMarche> findByPrixByCritere(
    @Param("marche") String marche,
    @Param("prixUnite1") Double prixUnite1,
    @Param("prixUnite2") Integer prixUnite2,
    Pageable pageable
    );

    @Query("SELECT s FROM PrixMarche s WHERE " +
    "(:marche IS NULL OR s.marche.nomMarche = :marche) AND " +
    "(prixUnite1 IS NULL OR s.prixUnite1 >= prixUnite1) AND " +
    "(prixUnite2 IS NULL OR s.prixUnite2 <= prixUnite2) " +
    "ORDER BY s.dateAjout DESC")
    Page<PrixMarche> findMarcheByCritere(
    @Param("marche") String marche,
    @Param("prixUnite1") Double prixUnite1,
    @Param("prixUnite2") Integer prixUnite2,
    Pageable pageable);
    PrixMarche findByCodePrix(String codePrix);
    List<PrixMarche> findByMarche_CodeMarche(String codeMarche, Pageable p);
    // List<PrixMarche> findByMagasin_CodeMagasin(String codeMagasin, Pageable p);
    List<PrixMarche> findByEnqueteCollecte_Commune_Nom(String nomCommune);
    List<PrixMarche> findByEnqueteCollecte_Commune_Departement_Province_Nom(String nom);
    List<PrixMarche> findByProduit_CodeProduit(String codeProduit, Pageable p);
    List<PrixMarche> findByEnqueteur_CodeEnqueteurAndStatut(String codeEnqueteur, String string);
    List<PrixMarche> findByEnqueteur_CodeEnqueteurAndMarche_CodeMarcheAndStatut(String code, String codeMarche,
            String string); 

    @Query("""
        SELECT p FROM PrixMarche p
        LEFT JOIN FETCH p.donneesSpecifiques d
        LEFT JOIN FETCH d.caracteristique
        WHERE p.idPrixMarche = :id
    """)
    Optional<PrixMarche> findWithDetails(Long id);
}
