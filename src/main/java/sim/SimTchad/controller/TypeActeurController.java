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
import sim.SimTchad.model.TypeActeur;
import sim.SimTchad.service.TypeActeurService;

@RestController
@RequestMapping("/api/typeActeurs")
public class TypeActeurController {

    @Autowired
    private TypeActeurService typeActeurService;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer un type acteur")
    public ResponseEntity<TypeActeur> createTypeActeur(@RequestBody TypeActeur typeActeur) throws Exception {
        return new ResponseEntity<>(typeActeurService.createTypeActeur(typeActeur), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeTypeActeur}")
    @Operation(summary = "Modifier un type acteur")
    public ResponseEntity<TypeActeur> updateTypeActeur(
            @PathVariable String codeTypeActeur,
            @RequestBody TypeActeur typeActeur
    ) throws Exception {
        return new ResponseEntity<>(typeActeurService.updateTypeActeur(typeActeur, codeTypeActeur), HttpStatus.OK);
    }

    // ========================= RECUPERATION =========================
    @GetMapping
    @Operation(summary = "Récupérer tous les types acteurs")
    public ResponseEntity<List<TypeActeur>> getAllTypeActeurs() {
        return ResponseEntity.ok(typeActeurService.getAllTypeActeurs());
    }

    @GetMapping("/{codeTypeActeur}")
    @Operation(summary = "Récupérer un type acteur par code")
    public ResponseEntity<TypeActeur> getTypeActeurById(@PathVariable String codeTypeActeur) {
        return ResponseEntity.ok(typeActeurService.getId(codeTypeActeur));
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeTypeActeur}")
    @Operation(summary = "Supprimer un type acteur")
    public ResponseEntity<String> deleteTypeActeur(@PathVariable String codeTypeActeur) {
        return ResponseEntity.ok(typeActeurService.deleteByIdTypeActeur(codeTypeActeur));
    }
}