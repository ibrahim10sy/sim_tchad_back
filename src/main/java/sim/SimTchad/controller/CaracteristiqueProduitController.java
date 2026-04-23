package sim.SimTchad.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.dto.CaracteristiqueProduitDTO;
import sim.SimTchad.dto.CaracteristiqueProduitRequest;
import sim.SimTchad.service.CaracteristiqueProduitService;

@RestController
@RequestMapping("/api/caracteristiques")
@RequiredArgsConstructor
public class CaracteristiqueProduitController {

    private final CaracteristiqueProduitService service;

    // =========================
    // 🔥 GET BY PRODUIT
    // =========================
    @GetMapping("/produit/{idProduit}")
    public ResponseEntity<List<CaracteristiqueProduitDTO>> getByProduit(@PathVariable Long idProduit) {
        return ResponseEntity.ok(service.getByProduit(idProduit));
    }

    // =========================
    // 🔥 GET BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<CaracteristiqueProduitDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // =========================
    // 🔥 CREATE
    // =========================
    @PostMapping
    public ResponseEntity<CaracteristiqueProduitDTO> create(
            @RequestBody CaracteristiqueProduitRequest request
    ) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<CaracteristiqueProduitDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
    
    // =========================
    // 🔥 UPDATE
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<CaracteristiqueProduitDTO> update(
            @PathVariable Long id,
            @RequestBody CaracteristiqueProduitRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    // =========================
    // 🔥 DELETE
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Supprimé avec succès");
    }
}
