package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.model.NiveauApprovisionnement;
import sim.SimTchad.service.NiveauService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/niveaux")
public class NiveauController {

    @Autowired
    NiveauService niveauService;

    @PostMapping
    @Operation(summary = "Création d'un niveau d'approvisionnement")
    public ResponseEntity<NiveauApprovisionnement> create(@RequestBody NiveauApprovisionnement niveau) throws Exception {
        return new ResponseEntity<>(niveauService.createNiveauApprovisionnement(niveau), HttpStatus.CREATED);
    }

    @PutMapping("/{codeNiveau}")
    @Operation(summary = "Modifier un niveau d'approvisionnement")
    public ResponseEntity<NiveauApprovisionnement> update(@PathVariable String codeNiveau, @RequestBody NiveauApprovisionnement niveau) throws Exception {
        return new ResponseEntity<>(niveauService.updateNiveauApprovisionnement(niveau, codeNiveau), HttpStatus.OK);
    }

    @PutMapping("/{codeNiveau}/enable")
    @Operation(summary = "Activer le niveau d'approvisionnement")
    public ResponseEntity<String> enable(@PathVariable String codeNiveau) throws Exception {
        niveauService.enableNiveau(codeNiveau);
        return new ResponseEntity<>("Niveau activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeNiveau}/disable")
    @Operation(summary = "Désactiver le niveau d'approvisionnement")
    public ResponseEntity<String> disable(@PathVariable String codeNiveau) throws Exception {
        niveauService.disableNiveau(codeNiveau);
        return new ResponseEntity<>("Niveau désactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les niveaux d'approvisionnement")
    public ResponseEntity<List<NiveauApprovisionnement>> getAll() {
        return new ResponseEntity<>(niveauService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/{codeNiveau}")
    @Operation(summary = "Récupérer un niveau d'approvisionnement par code")
    public ResponseEntity<NiveauApprovisionnement> getById(@PathVariable String codeNiveau) {
        return new ResponseEntity<>(niveauService.getByIdNiveau(codeNiveau), HttpStatus.OK);
    }

    @DeleteMapping("/{codeNiveau}")
    @Operation(summary = "Supprimer un niveau d'approvisionnement")
    public String delete(@PathVariable String codeNiveau) {
        return niveauService.deleteByIdNiveau(codeNiveau);
    }
}