package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Marche;
import sim.SimTchad.service.MarcheService;

@RestController
@RequestMapping("/api/marches")
public class MarcheController {

    @Autowired
    MarcheService marcheService;

    @PostMapping
    @Operation(summary = "Création d'un marché")
    public ResponseEntity<Marche> create(@RequestBody Marche marche) {
        return new ResponseEntity<>(marcheService.createMarche(marche), HttpStatus.CREATED);
    }

    @PutMapping("/{codeMarche}")
    @Operation(summary = "Modifier un marché")
    public ResponseEntity<Marche> update(@PathVariable String codeMarche, @RequestBody Marche marche) {
        return new ResponseEntity<>(marcheService.updateMarche(marche, codeMarche), HttpStatus.OK);
    }

    @PutMapping("/{codeMarche}/enable")
    @Operation(summary = "Activer un marché")
    public ResponseEntity<String> enable(@PathVariable String codeMarche) throws Exception {
        marcheService.enableMarche(codeMarche);
        return new ResponseEntity<>("Marché activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeMarche}/disable")
    @Operation(summary = "Désactiver un marché")
    public ResponseEntity<String> disable(@PathVariable String codeMarche) throws Exception {
        marcheService.disableMarche(codeMarche);
        return new ResponseEntity<>("Marché désactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les marchés")
    public ResponseEntity<List<Marche>> getAll() {
        return new ResponseEntity<>(marcheService.getAllmarches(), HttpStatus.OK);
    }

    @GetMapping("/{codeMarche}")
    @Operation(summary = "Récupérer un marché par code")
    public ResponseEntity<Marche> getById(@PathVariable String codeMarche) throws Exception {
        return new ResponseEntity<>(marcheService.getId(codeMarche), HttpStatus.OK);
    }

    @GetMapping("/region/{nomRegion}")
    @Operation(summary = "Récupérer les marchés par région")
    public ResponseEntity<List<Marche>> getByRegion(@PathVariable String nomRegion) {
        return new ResponseEntity<>(marcheService.getAllByRegion(nomRegion), HttpStatus.OK);
    }

    @GetMapping("/enqueteur/{codeEnqueteur}")
    @Operation(summary = "Récupérer les marchés par code d'enquêteur")
    public ResponseEntity<List<Marche>> getByEnqueteur(@PathVariable String codeEnqueteur) {
        return new ResponseEntity<>(marcheService.getMarcheByCodeEnqueteur(codeEnqueteur), HttpStatus.OK);
    }

    @GetMapping("/search")
    @Operation(summary = "Récupérer les marchés par critères avec pagination")
    public ResponseEntity<Page<Marche>> search(
            @RequestParam(required = false) String localite,
            @RequestParam(required = false) String typeMarche,
            @RequestParam int page,
            @RequestParam int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Marche> result = marcheService.getMarcheByCritere(localite, typeMarche, pageable);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{codeMarche}")
    @Operation(summary = "Supprimer un marché")
    public String delete(@PathVariable String codeMarche) {
        return marcheService.deleteByIdMarche(codeMarche);
    }
}