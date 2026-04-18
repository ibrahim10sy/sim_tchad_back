package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Demande;
import sim.SimTchad.service.DemandeService;

@RestController
@RequestMapping("/api/demandes")
public class DemandeController {

    @Autowired
    DemandeService demandeService;

    @PostMapping
    @Operation(summary = "Création de Demande de produit")
    public ResponseEntity<Demande> createDemandes(@RequestBody Demande o) {
        return new ResponseEntity<>(demandeService.createDemande(o), HttpStatus.CREATED);
    }

    @PutMapping("/{codeDemande}")
    @Operation(summary = "Modification de la Demande")
    public ResponseEntity<Demande> updateDemande(@PathVariable String codeDemande, @RequestBody Demande o) {
        return new ResponseEntity<>(demandeService.update(o, codeDemande), HttpStatus.OK);
    }

    @PutMapping("/{codeDemande}/enable")
    @Operation(summary = "Activé le demande")
    public ResponseEntity<String> enableDemande(@PathVariable String codeDemande) throws Exception {
        demandeService.enableDemande(codeDemande);
        return new ResponseEntity<>("activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeDemande}/disable")
    @Operation(summary = "Désactivé le demande")
    public ResponseEntity<String> disableDemande(@PathVariable String codeDemande) throws Exception {
        demandeService.disableDemande(codeDemande);
        return new ResponseEntity<>("desactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping("/{codeDemande}")
    @Operation(summary = "Récuperer une Demande par id ")
    public ResponseEntity<Demande> getById(@PathVariable String codeDemande) throws Exception {
        return new ResponseEntity<>(demandeService.getById(codeDemande), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Récuperation de tout les Demandes de produit")
    public ResponseEntity<List<Demande>> getFiliere() {
        return new ResponseEntity<>(demandeService.getAllDemande(), HttpStatus.OK);
    }

    @DeleteMapping("/{codeDemande}")
    @Operation(summary = "Supprimé un Demande")
    public String deleteDemandess(@PathVariable String codeDemande) {
        return demandeService.deleteDemande(codeDemande);
    }
}