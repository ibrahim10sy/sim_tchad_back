package sim.SimTchad.repository;

import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Validation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ValidationRepository extends JpaRepository<Validation, Long>{


    List<Validation> findByProduitContainingIgnoreCase(String produit);
    List<Validation> findByCategorieContainingIgnoreCase(String categorie);
    List<Validation> findByMarcheContainingIgnoreCase(String marche);

    @Query("""
    SELECT v FROM Validation v
    WHERE v.idValidation = (
        SELECT MAX(v2.idValidation)
        FROM Validation v2
        WHERE v2.produit = v.produit
        AND v2.marche = v.marche
    )
        ORDER BY v.marche, v.produit
    """)
    List<Validation> findDerniersPrixParMarcheEtProduit();

    @Query("""
    SELECT v FROM Validation v
    WHERE LOWER(v.produit) LIKE LOWER(CONCAT(:prefix, '%'))
    AND v.idValidation = (
        SELECT MAX(v2.idValidation)
        FROM Validation v2
        WHERE v2.produit = v.produit
        AND v2.marche = v.marche
    )
    ORDER BY v.marche
""")
List<Validation> findDerniersPrixParProduit(@Param("prefix") String prefix);


    @Query("""
    SELECT v FROM Validation v
    WHERE v.marche = :marche
    AND v.idValidation = (
        SELECT MAX(v2.idValidation)
        FROM Validation v2
        WHERE v2.produit = v.produit
        AND v2.marche = v.marche
    )
    ORDER BY v.produit
""")
List<Validation> findDerniersPrixParMarche(@Param("marche") String marche);


@Query("""
    SELECT v FROM Validation v
    WHERE v.sousCategorie = :categorie
    AND v.idValidation = (
        SELECT MAX(v2.idValidation)
        FROM Validation v2
        WHERE v2.produit = v.produit
        AND v2.marche = v.marche
    )
    ORDER BY v.marche, v.produit
""")
List<Validation> findDerniersPrixParCategorie(@Param("categorie") String categorie);


}
