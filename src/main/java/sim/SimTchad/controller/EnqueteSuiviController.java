package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.EnqueteSuivi;
import sim.SimTchad.model.EnqueteSuiviDTO;
import sim.SimTchad.service.EnqueteSuiviService;

@RestController
@RequestMapping("/api/enquete-suivis")
public class EnqueteSuiviController {
    
    @Autowired
    EnqueteSuiviService cService;

    @PostMapping
    @Operation(summary = "Création de EnqueteSuivi")
    public ResponseEntity<EnqueteSuivi> create(@RequestBody EnqueteSuivi n) throws Exception {
        return new ResponseEntity<>(cService.createEnqueteSuivi(n), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un EnqueteSuivi")
    public ResponseEntity<EnqueteSuivi> update(@RequestBody EnqueteSuivi n, @PathVariable String id) throws Exception {
        return new ResponseEntity<>(cService.updateEnqueteSuivi(n, id), HttpStatus.OK);
    }

    @GetMapping("/all-fiche")
    @Operation(summary = "Récuperer toutes les fiches")
    public ResponseEntity<List<EnqueteSuiviDTO>> getAllPrix() {
        List<EnqueteSuiviDTO> result = cService.getAllFicheWithPrix();
        return ResponseEntity.ok(result);
    }

    @GetMapping
    @Operation(summary = "Liste des EnqueteSuivis")
    public ResponseEntity<List<EnqueteSuivi>> getAll() {
        return new ResponseEntity<>(cService.getAllEnqueteSuivis(), HttpStatus.OK);
    }

    @GetMapping("/{numFiche}")
    @Operation(summary = "Récuperer un EnqueteSuivi par numéro de fiche")
    public ResponseEntity<EnqueteSuivi> getById(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getId(numFiche), HttpStatus.OK);
    }

    @GetMapping("/check/{numFiche}")
    @Operation(summary = "Vérifier un EnqueteSuivi par numéro de fiche")
    public ResponseEntity<EnqueteSuivi> getByNumFiche(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getEnquete(numFiche), HttpStatus.OK);
    }

    @DeleteMapping("/{numFiche}")
    @Operation(summary = "Suppression d'un EnqueteSuivi")
    public String supprimer(@PathVariable String numFiche) {
        return cService.deleteByNumEnqueteSuivi(numFiche);
    }
}