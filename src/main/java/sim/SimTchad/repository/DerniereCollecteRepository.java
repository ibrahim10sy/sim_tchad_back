package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sim.SimTchad.model.DerniereCollecte;

public interface DerniereCollecteRepository 
    extends JpaRepository<DerniereCollecte, Long> {
}
