package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.BassinProduction;
import sim.SimTchad.service.BassinService;

@RestController
@RequestMapping("/api/bassins")
public class BasinController {

    @Autowired
    BassinService vService;

    @PostMapping
    @Operation(summary = "Création de Basin Production")
    public ResponseEntity<BassinProduction> saveBasinProduction(@RequestBody BassinProduction v) {
        return new ResponseEntity<>(vService.createBasinProduction(v), HttpStatus.CREATED);
    }

    @PutMapping("/{codeBassin}")
    @Operation(summary = "Modification")
    public ResponseEntity<BassinProduction> updatedBasinProduction(@RequestBody BassinProduction v, @PathVariable String codeBassin) {
        return new ResponseEntity<>(vService.updateBasinProduction(v, codeBassin), HttpStatus.CREATED);
    }

    @PutMapping("/{codeBassin}/enable")
    @Operation(summary = "Activé la Basin Production")
    public ResponseEntity<String> enablep(@PathVariable String codeBassin) throws Exception {
        vService.enableBasinProduction(codeBassin);
        return new ResponseEntity<>("activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeBassin}/disable")
    @Operation(summary = "Desactivé la BasinProduction")
    public ResponseEntity<String> disableBasinProduction(@PathVariable String codeBassin) throws Exception {
        vService.disableBasinProduction(codeBassin);
        return new ResponseEntity<>("desactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping("/{codeBassin}")
    @Operation(summary = "Récuperer par code ")
    public ResponseEntity<BassinProduction> getById(@PathVariable String codeBassin) throws Exception {
        return new ResponseEntity<>(vService.getById(codeBassin), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BassinProduction>> getAll() {
        return new ResponseEntity<>(vService.getAllBasinProductions(), HttpStatus.CREATED);
    }

    @DeleteMapping("/{codeBassin}")
    @Operation(summary = "Suppression des BasinProductions")
    public String deleteBasinProductions(@PathVariable String codeBassin) {
        return vService.deleteBasinProduction(codeBassin);
    }
}