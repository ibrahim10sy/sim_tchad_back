package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sim.SimTchad.model.DernierPrixMarche;

public interface DernierPrixMarcheRepository 
    extends JpaRepository<DernierPrixMarche, Long> {
}
