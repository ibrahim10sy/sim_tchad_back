package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.UniteConventionnelle;

import java.util.List;

import org.springframework.data.repository.query.Param;

@Repository
public interface UniteRepository extends JpaRepository<UniteConventionnelle, Long>{

    UniteConventionnelle findByIdUnite(Long id);

    UniteConventionnelle findByLibelle(String libelle);

    // UniteConventionnelle findByCodeUnite(String codeUnite);

    // @Query("SELECT COALESCE(MAX(e.idUnite), 0) FROM Unite e")
    // Long findMaxIdUnite();

  //   @Query("SELECT u FROM Unite u " +
  //      "JOIN u.typeMarche tm " +
  //      "WHERE u.region.nom = :nom " +
  //      "AND NOT EXISTS (SELECT tm2 FROM TypeMarche tm2 WHERE tm2 MEMBER OF u.typeMarche AND tm2.libelle <> :libelle)")
  // List<Unite> findByRegionAndAllTypeMarcheLibelle(@Param("nom") String nom, @Param("libelle") String libelle);

    // List<Unite> findByProvince_NomAndTypeMarche_Libelle(String nom,String libelle);
}
