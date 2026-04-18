package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Marche;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface MarcheRepository extends JpaRepository<Marche, Long> {

    List<Marche> findByTypeMarcheIdTypeMarche(Long id);

    // List<Marche> findByEnqueteurIdEnqueteur(Long idEnqueteur);

//     List<Marche> findByActeurCodeActeur(String codeActeur);

    List<Marche> findByEnqueteurCodeEnqueteur(String codeEnqueteur);
    List<Marche> findByCommune_Departement_Province_Nom(String nom);

    @Query("SELECT COALESCE(MAX(e.idMarche), 0) FROM Marche e")
    Long findMaxIdMarche();

    @Query("SELECT s FROM Marche s WHERE "
            + "(:localite IS NULL OR s.localite = :localite ) AND "
            + "(:typeMarche IS NULL OR s.typeMarche.libelle = :typeMarche)"
            + "ORDER BY s.dateAjout DESC")
    Page<Marche> findMarcheByCritere(
            @Param("localite") String localite,
            @Param("typeMarche") String typeMarche,
            Pageable pageable);

    Marche findByCodeMarche(String codeMarche);

}
