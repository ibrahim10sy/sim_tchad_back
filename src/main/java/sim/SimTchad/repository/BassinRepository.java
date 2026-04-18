package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.BassinProduction;

@Repository
public interface BassinRepository extends JpaRepository<BassinProduction, Long> {

    BassinProduction findByCodeBassin(String codeBassin);

    BassinProduction findByIdBassin(Long idBassin);
}
