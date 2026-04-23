package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.DonneeSpecifique;

@Repository
public interface DonneeSpecifiqueRepository extends JpaRepository<DonneeSpecifique, Long> {

    List<DonneeSpecifique> findByPrixMarche_IdPrixMarche(Long idPrixMarche);
    boolean existsByCaracteristique_Id(Long idCaracteristique);
}
