package sim.SimTchad.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;
import sim.SimTchad.service.FileUploade;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.Produit;
import sim.SimTchad.repository.ActeurRepository;
import sim.SimTchad.service.ActeurService;
import sim.SimTchad.service.FileUpload;

@RestController
@RequestMapping("/api/acteurs")
public class ActeurController {

    @Autowired
    ActeurService acteurService;
    @Autowired
    ActeurRepository pRepository;
    @Autowired
    FileUploade fileUpload;

    @PostMapping
    @Operation(summary = "Création de Acteur")
    public ResponseEntity<Acteur> createActeur(
            @Valid @RequestParam("acteur") String acteurString,
            @RequestParam(value = "logo", required = false) MultipartFile imageFile)
            throws Exception {
        Acteur p = new Acteur();

        try {
            p = new JsonMapper().readValue(acteurString, Acteur.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout Produit : " + e.getMessage());
        }
        Acteur acteur = acteurService.createActeur(p, imageFile);
        return new ResponseEntity<>(acteur, HttpStatus.CREATED);
    }

    @GetMapping("/{idActeur}/images")
    public ResponseEntity<byte[]> getImage(@PathVariable Long idActeur) {
        try {
            Acteur p = pRepository.findByIdActeur(idActeur);
            if (p == null || p.getLogo() == null) {
                return ResponseEntity.notFound().build();
            }

            String imageName = p.getLogo();
            byte[] imageBytes = fileUpload.getImageByName(imageName);
            MediaType contentType = detectContentType(imageName);

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(imageBytes);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private MediaType detectContentType(String imageName) {
        String[] parts = imageName.split("\\.");
        if (parts.length > 1) {
            String extension = parts[parts.length - 1].toLowerCase();
            switch (extension) {
                case "jpg":
                case "jpeg":
                    return MediaType.IMAGE_JPEG;
                case "png":
                    return MediaType.IMAGE_PNG;
                case "gif":
                    return MediaType.IMAGE_GIF;
                default:
                    break;
            }
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    @PutMapping("/{idActeur}")
    @Operation(summary = "Modifier Acteur")
    public ResponseEntity<Acteur> updateActeur(
            @PathVariable Long idActeur,
            @Valid @RequestParam("acteur") String acteurString,
            @RequestParam(value = "logo", required = false) MultipartFile imageFile)
            throws Exception {
        Acteur p = new Acteur();

        try {
            p = new JsonMapper().readValue(acteurString, Acteur.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout Produit : " + e.getMessage());
        }
        Acteur acteur = acteurService.updateActeur(p, idActeur, imageFile);
        return new ResponseEntity<>(acteur, HttpStatus.CREATED);
    }

    @PutMapping("/{idActeur}/password")
    public Acteur updateActeurs(@PathVariable Long idActeur, @RequestParam String password) throws Exception {
        return acteurService.updatePassWord(idActeur, password);
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "Activer acteur")
    public ResponseEntity<String> enable(@PathVariable Long id) throws Exception {
        acteurService.enableActeur(id);
        return new ResponseEntity<>("Acteur activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "Desactiver acteur")
    public ResponseEntity<String> disable(@PathVariable Long id) throws Exception {
        acteurService.disableActeur(id);
        return new ResponseEntity<>("Acteur activé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping("/{idActeur}")
    @Operation(summary = "Récupérer un Acteur par id")
    public ResponseEntity<Acteur> getById(@PathVariable Long idActeur) throws Exception {
        return new ResponseEntity<>(acteurService.getById(idActeur), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Récupération de tous les Acteurs")
    public ResponseEntity<List<Acteur>> getActeur() {
        return new ResponseEntity<>(acteurService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/libelle")
    @Operation(summary = "Récupération de tous les Acteurs en fonction du libelle")
    public ResponseEntity<List<Acteur>> getActeurByLibelle() {
        return new ResponseEntity<>(acteurService.getByLibelle(), HttpStatus.OK);
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion d'un Acteur ")
    public Acteur connexionActeur(@RequestBody Map<String, String> loginData) {
        String codeActeur = loginData.get("codeActeur");
        String password = loginData.get("password");
        return acteurService.loginActeur(codeActeur, password);
    }

    @DeleteMapping("/{idActeur}")
    @Operation(summary = "Supprimer un Acteur")
    public String deleteActeur(@PathVariable Long idActeur) {
        return acteurService.deleteById(idActeur);
    }
}