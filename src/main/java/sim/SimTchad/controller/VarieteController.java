package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Variete;
import sim.SimTchad.service.VarieteService;

@RestController
@RequestMapping("/api/varietes")
public class VarieteController {

    @Autowired
    private VarieteService varieteService;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer une variété")
    public ResponseEntity<Variete> createVariete(@RequestBody Variete variete) {
        return new ResponseEntity<>(varieteService.createVariete(variete), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeVariete}")
    @Operation(summary = "Modifier une variété")
    public ResponseEntity<Variete> updateVariete(@RequestBody Variete variete, 
                                                 @PathVariable String codeVariete) {
        return new ResponseEntity<>(varieteService.updateVariete(variete, codeVariete), HttpStatus.OK);
    }

    // ========================= ACTIVATION / DESACTIVATION =========================
    @PutMapping("/enable/{codeVariete}")
    @Operation(summary = "Activer une variété")
    public ResponseEntity<String> enableVariete(@PathVariable String codeVariete) throws Exception {
        varieteService.enableVariete(codeVariete);
        return new ResponseEntity<>("Activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/disable/{codeVariete}")
    @Operation(summary = "Désactiver une variété")
    public ResponseEntity<String> disableVariete(@PathVariable String codeVariete) throws Exception {
        varieteService.disableVariete(codeVariete);
        return new ResponseEntity<>("Désactivé avec succès", HttpStatus.ACCEPTED);
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{codeVariete}")
    @Operation(summary = "Récupérer une variété par code")
    public ResponseEntity<Variete> getVarieteById(@PathVariable String codeVariete) throws Exception {
        return new ResponseEntity<>(varieteService.getById(codeVariete), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Récupérer toutes les variétés")
    public ResponseEntity<List<Variete>> getAllVarietes() {
        return new ResponseEntity<>(varieteService.getAllVarietes(), HttpStatus.OK);
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeVariete}")
    @Operation(summary = "Supprimer une variété")
    public ResponseEntity<String> deleteVariete(@PathVariable String codeVariete) {
        return ResponseEntity.ok(varieteService.deleteVariete(codeVariete));
    }
}