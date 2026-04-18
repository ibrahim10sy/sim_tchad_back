package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Variete;

@Repository
public interface VarieteRepository extends JpaRepository<Variete, Long> {

    Variete findByCodeVariete(String code);

}
