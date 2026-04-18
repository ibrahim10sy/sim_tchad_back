package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Offre;
import sim.SimTchad.service.OffreService;

@RestController
@RequestMapping("/api/offres")
public class OffreController {

    @Autowired
    OffreService offreService;

    @PostMapping
    @Operation(summary = "Création d'une offre de produit")
    public ResponseEntity<Offre> create(@RequestBody Offre offre) {
        return new ResponseEntity<>(offreService.createOffre(offre), HttpStatus.CREATED);
    }

    @PutMapping("/{codeOffre}")
    @Operation(summary = "Modification d'une offre")
    public ResponseEntity<Offre> update(@PathVariable String codeOffre, @RequestBody Offre offre) {
        return new ResponseEntity<>(offreService.update(offre, codeOffre), HttpStatus.OK);
    }

    @PutMapping("/{codeOffre}/enable")
    @Operation(summary = "Activer l'offre")
    public ResponseEntity<String> enable(@PathVariable String codeOffre) throws Exception {
        offreService.enableOffre(codeOffre);
        return new ResponseEntity<>("Offre activée avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeOffre}/disable")
    @Operation(summary = "Désactiver l'offre")
    public ResponseEntity<String> disable(@PathVariable String codeOffre) throws Exception {
        offreService.disableOffre(codeOffre);
        return new ResponseEntity<>("Offre désactivée avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping
    @Operation(summary = "Récupérer toutes les offres de produits")
    public ResponseEntity<List<Offre>> getAll() {
        return new ResponseEntity<>(offreService.getAllOffre(), HttpStatus.OK);
    }

    @GetMapping("/{codeOffre}")
    @Operation(summary = "Récupérer une offre par code")
    public ResponseEntity<Offre> getById(@PathVariable String codeOffre) throws Exception {
        return new ResponseEntity<>(offreService.getById(codeOffre), HttpStatus.OK);
    }

    @DeleteMapping("/{codeOffre}")
    @Operation(summary = "Supprimer une offre")
    public String delete(@PathVariable String codeOffre) {
        return offreService.deleteOffre(codeOffre);
    }
}