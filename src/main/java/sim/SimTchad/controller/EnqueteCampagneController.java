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
import sim.SimTchad.model.EnqueteCampagne;
import sim.SimTchad.model.EnqueteCampagneDTO;
import sim.SimTchad.service.EnqueteCampagneService;


@RestController
@RequestMapping("/api/enquete-campagnes")
public class EnqueteCampagneController {

    @Autowired
    EnqueteCampagneService cService;

    @PostMapping
    @Operation(summary = "Création de EnqueteCampagne")
    public ResponseEntity<EnqueteCampagne> create(@RequestBody EnqueteCampagne n) throws Exception {
        return new ResponseEntity<>(cService.createEnqueteCampagne(n), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un EnqueteCampagne")
    public ResponseEntity<EnqueteCampagne> update(@RequestBody EnqueteCampagne n, @PathVariable String id) throws Exception {
        return new ResponseEntity<>(cService.updateEnqueteCampagne(n, id), HttpStatus.OK);
    }

    @GetMapping("/all-fiche")
    @Operation(summary = "Récuperer toutes les fiches avec prix")
    public ResponseEntity<List<EnqueteCampagneDTO>> getAllPrix() {
        List<EnqueteCampagneDTO> result = cService.getAllFicheWithPrix();
        return ResponseEntity.ok(result);
    }

    @GetMapping
    @Operation(summary = "Liste des EnqueteCampagnes")
    public ResponseEntity<List<EnqueteCampagne>> getAll() {
        return new ResponseEntity<>(cService.getAllEnqueteCampagnes(), HttpStatus.OK);
    }

    @GetMapping("/{numFiche}")
    @Operation(summary = "Récuperer un EnqueteCampagne par numéro de fiche")
    public ResponseEntity<EnqueteCampagne> getById(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getId(numFiche), HttpStatus.OK);
    }

    @GetMapping("/check/{numFiche}")
    @Operation(summary = "Vérifier une EnqueteCampagne par numéro de fiche")
    public ResponseEntity<EnqueteCampagne> getByNumFiche(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getEnquete(numFiche), HttpStatus.OK);
    }

    @DeleteMapping("/{numFiche}")
    @Operation(summary = "Suppression d'une EnqueteCampagne")
    public String supprimer(@PathVariable String numFiche) {
        return cService.deleteByNumEnqueteCampagne(numFiche);
    }
}