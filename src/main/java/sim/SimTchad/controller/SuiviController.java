package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.model.SuiviCampagne;
import sim.SimTchad.model.SuiviFlux;
import sim.SimTchad.service.SuiviFluxService;

@RestController
@RequestMapping("/api/suivis")
public class SuiviController {

    @Autowired
    private SuiviFluxService aService;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer un suivi flux")
    public ResponseEntity<SuiviFlux> createSuivi(@RequestBody SuiviFlux suivi) {
        return new ResponseEntity<>(aService.createSuivi(suivi), HttpStatus.CREATED);
    }

    @PostMapping("/batch")
    @Operation(summary = "Créer une liste de suivis flux")
    public ResponseEntity<List<SuiviFlux>> createSuiviBatch(@RequestBody List<SuiviFlux> suivis) {
        return new ResponseEntity<>(aService.createSuiviList(suivis), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeSuivi}")
    @Operation(summary = "Modifier un suivi flux")
    public ResponseEntity<SuiviFlux> updateSuivi(
            @PathVariable String codeSuivi,
            @RequestBody SuiviFlux suivi
    ) {
        return new ResponseEntity<>(aService.updateSuivi(suivi, codeSuivi), HttpStatus.OK);
    }

    // ========================= ACTIVATION / DESACTIVATION =========================
    @PutMapping("/{codeSuivi}/enable")
    @Operation(summary = "Activer un suivi flux")
    public ResponseEntity<String> enableSuivi(@PathVariable String codeSuivi) throws Exception {
        aService.enableSuivi(codeSuivi);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/{codeSuivi}/disable")
    @Operation(summary = "Désactiver un suivi flux")
    public ResponseEntity<String> disableSuivi(@PathVariable String codeSuivi) throws Exception {
        aService.disableSuivi(codeSuivi);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    @PutMapping("/batch/{numFiche}/enable")
    @Operation(summary = "Activer tous les suivis flux d'une fiche")
    public ResponseEntity<String> enableAll(@PathVariable String numFiche) throws Exception {
        aService.enableAll(numFiche);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/batch/{numFiche}/disable")
    @Operation(summary = "Désactiver tous les suivis flux d'une fiche")
    public ResponseEntity<String> disableAll(@PathVariable String numFiche) throws Exception {
        aService.disableAll(numFiche);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{codeSuivi}")
    @Operation(summary = "Récupérer un suivi flux par code")
    public ResponseEntity<SuiviFlux> getById(@PathVariable String codeSuivi) throws Exception {
        return ResponseEntity.ok(aService.getById(codeSuivi));
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les suivis flux")
    public ResponseEntity<List<SuiviFlux>> getAll() {
        return ResponseEntity.ok(aService.getAllSuivi());
    }

    @GetMapping("/batch/{numFiche}")
    @Operation(summary = "Récupérer tous les suivis flux par numéro de fiche")
    public ResponseEntity<List<SuiviFlux>> getAllByFiche(@PathVariable String numFiche) {
        return ResponseEntity.ok(aService.getAllByNumFiche(numFiche));
    }

    @GetMapping("/enqueteur/{codeEnqueteur}/pending")
    @Operation(summary = "Récupérer les suivis flux non validés par un enquêteur")
    public ResponseEntity<List<SuiviFlux>> getPendingByEnqueteur(@PathVariable String codeEnqueteur) {
        return ResponseEntity.ok(aService.getAllByEnqueteurAndStatutFalse(codeEnqueteur));
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeSuivi}")
    @Operation(summary = "Supprimer un suivi flux")
    public ResponseEntity<String> deleteSuivi(@PathVariable String codeSuivi) {
        return ResponseEntity.ok(aService.deleteSuivi(codeSuivi));
    }
}