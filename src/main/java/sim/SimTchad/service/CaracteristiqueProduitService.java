package sim.SimTchad.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.dto.CaracteristiqueProduitDTO;
import sim.SimTchad.dto.CaracteristiqueProduitRequest;
import sim.SimTchad.model.CaracteristiqueProduit;
import sim.SimTchad.model.Produit;
import sim.SimTchad.repository.CaracteristiqueProduitRepository;
import sim.SimTchad.repository.DonneeSpecifiqueRepository;
import sim.SimTchad.repository.ProduitRepository;

@Service
@RequiredArgsConstructor
public class CaracteristiqueProduitService {

    private final CaracteristiqueProduitRepository repository;
    private final ProduitRepository produitRepository;
    private final DonneeSpecifiqueRepository donneeSpecifiqueRepository;

    // =========================
    // 🔥 GET BY PRODUIT
    // =========================
    public List<CaracteristiqueProduitDTO> getByProduit(Long idProduit) {
        return repository.findByProduit_IdProduit(idProduit)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // =========================
    // 🔥 GET BY ID
    // =========================
    public CaracteristiqueProduitDTO getById(Long id) {
        CaracteristiqueProduit c = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caracteristique introuvable"));

        return mapToDTO(c);
    }

    // =========================
    // 🔥 CREATE
    // =========================
    public CaracteristiqueProduitDTO create(CaracteristiqueProduitRequest request) {

        Produit produit = produitRepository.findById(request.getIdProduit())
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));

        CaracteristiqueProduit c = new CaracteristiqueProduit();
        c.setNom(request.getNom());
        c.setType(request.getType());
        c.setProduit(produit);

        return mapToDTO(repository.save(c));
    }

    // =========================
    // 🔥 UPDATE
    // =========================
    public CaracteristiqueProduitDTO update(Long id, CaracteristiqueProduitRequest request) {

        CaracteristiqueProduit c = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caracteristique introuvable"));

        c.setNom(request.getNom());
        c.setType(request.getType());

        if (request.getIdProduit() != null) {
            Produit produit = produitRepository.findById(request.getIdProduit())
                    .orElseThrow(() -> new RuntimeException("Produit introuvable"));
            c.setProduit(produit);
        }

        return mapToDTO(repository.save(c));
    }

    public List<CaracteristiqueProduitDTO> getAll() {

        return repository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // =========================
    // 🔥 DELETE (sécurisé)
    // =========================
    public void delete(Long id) {

        if (donneeSpecifiqueRepository.existsByCaracteristique_Id(id)) {
            throw new RuntimeException("Impossible de supprimer : déjà utilisé");
        }

        CaracteristiqueProduit c = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caracteristique introuvable"));

        repository.delete(c);
    }

    // =========================
    // 🔥 MAPPING DTO
    // =========================
    private CaracteristiqueProduitDTO mapToDTO(CaracteristiqueProduit c) {

        CaracteristiqueProduitDTO dto = new CaracteristiqueProduitDTO();

        dto.setId(c.getId());
        dto.setNom(c.getNom());
        dto.setType(c.getType());

        if (c.getProduit() != null) {
            dto.setIdProduit(c.getProduit().getIdProduit());
            dto.setCodeProduit(c.getProduit().getCodeProduit());
            dto.setNomProduit(c.getProduit().getNomProduit());
        }

        return dto;
    }
}