package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Filiere;
import sim.SimTchad.service.FiliereService;

@RestController
@RequestMapping("/api/filieres")
public class FiliereController {

    @Autowired
    FiliereService filiereService;

    @PostMapping
    @Operation(summary = "Création d'une filière")
    public ResponseEntity<Filiere> createFilieres(@RequestBody Filiere filiere) {
        System.out.println(filiere.toString());
        return new ResponseEntity<>(filiereService.createFiliere(filiere), HttpStatus.CREATED);
    }

    @PutMapping("/{codeFiliere}")
    @Operation(summary = "Modification d'une filière")
    public ResponseEntity<Filiere> updateFilieres(@PathVariable String codeFiliere, @RequestBody Filiere filiere) {
        return new ResponseEntity<>(filiereService.updateFiliere(filiere, codeFiliere), HttpStatus.OK);
    }

    @PutMapping("/{codeFiliere}/enable")
    @Operation(summary = "Activer une filière")
    public ResponseEntity<String> enableFiliere(@PathVariable String codeFiliere) throws Exception {
        filiereService.enableFiliere(codeFiliere);
        return new ResponseEntity<>("Filière activée avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeFiliere}/disable")
    @Operation(summary = "Désactiver une filière")
    public ResponseEntity<String> disableFiliere(@PathVariable String codeFiliere) throws Exception {
        filiereService.disableFiliere(codeFiliere);
        return new ResponseEntity<>("Filière désactivée avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping("/{codeFiliere}")
    @Operation(summary = "Récupérer une filière par code")
    public ResponseEntity<Filiere> getByCode(@PathVariable String codeFiliere) throws Exception {
        return new ResponseEntity<>(filiereService.getById(codeFiliere), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Récupération de toutes les filières")
    public ResponseEntity<List<Filiere>> getAll() {
        return new ResponseEntity<>(filiereService.getAllfiliere(), HttpStatus.OK);
    }

    @DeleteMapping("/{codeFiliere}")
    @Operation(summary = "Supprimer une filière")
    public String deleteFilieres(@PathVariable String codeFiliere) {
        return filiereService.DeleteFiliere(codeFiliere);
    }
}