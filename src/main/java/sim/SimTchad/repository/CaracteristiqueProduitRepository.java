package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.CaracteristiqueProduit;

@Repository
public interface CaracteristiqueProduitRepository extends JpaRepository<CaracteristiqueProduit, Long> {

    List<CaracteristiqueProduit> findByProduit_IdProduit(Long idProduit);
    List<CaracteristiqueProduit> findAll();
}
