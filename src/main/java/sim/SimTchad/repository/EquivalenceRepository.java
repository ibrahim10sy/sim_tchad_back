package sim.SimTchad.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.EquivalenceUnite;

@Repository
public interface EquivalenceRepository extends JpaRepository<EquivalenceUnite, Long> {

    // 🔹 Trouver toutes les équivalences d’un produit dans une commune
    List<EquivalenceUnite> findByProduitIdProduitAndCommuneIdCommune(Long produitId, Long communeId);

    // 🔹 Trouver toutes les équivalences d’un produit
    List<EquivalenceUnite> findByProduitIdProduit(Long produitId);

    // 🔹 Trouver toutes les équivalences d’une commune
    List<EquivalenceUnite> findByCommuneIdCommune(Long communeId);

    // 🔹 Vérifier si une équivalence existe déjà (important avec ta logique métier)
    Optional<EquivalenceUnite> findByProduitIdProduitAndUniteConventionnelleIdUniteAndCommuneIdCommune(
            Long produitId,
            Long uniteId,
            Long communeId
    );
}