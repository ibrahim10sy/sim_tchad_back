package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.SuiviCampagne;
import sim.SimTchad.service.SuiviCampagneService;

@RestController
@RequestMapping("/api/suiviCampagnes")
public class SuiviCampagneController {

    @Autowired
    private SuiviCampagneService vService;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer un suivi campagne")
    public ResponseEntity<SuiviCampagne> createSuiviCampagne(@RequestBody SuiviCampagne suivi) {
        return new ResponseEntity<>(vService.createSuiviCampagne(suivi), HttpStatus.CREATED);
    }

    @PostMapping("/batch")
    @Operation(summary = "Créer une liste de suivi campagnes")
    public ResponseEntity<List<SuiviCampagne>> createSuiviCampagnes(@RequestBody List<SuiviCampagne> suivis) {
        return new ResponseEntity<>(vService.createSuiviCampagneList(suivis), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeSuiviCampagne}")
    @Operation(summary = "Modifier un suivi campagne")
    public ResponseEntity<SuiviCampagne> updateSuiviCampagne(
            @PathVariable String codeSuiviCampagne,
            @RequestBody SuiviCampagne suivi
    ) {
        return new ResponseEntity<>(vService.updateSuiviCampagne(suivi, codeSuiviCampagne), HttpStatus.OK);
    }

    // ========================= ACTIVATION / DESACTIVATION =========================
    @PutMapping("/{codeSuiviCampagne}/enable")
    @Operation(summary = "Activer un suivi campagne")
    public ResponseEntity<String> enableSuiviCampagne(@PathVariable String codeSuiviCampagne) throws Exception {
        vService.enableSuiviCampagne(codeSuiviCampagne);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/{codeSuiviCampagne}/disable")
    @Operation(summary = "Désactiver un suivi campagne")
    public ResponseEntity<String> disableSuiviCampagne(@PathVariable String codeSuiviCampagne) throws Exception {
        vService.disableSuiviCampagne(codeSuiviCampagne);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    @PutMapping("/batch/{numFiche}/enable")
    @Operation(summary = "Activer tous les suivis campagne d'une fiche")
    public ResponseEntity<String> enableAll(@PathVariable String numFiche) throws Exception {
        vService.enableAll(numFiche);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/batch/{numFiche}/disable")
    @Operation(summary = "Désactiver tous les suivis campagne d'une fiche")
    public ResponseEntity<String> disableAll(@PathVariable String numFiche) throws Exception {
        vService.disableAll(numFiche);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{codeSuiviCampagne}")
    @Operation(summary = "Récupérer un suivi campagne par code")
    public ResponseEntity<SuiviCampagne> getById(@PathVariable String codeSuiviCampagne) throws Exception {
        return ResponseEntity.ok(vService.getById(codeSuiviCampagne));
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les suivis campagne")
    public ResponseEntity<List<SuiviCampagne>> getAll() {
        return ResponseEntity.ok(vService.getAllSuiviCampagnes());
    }

    @GetMapping("/batch/{numFiche}")
    @Operation(summary = "Récupérer tous les suivis campagne par numéro de fiche")
    public ResponseEntity<List<SuiviCampagne>> getAllByFiche(@PathVariable String numFiche) {
        return ResponseEntity.ok(vService.getAllByNumFiche(numFiche));
    }

    @GetMapping("/enqueteur/{codeEnqueteur}/pending")
    @Operation(summary = "Récupérer les suivis campagne non validés par un enquêteur")
    public ResponseEntity<List<SuiviCampagne>> getPendingByEnqueteur(@PathVariable String codeEnqueteur) {
        return ResponseEntity.ok(vService.getAllByEnqueteurAndStatutFalse(codeEnqueteur));
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeSuiviCampagne}")
    @Operation(summary = "Supprimer un suivi campagne")
    public ResponseEntity<String> deleteSuiviCampagne(@PathVariable String codeSuiviCampagne) {
        return ResponseEntity.ok(vService.deleteSuiviCampagne(codeSuiviCampagne));
    }
}