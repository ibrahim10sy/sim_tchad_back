package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sim.SimTchad.model.Demande;

public interface DemandeRepository extends JpaRepository<Demande,Long> {

    Demande findByCodeDemande(String codeDemande);

    Demande findByIdDemande(Long idDemande);
    
}
