package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Commune;

@Repository
public interface CommuneRepository extends JpaRepository<Commune,Long>{

    Commune findByNom(String nom);

    List<Commune> findByDepartementIdDepartement(Long id);

    Commune findByCodeCommune(String nom);

    @Query("SELECT COALESCE(MAX(e.idCommune), 0) FROM Commune e")
    Long findMaxIdCommune();

    List<Commune> findByDepartementCodeDepartement(String code);

      @Query("""
        SELECT DISTINCT m.commune 
        FROM Marche m 
        WHERE m.enqueteur.codeEnqueteur = :codeEnqueteur
    """)
    List<Commune> findCommunesByEnqueteur(String codeEnqueteur);
    
    @Query("""
        SELECT DISTINCT m.commune 
        FROM Magasin m 
        WHERE m.acteur.codeActeur = :codeActeur
    """)
    List<Commune> findCommunesByEnqueteurMagasin(String codeActeur);

    Commune findByIdCommune(Long idCommune);

}
