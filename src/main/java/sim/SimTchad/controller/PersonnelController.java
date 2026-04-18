package sim.SimTchad.controller;

import java.util.List;
import java.util.Map;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.service.PersonnelService;

@RestController
@RequestMapping("/api/personnels")
public class PersonnelController {

    @Autowired
    PersonnelService pService;

    @PostMapping
    @Operation(summary = "Création d'un personnel")
    public ResponseEntity<Personnel> create(@RequestBody Personnel personnel) {
        return new ResponseEntity<>(pService.createPersonnel(personnel), HttpStatus.CREATED);
    }

    @PutMapping("/{codePersonnel}")
    @Operation(summary = "Modifier un personnel")
    public ResponseEntity<Personnel> update(@PathVariable String codePersonnel, @RequestBody Personnel personnel) {
        return new ResponseEntity<>(pService.updatePersonnel(personnel, codePersonnel), HttpStatus.OK);
    }

    @PutMapping("/{codePersonnel}/password")
    @Operation(summary = "Mettre à jour le mot de passe d'un personnel")
    public ResponseEntity<Personnel> updatePassword(@PathVariable String codePersonnel, @RequestParam String password) throws Exception {
        Personnel updated = pService.updatePassWord(codePersonnel, password);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{codePersonnel}/enable")
    @Operation(summary = "Activer un personnel")
    public ResponseEntity<String> enable(@PathVariable String codePersonnel) throws Exception {
        pService.enablePersonnel(codePersonnel);
        return new ResponseEntity<>("Personnel activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codePersonnel}/disable")
    @Operation(summary = "Désactiver un personnel")
    public ResponseEntity<String> disable(@PathVariable String codePersonnel) throws Exception {
        pService.disablePersonnel(codePersonnel);
        return new ResponseEntity<>("Personnel désactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les personnels")
    public ResponseEntity<List<Personnel>> getAll() {
        return new ResponseEntity<>(pService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/{codePersonnel}")
    @Operation(summary = "Récupérer un personnel par code")
    public ResponseEntity<Personnel> getById(@PathVariable String codePersonnel) throws Exception {
        return new ResponseEntity<>(pService.getById(codePersonnel), HttpStatus.OK);
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion d'un personnel")
    public ResponseEntity<Personnel> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");
        Personnel personnel = pService.loginPersonnel(email, password);
        return ResponseEntity.ok(personnel);
    }

    @DeleteMapping("/{codePersonnel}")
    @Operation(summary = "Supprimer un personnel")
    public ResponseEntity<String> delete(@PathVariable String codePersonnel) {
        String result = pService.deleteById(codePersonnel);
        return ResponseEntity.ok(result);
    }
}