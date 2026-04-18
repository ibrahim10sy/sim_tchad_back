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
import sim.SimTchad.model.Departement;
import sim.SimTchad.service.DepartementService;

@RestController
@RequestMapping("/api/departements")
public class DepartementController {

    @Autowired
    DepartementService departementService;

    @PostMapping
    @Operation(summary = "Création de departement")
    public ResponseEntity<Departement> create(@RequestBody Departement n) throws Exception {
        return new ResponseEntity<>(departementService.createDepartement(n), HttpStatus.OK);
    }

    @PutMapping("/{codeDepartement}")
    @Operation(summary = "Modifier un departement")
    public ResponseEntity<Departement> update(@RequestBody Departement n, @PathVariable String codeDepartement) throws Exception {
        return new ResponseEntity<>(departementService.updateDepartement(n, codeDepartement), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Liste des departements")
    public ResponseEntity<List<Departement>> getAll() {
        return new ResponseEntity<>(departementService.getAlldepartements(), HttpStatus.OK);
    }

    @GetMapping("/province/{code}")
    @Operation(summary = "Liste des departements par province")
    public ResponseEntity<List<Departement>> getAllByRegion(@PathVariable String code) {
        return new ResponseEntity<>(departementService.getByRegion(code), HttpStatus.OK);
    }

    @GetMapping("/{codeDepartement}")
    @Operation(summary = "Récuperer un departement")
    public ResponseEntity<Departement> getById(@PathVariable String codeDepartement) {
        return new ResponseEntity<>(departementService.getId(codeDepartement), HttpStatus.OK);
    }

    @DeleteMapping("/{codeDepartement}")
    @Operation(summary = "Suppression du departement")
    public String supprimer(@PathVariable String codeDepartement) {
        return departementService.deleteByIdDepartement(codeDepartement);
    }
}