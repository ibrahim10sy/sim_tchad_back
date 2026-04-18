package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Filiere;

@Repository
public interface FiliereRepository  extends JpaRepository<Filiere , Long>{

    Filiere findByIdFiliere(Long idFiliere);

    Filiere findByLibelle(String libelle);

    Filiere findByCodeFiliere(String libelle);
    
    @Query("SELECT COALESCE(MAX(e.idFiliere), 0) FROM Filiere e")
    Long findMaxIdFiliere();
}
