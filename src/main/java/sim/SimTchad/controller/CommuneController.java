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
import sim.SimTchad.model.Commune;
import sim.SimTchad.service.CommuneService;

@RestController
@RequestMapping("/api/communes")
public class CommuneController {

    @Autowired
    CommuneService cService;

    @PostMapping
    @Operation(summary = "Création de Commune")
    public ResponseEntity<Commune> create(@RequestBody Commune n) throws Exception {
        return new ResponseEntity<>(cService.createCommune(n), HttpStatus.OK);
    }

    @PutMapping("/{codeCommune}")
    @Operation(summary = "Modifier un Commune")
    public ResponseEntity<Commune> update(@RequestBody Commune n, @PathVariable String codeCommune) throws Exception {
        return new ResponseEntity<>(cService.updateCommune(n, codeCommune), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Liste des Communes")
    public ResponseEntity<List<Commune>> getAll() {
        return new ResponseEntity<>(cService.getAllcommune(), HttpStatus.OK);
    }

    @GetMapping("/departement/{code}")
    @Operation(summary = "Liste des Communes par departement")
    public ResponseEntity<List<Commune>> getAllByDepartement(@PathVariable String code) {
        return new ResponseEntity<>(cService.getAllByDepartement(code), HttpStatus.OK);
    }

    @GetMapping("/enqueteur/{codeEnqueteur}")
    @Operation(summary = "Liste des Communes affectées aux enqueteurs")
    public ResponseEntity<List<Commune>> getAllByEnqueteur(@PathVariable String codeEnqueteur) {
        return new ResponseEntity<>(cService.getEnqueteur(codeEnqueteur), HttpStatus.OK);
    }

    @GetMapping("/enqueteur-magasin/{codeActeur}")
    @Operation(summary = "Liste des Communes affectées aux enqueteurs magasin")
    public ResponseEntity<List<Commune>> getAllByEnqueteurMag(@PathVariable String codeActeur) {
        return new ResponseEntity<>(cService.getEnqueteurMagasin(codeActeur), HttpStatus.OK);
    }

    @GetMapping("/{codeCommune}")
    @Operation(summary = "Récuperer un Commune")
    public ResponseEntity<Commune> getById(@PathVariable String codeCommune) {
        return new ResponseEntity<>(cService.getId(codeCommune), HttpStatus.OK);
    }

    @DeleteMapping("/{codeCommune}")
    @Operation(summary = "Suppression du Commune")
    public String supprimer(@PathVariable String codeCommune) {
        return cService.deleteByIdCommune(codeCommune);
    }

}
