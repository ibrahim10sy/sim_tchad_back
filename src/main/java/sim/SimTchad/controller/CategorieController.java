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
import sim.SimTchad.model.CategorieProduit;
import sim.SimTchad.service.CategorieService;
@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    @Autowired
    CategorieService categorieService;

    @PostMapping
    @Operation(summary = "Création de Categorie produit")
    public ResponseEntity<CategorieProduit> create(@RequestBody CategorieProduit n) throws Exception {
        return new ResponseEntity<>(categorieService.createCategorie(n), HttpStatus.OK);
    }

    @PutMapping("/{codeCategorie}")
    @Operation(summary = "Modifier un Categorie produit")
    public ResponseEntity<CategorieProduit> update(@RequestBody CategorieProduit n, @PathVariable String codeCategorie) throws Exception {
        return new ResponseEntity<>(categorieService.updateCategorie(n, codeCategorie), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Liste des Categories produits")
    public ResponseEntity<List<CategorieProduit>> getAll() {
        return new ResponseEntity<>(categorieService.getAllCategorie(), HttpStatus.OK);
    }

    @GetMapping("/filiere/{code}")
    @Operation(summary = "Liste des Categories produits par filiere")
    public ResponseEntity<List<CategorieProduit>> getAllByDepartement(@PathVariable String code) {
        return new ResponseEntity<>(categorieService.getAllCategorieByIdFiliere(code), HttpStatus.OK);
    }

    @GetMapping("/{codeCategorie}")
    @Operation(summary = "Récuperer un Categories produit")
    public ResponseEntity<CategorieProduit> getById(@PathVariable String codeCategorie) {
        return new ResponseEntity<>(categorieService.getById(codeCategorie), HttpStatus.OK);
    }

    @DeleteMapping("/{codeCategorie}")
    @Operation(summary = "Suppression du categorie")
    public String supprimer(@PathVariable String codeCategorie) {
        return categorieService.deleteCategorie(codeCategorie);
    }
}