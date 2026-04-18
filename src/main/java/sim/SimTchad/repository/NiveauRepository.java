package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import sim.SimTchad.model.NiveauApprovisionnement;

public interface NiveauRepository extends JpaRepository<NiveauApprovisionnement,Long>{
    
    NiveauApprovisionnement findByIdNiveauApprovisionnement(Long idNiveauApprovisionnement);

    NiveauApprovisionnement findByLibelle(String libelle);

      @Query("SELECT COALESCE(MAX(e.idNiveauApprovisionnement), 0) FROM NiveauApprovisionnement e")
    Long findMaxIdNiveauApprovisionnement();
    
    NiveauApprovisionnement findByCodeNiveau(String codeNiveau);
}
