package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sim.SimTchad.model.Offre;

public interface OffreRepository  extends JpaRepository<Offre,Long>{

     Offre findByCodeOffre(String codeOffre);
      
    
}
