package sim.SimTchad.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.model.EquivalenceUnite;
import sim.SimTchad.repository.EquivalenceRepository;

@Service
@RequiredArgsConstructor
public class EquivalenceService {

    private final EquivalenceRepository repository;

    public EquivalenceUnite create(EquivalenceUnite equivalence) {

        // // 🔥 Vérification doublon
        // Optional<EquivalenceUnite> existing = repository
        //         .findByProduitIdProduitAndUniteConventionnelleIdUniteAndCommuneIdCommune(
        //                 equivalence.getProduit().getIdProduit(),
        //                 equivalence.getUniteConventionnelle().getIdUnite(),
        //                 equivalence.getCommune().getIdCommune()
        //         );

        // if (existing.isPresent()) {
        //     throw new RuntimeException("Cette équivalence existe déjà !");
        // }

        return repository.save(equivalence);
    }

    public EquivalenceUnite update(Long id, EquivalenceUnite equivalence) {

        EquivalenceUnite existing = getById(id);

        existing.setEquivalenceUnite(equivalence.getEquivalenceUnite());
        existing.setProduit(equivalence.getProduit());
        existing.setUniteConventionnelle(equivalence.getUniteConventionnelle());
        existing.setCommune(equivalence.getCommune());

        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public EquivalenceUnite getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equivalence non trouvée"));
    }

    public List<EquivalenceUnite> getAll() {
        return repository.findAll();
    }

   
    public List<EquivalenceUnite> getByProduitAndCommune(Long produitId, Long communeId) {
        return repository.findByProduitIdProduitAndCommuneIdCommune(produitId, communeId);
    }

   
    public List<EquivalenceUnite> getByProduit(Long produitId) {
        return repository.findByProduitIdProduit(produitId);
    }

   
    public List<EquivalenceUnite> getByCommune(Long communeId) {
        return repository.findByCommuneIdCommune(communeId);
    }
}