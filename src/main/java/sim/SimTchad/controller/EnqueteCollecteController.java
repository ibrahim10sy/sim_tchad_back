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
import sim.SimTchad.model.EnqueteCollecte;
import sim.SimTchad.model.EnqueteCollecteDTO;
import sim.SimTchad.service.EnqueteCollecteService;

@RestController
@RequestMapping("/api/enquete-collectes")
public class EnqueteCollecteController {

    @Autowired
    EnqueteCollecteService cService;

    @PostMapping
    @Operation(summary = "Création de EnqueteCollecte")
    public ResponseEntity<EnqueteCollecte> create(@RequestBody EnqueteCollecte n) throws Exception {
        return new ResponseEntity<>(cService.createEnqueteCollecte(n), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un EnqueteCollecte")
    public ResponseEntity<EnqueteCollecte> update(@RequestBody EnqueteCollecte n, @PathVariable String id) throws Exception {
        return new ResponseEntity<>(cService.updateEnqueteCollecte(n, id), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Liste des EnqueteCollectes")
    public ResponseEntity<List<EnqueteCollecte>> getAll() {
        return new ResponseEntity<>(cService.getAllEnqueteCollectes(), HttpStatus.OK);
    }

    @GetMapping("/all-fiche")
    @Operation(summary = "Récuperer toutes les fiches et leur prix marché")
    public ResponseEntity<List<EnqueteCollecteDTO>> getAllPrix() {
        List<EnqueteCollecteDTO> result = cService.getAllFicheWithPrix();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/fiche/{numFiche}")
    public ResponseEntity<?> getFicheDetails(@PathVariable String numFiche) {
        try {
            EnqueteCollecteDTO dto = cService.getFicheWithPrix(numFiche);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Fiche non trouvée : " + ex.getMessage());
        }
    }

    @GetMapping("/{numFiche}")
    @Operation(summary = "Récuperer un EnqueteCollecte par numéro de fiche")
    public ResponseEntity<EnqueteCollecte> getById(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getId(numFiche), HttpStatus.OK);
    }

    @GetMapping("/check/{numFiche}")
    @Operation(summary = "Vérifier un EnqueteCollecte par numéro de fiche")
    public ResponseEntity<EnqueteCollecte> getByNumFiche(@PathVariable String numFiche) {
        return new ResponseEntity<>(cService.getEnquete(numFiche), HttpStatus.OK);
    }

    @DeleteMapping("/{numFiche}")
    @Operation(summary = "Suppression d'un EnqueteCollecte")
    public String supprimer(@PathVariable String numFiche) {
        return cService.deleteByNumEnqueteCollecte(numFiche);
    }
}