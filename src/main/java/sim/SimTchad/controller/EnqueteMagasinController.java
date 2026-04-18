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
import sim.SimTchad.model.EnqueteMagasin;
import sim.SimTchad.model.EnqueteMagasinDTO;
import sim.SimTchad.model.PrixMagasinDTO;
import sim.SimTchad.service.EnqueteMagasinService;

@RestController
@RequestMapping("/api/enquete-magasins")
public class EnqueteMagasinController {

    @Autowired
    EnqueteMagasinService cService;

    @PostMapping
    @Operation(summary = "Création de EnqueteMagasin")
    public ResponseEntity<EnqueteMagasin> create(@RequestBody EnqueteMagasin n) throws Exception {
        return new ResponseEntity<>(cService.createEnqueteMagasin(n), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un EnqueteMagasin")
    public ResponseEntity<EnqueteMagasin> update(@RequestBody EnqueteMagasin n, @PathVariable String id) throws Exception {
        return new ResponseEntity<>(cService.updateEnqueteMagasin(n, id), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Liste des EnqueteMagasins")
    public ResponseEntity<List<EnqueteMagasin>> getAll() {
        return new ResponseEntity<>(cService.getAllEnqueteMagasins(), HttpStatus.OK);
    }

    @GetMapping("/all-fiche")
    @Operation(summary = "Récuperer toutes les fiches et leur prix magasin")
    public ResponseEntity<List<EnqueteMagasinDTO>> getAllPrix() {
        List<EnqueteMagasinDTO> result = cService.getAllFicheWithPrix();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{numFiche}")
    @Operation(summary = "Récuperer un EnqueteMagasin par numéro de fiche")
    public ResponseEntity<EnqueteMagasin> getById(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getId(numFiche), HttpStatus.OK);
    }

    @GetMapping("/check/{numFiche}")
    @Operation(summary = "Vérifier un EnqueteMagasin par numéro de fiche")
    public ResponseEntity<EnqueteMagasin> getByNumFiche(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getEnquete(numFiche), HttpStatus.OK);
    }

    @DeleteMapping("/{numFiche}")
    @Operation(summary = "Suppression d'un EnqueteMagasin")
    public String supprimer(@PathVariable String numFiche) {
        return cService.deleteByNumEnqueteMagasin(numFiche);
    }
}