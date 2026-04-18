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
import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.EnqueteCollecteDTO;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.model.Marche;
import sim.SimTchad.service.EnqueteurService;

@RestController
@RequestMapping("/api/enqueteurs")
public class EnqueteurController {

    @Autowired
    EnqueteurService sService;

    @PostMapping
    @Operation(summary = "Création d'un Enqueteur")
    public ResponseEntity<Enqueteur> createEnqueteur(@RequestBody Enqueteur m) {
        return new ResponseEntity<>(sService.createEnqueteur(m), HttpStatus.CREATED);
    }

    @PutMapping("/{codeEnqueteur}")
    @Operation(summary = "Modifier un Enqueteur")
    public ResponseEntity<Enqueteur> updateEnqueteur(@PathVariable String codeEnqueteur, @RequestBody Enqueteur m) {
        return new ResponseEntity<>(sService.updateEnqueteur(m, codeEnqueteur), HttpStatus.OK);
    }

    @PutMapping("/{codeEnqueteur}/password")
    @Operation(summary = "Modifier le mot de passe d'un Enqueteur")
    public Enqueteur updateEnqueteurs(@PathVariable String codeEnqueteur, @RequestParam String password) throws Exception {
        return sService.updatePassWord(codeEnqueteur, password);
    }

    @PutMapping("/{codeEnqueteur}/enable")
    @Operation(summary = "Activer un Enqueteur")
    public ResponseEntity<String> enable(@PathVariable String codeEnqueteur) throws Exception {
        sService.enableEnqueteur(codeEnqueteur);
        return new ResponseEntity<>("Enqueteur activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeEnqueteur}/disable")
    @Operation(summary = "Désactiver un Enqueteur")
    public ResponseEntity<String> disable(@PathVariable String codeEnqueteur) throws Exception {
        sService.disableEnqueteur(codeEnqueteur);
        return new ResponseEntity<>("Enqueteur désactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping("/{codeEnqueteur}")
    @Operation(summary = "Récupérer un Enqueteur par code")
    public ResponseEntity<Enqueteur> getById(@PathVariable String codeEnqueteur) throws Exception {
        return new ResponseEntity<>(sService.getById(codeEnqueteur), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Récupération de tous les Enqueteurs")
    public ResponseEntity<List<Enqueteur>> getEnqueteur() {
        return new ResponseEntity<>(sService.getAll(), HttpStatus.OK);
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion d'un Enqueteur")
    public Enqueteur connexionActeur(@RequestBody Map<String, String> loginData) {
        String codeEnqueteur = loginData.get("codeEnqueteur");
        String password = loginData.get("password");
        return sService.loginEnqueteur(codeEnqueteur, password);
    }

    @DeleteMapping("/{codeEnqueteur}")
    @Operation(summary = "Supprimer un Enqueteur")
    public String deleteEnqueteur(@PathVariable String codeEnqueteur) {
        return sService.deleteById(codeEnqueteur);
    }
}