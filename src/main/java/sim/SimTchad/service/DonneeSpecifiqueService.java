package sim.SimTchad.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.dto.DonneeSpecifiqueRequest;
import sim.SimTchad.model.CaracteristiqueProduit;
import sim.SimTchad.model.DonneeSpecifique;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.repository.CaracteristiqueProduitRepository;
import sim.SimTchad.repository.DonneeSpecifiqueRepository;
import sim.SimTchad.repository.PrixMarcheRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DonneeSpecifiqueService {

    private final DonneeSpecifiqueRepository repository;
    private final PrixMarcheRepository prixMarcheRepository;
    private final CaracteristiqueProduitRepository caracteristiqueRepository;

    // public List<DonneeSpecifique> saveAll(Long prixMarcheId,
    // List<DonneeSpecifiqueRequest> requests) {

    // PrixMarche prixMarche = prixMarcheRepository.findById(prixMarcheId)
    // .orElseThrow(() -> new RuntimeException("PrixMarche introuvable"));

    // // 🔥 récupérer tous les IDs
    // List<Long> ids = requests.stream()
    // .map(DonneeSpecifiqueRequest::getCaracteristiqueId)
    // .toList();

    // // 🔥 charger en une seule requête
    // Map<Long, CaracteristiqueProduit> caracteristiques =
    // caracteristiqueRepository
    // .findAllById(ids)
    // .stream()
    // .collect(Collectors.toMap(CaracteristiqueProduit::getId, c -> c));

    // // 🔥 mapping
    // List<DonneeSpecifique> list = requests.stream().map(req -> {

    // CaracteristiqueProduit c = caracteristiques.get(req.getCaracteristiqueId());

    // if (c == null) {
    // throw new RuntimeException("Caracteristique introuvable : " +
    // req.getCaracteristiqueId());
    // }

    // DonneeSpecifique d = new DonneeSpecifique();
    // d.setPrixMarche(prixMarche);
    // d.setCaracteristique(c);
    // d.setValeur(req.getValeur());

    // return d;

    // }).toList();

    // return repository.saveAll(list);
    // }

    public List<DonneeSpecifique> saveAll(PrixMarche prixMarche, List<DonneeSpecifiqueRequest> requests) {

        List<Long> ids = requests.stream()
                .map(DonneeSpecifiqueRequest::getCaracteristiqueId)
                .toList();

        Map<Long, CaracteristiqueProduit> caracteristiques = caracteristiqueRepository
                .findAllById(ids)
                .stream()
                .collect(Collectors.toMap(CaracteristiqueProduit::getId, c -> c));

        List<DonneeSpecifique> list = new ArrayList<>();

        for (DonneeSpecifiqueRequest req : requests) {

            CaracteristiqueProduit c = caracteristiques.get(req.getCaracteristiqueId());

            if (c == null) {
                throw new RuntimeException("Caracteristique introuvable : " + req.getCaracteristiqueId());
            }

            DonneeSpecifique d = new DonneeSpecifique();
            d.setPrixMarche(prixMarche); // 🔥 IMPORTANT: lié après save
            d.setCaracteristique(c);
            d.setValeur(req.getValeur());

            list.add(d);
        }

        return repository.saveAll(list);
    }

    @Transactional
    public List<DonneeSpecifique> updateAll(Long prixMarcheId, List<DonneeSpecifiqueRequest> requests) {

        PrixMarche prixMarche = prixMarcheRepository.findById(prixMarcheId)
                .orElseThrow(() -> new RuntimeException("PrixMarche introuvable"));

        // 🔥 1. supprimer anciennes données
        List<DonneeSpecifique> oldData = repository.findByPrixMarche_IdPrixMarche(prixMarcheId);

        repository.deleteAll(oldData);

        // 🔥 2. charger caractéristiques en batch
        List<Long> ids = requests.stream()
                .map(DonneeSpecifiqueRequest::getCaracteristiqueId)
                .toList();

        Map<Long, CaracteristiqueProduit> caracteristiques = caracteristiqueRepository
                .findAllById(ids)
                .stream()
                .collect(Collectors.toMap(CaracteristiqueProduit::getId, c -> c));

        // 🔥 3. reconstruire nouvelles données
        List<DonneeSpecifique> list = requests.stream().map(req -> {

            CaracteristiqueProduit c = caracteristiques.get(req.getCaracteristiqueId());

            if (c == null) {
                throw new RuntimeException("Caracteristique introuvable : " + req.getCaracteristiqueId());
            }

            DonneeSpecifique d = new DonneeSpecifique();
            d.setPrixMarche(prixMarche);
            d.setCaracteristique(c);
            d.setValeur(req.getValeur());

            return d;

        }).toList();

        return repository.saveAll(list);
    }

}
