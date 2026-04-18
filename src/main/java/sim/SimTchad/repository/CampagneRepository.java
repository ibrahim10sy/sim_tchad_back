package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Campagne;

@Repository
public interface CampagneRepository extends JpaRepository<Campagne, Long> {

    Campagne findByCodeCampagne(String codeCampagne);

    Campagne findByIdCampagne(Long idCampagne);
}
