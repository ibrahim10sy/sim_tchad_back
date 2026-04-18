package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.Commune;

@Repository
public interface ActeurRepository extends JpaRepository<Acteur, Long> {

    Acteur findByIdActeur(Long idActeur);

    Acteur findByWhatsApp(String whatsApp);

    Acteur findByEmail(String email);

    Acteur findByCodeActeur(String code);

    Acteur findByNomActeur(String nomActeur);

    Acteur findByEmailAndPassword(String email, String Password);

    List<Acteur> findByTypeActeur_Libelle(String libelle);

    @Query("SELECT COALESCE(MAX(e.idActeur), 1) FROM Acteur e")
    Long findMaxIdActeur();

    //  @Query("""
    //     SELECT DISTINCT m.acteur 
    //     FROM Marche m 
    //     WHERE m.enqueteur.codeEnqueteur = :codeEnqueteur
    // """)
    // List<Acteur> findActeursByEnqueteur(String codeEnqueteur);
}
