package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.TypeActeur;

@Repository
public interface TypeActeurRepository extends JpaRepository<TypeActeur, Long>{

    TypeActeur findByIdTypeActeur(Long idTypeActeur);

    TypeActeur findByLibelle(String libelle);

    TypeActeur findByCodeTypeActeur(String codeTypeActeur);

    
      @Query("SELECT COALESCE(MAX(e.idTypeActeur), 0) FROM TypeActeur e")
    Long findMaxIdTypeActeur();
}
