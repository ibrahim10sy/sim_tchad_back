package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.service.MagasinService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/magasins")
public class MagasinController {

    @Autowired
    MagasinService magasinService;

    @PostMapping
    @Operation(summary = "Création d'un magasin")
    public ResponseEntity<Magasin> create(@RequestBody Magasin magasin) throws Exception {
        return new ResponseEntity<>(magasinService.createMagasin(magasin), HttpStatus.CREATED);
    }

    @PutMapping("/{codeMagasin}")
    @Operation(summary = "Modifier un magasin")
    public ResponseEntity<Magasin> update(@PathVariable String codeMagasin, @RequestBody Magasin magasin) throws Exception {
        return new ResponseEntity<>(magasinService.updateMagasin(magasin, codeMagasin), HttpStatus.OK);
    }

    @PutMapping("/{codeMagasin}/enable")
    @Operation(summary = "Activer un magasin")
    public ResponseEntity<String> enableMagasin(@PathVariable String codeMagasin) throws Exception {
        magasinService.enableMagasin(codeMagasin);
        return new ResponseEntity<>("Magasin activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeMagasin}/disable")
    @Operation(summary = "Désactiver un magasin")
    public ResponseEntity<String> disableMagasin(@PathVariable String codeMagasin) throws Exception {
        magasinService.disableMagasin(codeMagasin);
        return new ResponseEntity<>("Magasin désactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping
    @Operation(summary = "Liste de tous les magasins")
    public ResponseEntity<List<Magasin>> getAll() {
        return new ResponseEntity<>(magasinService.getMagasin(), HttpStatus.OK);
    }

    @GetMapping("/produit/{nomProduit}")
    @Operation(summary = "Liste des magasins par produit")
    public ResponseEntity<List<Magasin>> getByProduit(@PathVariable String nomProduit) {
        return new ResponseEntity<>(magasinService.getMagasinByProduit(nomProduit), HttpStatus.OK);
    }

    @GetMapping("/{codeMagasin}")
    @Operation(summary = "Récupérer un magasin par code")
    public ResponseEntity<Magasin> getById(@PathVariable String codeMagasin) {
        return new ResponseEntity<>(magasinService.getMagasinById(codeMagasin), HttpStatus.OK);
    }

    @GetMapping("/acteur/{codeActeur}")
    @Operation(summary = "Récupérer les magasins d'un acteur")
    public ResponseEntity<List<Magasin>> getByCodeActeur(@PathVariable String codeActeur) {
        return new ResponseEntity<>(magasinService.getMagasinByCodeActeur(codeActeur), HttpStatus.OK);
    }

    @GetMapping("/acteur/{codeActeur}/commune/{idCommune}")
    @Operation(summary = "Récupérer les magasins d'un acteur")
    public ResponseEntity<List<Magasin>> getByCodeActeurAndCommune(@PathVariable String codeActeur, @PathVariable Long idCommune) {
        return new ResponseEntity<>(magasinService.getMagasinByCodeActeurCommune(codeActeur, idCommune), HttpStatus.OK);
    }

    @DeleteMapping("/{codeMagasin}")
    @Operation(summary = "Supprimer un magasin")
    public String delete(@PathVariable String codeMagasin) {
        return magasinService.supprimerMagagin(codeMagasin);
    }
}