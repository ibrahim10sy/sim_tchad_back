package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sim.SimTchad.model.AvantDernierPrixMarche;

public interface AvantDernierPrixMarcheRepository 
    extends JpaRepository<AvantDernierPrixMarche, Long> {
}
