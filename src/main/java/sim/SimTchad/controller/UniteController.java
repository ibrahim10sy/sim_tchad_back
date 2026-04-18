package sim.SimTchad.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.model.Produit;
import sim.SimTchad.model.UniteConventionnelle;
import sim.SimTchad.repository.UniteRepository;
import sim.SimTchad.service.FileUpload;
import sim.SimTchad.service.UniteService;
import sim.SimTchad.service.FileUploade;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/api/unites")
public class UniteController {

    @Autowired
    private UniteService uniteService;

    @Autowired
    private UniteRepository uniteRepository;

    @Autowired
    private FileUploade fileUpload;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer une unité")
    public ResponseEntity<UniteConventionnelle> createUnite(
            @Valid @RequestParam("unite") String uniteString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws Exception {
        UniteConventionnelle unite;
        try {
            unite = new JsonMapper().readValue(uniteString, UniteConventionnelle.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout de l'unité : " + e.getMessage());
        }
        return new ResponseEntity<>(uniteService.createUnite(unite, imageFile), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{idUnite}")
    @Operation(summary = "Modifier une unité")
    public ResponseEntity<UniteConventionnelle> updateUnite(
            @Valid @RequestParam("unite") String uniteString,
            @PathVariable Long idUnite,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws Exception {
        UniteConventionnelle unite;
        try {
            unite = new JsonMapper().readValue(uniteString, UniteConventionnelle.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de la modification : " + e.getMessage());
        }
        return new ResponseEntity<>(uniteService.updateUnite(unite, idUnite, imageFile), HttpStatus.OK);
    }

    // ========================= IMAGE =========================
    @GetMapping("/{idUnite}/images")
    @Operation(summary = "Récupérer l'image d'une unité")
    public ResponseEntity<byte[]> getImage(@PathVariable Long idUnite) {
        try {
            UniteConventionnelle unite = uniteRepository.findByIdUnite(idUnite);
            if (unite == null || unite.getImage() == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = fileUpload.getImageByName(unite.getImage());
            MediaType contentType = detectContentType(unite.getImage());

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(imageBytes);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private MediaType detectContentType(String imageName) {
        String extension = imageName.substring(imageName.lastIndexOf('.') + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    // ========================= ACTIVATION / DESACTIVATION =========================
    @PutMapping("/enable/{idUnite}")
    @Operation(summary = "Activer une unité")
    public ResponseEntity<String> enableUnite(@PathVariable Long idUnite) throws Exception {
        uniteService.enableUnite(idUnite);
        return new ResponseEntity<>("Activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/disable/{idUnite}")
    @Operation(summary = "Désactiver une unité")
    public ResponseEntity<String> disableUnite(@PathVariable Long idUnite) throws Exception {
        uniteService.disableUnite(idUnite);
        return new ResponseEntity<>("Désactivé avec succès", HttpStatus.ACCEPTED);
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{idUnite}")
    @Operation(summary = "Récupérer une unité par id")
    public ResponseEntity<UniteConventionnelle> getUniteById(@PathVariable Long idUnite) throws Exception {
        return new ResponseEntity<>(uniteService.getById(idUnite), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Récupérer toutes les unités")
    public ResponseEntity<List<UniteConventionnelle>> getAllUnites() {
        return new ResponseEntity<>(uniteService.getAllUnites(), HttpStatus.OK);
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{idUnite}")
    @Operation(summary = "Supprimer une unité")
    public ResponseEntity<String> deleteUnite(@PathVariable Long idUnite) {
        return ResponseEntity.ok(uniteService.deleteUnite(idUnite));
    }
}