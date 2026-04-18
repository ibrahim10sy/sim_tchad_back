package sim.SimTchad.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import sim.SimTchad.service.FileUploade;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.model.PrixMagasin;
import sim.SimTchad.model.Produit;
import sim.SimTchad.repository.ProduitRepository;
import sim.SimTchad.service.FileUpload;
import sim.SimTchad.service.ProduitService; 

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    @Autowired
    private ProduitService produitService;

    @Autowired
    private ProduitRepository produitRepository;

    @Autowired
    private FileUploade fileUpload;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer un produit")
    public ResponseEntity<Produit> createProduit(
            @RequestParam("produit") String produitString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws Exception {
        Produit produit = new ObjectMapper().readValue(produitString, Produit.class);
        return new ResponseEntity<>(produitService.createProduit(produit, imageFile), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeProduit}")
    @Operation(summary = "Modifier un produit")
    public ResponseEntity<Produit> updateProduit(
            @PathVariable String codeProduit,
            @RequestParam("produit") String produitString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws Exception {
        Produit produit = new ObjectMapper().readValue(produitString, Produit.class);
        return new ResponseEntity<>(produitService.updateProduit(produit, imageFile, codeProduit), HttpStatus.OK);
    }

    // ========================= ACTIVATION / DESACTIVATION =========================
    @PutMapping("/{codeProduit}/enable")
    @Operation(summary = "Activer un produit")
    public ResponseEntity<String> enableProduit(@PathVariable String codeProduit) throws Exception {
        produitService.enableProduit(codeProduit);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/{codeProduit}/disable")
    @Operation(summary = "Désactiver un produit")
    public ResponseEntity<String> disableProduit(@PathVariable String codeProduit) throws Exception {
        produitService.disableProduit(codeProduit);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeProduit}")
    @Operation(summary = "Supprimer un produit")
    public ResponseEntity<String> deleteProduit(@PathVariable String codeProduit) {
        return ResponseEntity.ok(produitService.deleteProduitById(codeProduit));
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{codeProduit}")
    @Operation(summary = "Récupérer un produit par code")
    public ResponseEntity<Produit> getById(@PathVariable String codeProduit) throws Exception {
        return ResponseEntity.ok(produitService.getProduitById(codeProduit));
    }

    @GetMapping("/categorie/{libelle}")
    @Operation(summary = "Récupérer les produits par catégorie")
    public ResponseEntity<List<Produit>> getByCategorie(@PathVariable String libelle) throws Exception {
        return ResponseEntity.ok(produitService.getProduitByCategorie(libelle));
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les produits")
    public ResponseEntity<List<Produit>> getAllProduits() {
        return ResponseEntity.ok(produitService.getAllProduits());
    }

    // ========================= IMAGE =========================
    @GetMapping("/{codeProduit}/images")
    @Operation(summary = "Récupérer l'image d'un produit")
    public ResponseEntity<byte[]> getImage(@PathVariable String codeProduit) {
        try {
            Produit produit = produitRepository.findByCodeProduit(codeProduit);
            if (produit == null || produit.getImage() == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = fileUpload.getImageByName(produit.getImage());
            MediaType contentType = detectContentType(produit.getImage());
            return ResponseEntity.ok().contentType(contentType).body(imageBytes);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private MediaType detectContentType(String imageName) {
        String ext = imageName.substring(imageName.lastIndexOf('.') + 1).toLowerCase();
        return switch (ext) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }
}