package sim.SimTchad.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.model.EquivalenceUnite;
import sim.SimTchad.service.EquivalenceService;

@RestController
@RequestMapping("/api/equivalences")
@RequiredArgsConstructor
@CrossOrigin("*")
public class EquivalenceController {

    private final EquivalenceService service;

    // 🔹 CREATE
    @PostMapping
    public ResponseEntity<?> create(@RequestBody EquivalenceUnite equivalence) {
        return ResponseEntity.ok(service.create(equivalence));
    }

    // 🔹 UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody EquivalenceUnite equivalence) {
        return ResponseEntity.ok(service.update(id, equivalence));
    }

    // 🔹 DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Supprimé avec succès");
    }

    // 🔹 GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // 🔹 GET ALL
    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // 🔹 GET PAR PRODUIT + COMMUNE
    @GetMapping("/produit/{produitId}/commune/{communeId}")
    public ResponseEntity<?> getByProduitAndCommune(
            @PathVariable Long produitId,
            @PathVariable Long communeId) {

        return ResponseEntity.ok(
                service.getByProduitAndCommune(produitId, communeId)
        );
    }

    // 🔹 GET PAR PRODUIT
    @GetMapping("/produit/{produitId}")
    public ResponseEntity<?> getByProduit(@PathVariable Long produitId) {
        return ResponseEntity.ok(service.getByProduit(produitId));
    }

    // 🔹 GET PAR COMMUNE
    @GetMapping("/commune/{communeId}")
    public ResponseEntity<?> getByCommune(@PathVariable Long communeId) {
        return ResponseEntity.ok(service.getByCommune(communeId));
    }
}
