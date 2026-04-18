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
import sim.SimTchad.model.TypeMarche;
import sim.SimTchad.service.TypeMarcheService;

@RestController
@RequestMapping("/api/typeMarches")
public class TypeMarcheController {

    @Autowired
    private TypeMarcheService typeMarcheService;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer un type de marche")
    public ResponseEntity<TypeMarche> createTypeMarche(@RequestBody TypeMarche typeMarche) throws Exception {
        return new ResponseEntity<>(typeMarcheService.createTypeMarche(typeMarche), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeTypeMarche}")
    @Operation(summary = "Modifier un type de marche")
    public ResponseEntity<TypeMarche> updateTypeMarche(
            @PathVariable String codeTypeMarche,
            @RequestBody TypeMarche typeMarche
    ) throws Exception {
        return new ResponseEntity<>(typeMarcheService.updateTypeMarche(typeMarche, codeTypeMarche), HttpStatus.OK);
    }

    // ========================= RECUPERATION =========================
    @GetMapping
    @Operation(summary = "Récupérer tous les types de marche")
    public ResponseEntity<List<TypeMarche>> getAllTypeMarches() {
        return ResponseEntity.ok(typeMarcheService.getAllTypeMarches());
    }

    @GetMapping("/{codeTypeMarche}")
    @Operation(summary = "Récupérer un type de marche par code")
    public ResponseEntity<TypeMarche> getTypeMarcheById(@PathVariable String codeTypeMarche) {
        return ResponseEntity.ok(typeMarcheService.getById(codeTypeMarche));
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeTypeMarche}")
    @Operation(summary = "Supprimer un type de marche")
    public ResponseEntity<String> deleteTypeMarche(@PathVariable String codeTypeMarche) {
        return ResponseEntity.ok(typeMarcheService.deleteByIdTypeMarche(codeTypeMarche));
    }
}