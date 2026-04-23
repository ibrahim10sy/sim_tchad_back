package sim.SimTchad.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sim.SimTchad.dto.DonneeSpecifiqueRequest;
import sim.SimTchad.model.DonneeSpecifique;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.service.DonneeSpecifiqueService;

@RestController
@RequestMapping("/api/donnees-specifiques")
@RequiredArgsConstructor
public class DonneeSpecifiqueController {

    private final DonneeSpecifiqueService service;

    // =========================
    // 🔥 CREATE / SAVE ALL
    // =========================
    @PostMapping("/{prixMarcheId}")
    public ResponseEntity<List<DonneeSpecifique>> saveAll(
            @PathVariable  PrixMarche prixMarche,
            @RequestBody List<DonneeSpecifiqueRequest> requests) {
        return ResponseEntity.ok(service.saveAll(prixMarche, requests));
    }

    @PutMapping("/update/{prixMarcheId}")
    public ResponseEntity<List<DonneeSpecifique>> updateAll(
            @PathVariable Long prixMarcheId,
            @RequestBody List<DonneeSpecifiqueRequest> requests) {
        return ResponseEntity.ok(service.updateAll(prixMarcheId, requests));
    }
}
