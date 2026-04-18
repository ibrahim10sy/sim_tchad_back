package sim.SimTchad.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sim.SimTchad.service.FileUploade;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.model.PrixMagasin;
import sim.SimTchad.repository.PrixMagasinRepository;
import sim.SimTchad.service.FileUpload;
import sim.SimTchad.service.PrixMagasinService;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
@RestController
@RequestMapping("/api/prix-magasins")
public class PrixMagasinController { 

    @Autowired
    private PrixMagasinService prixService;

    @Autowired
    private FileUploade fileUpload;

    @Autowired
    private PrixMagasinRepository prixRepository;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Création d'un PrixMagasin")
    public ResponseEntity<PrixMagasin> createPrixMagasin(
            @RequestParam("prixMagasin") String prixString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws Exception {
        PrixMagasin prix = new ObjectMapper().readValue(prixString, PrixMagasin.class);
        return new ResponseEntity<>(prixService.createPrixMagasin(prix, imageFile), HttpStatus.CREATED);
    }

    @PostMapping("/batch")
    @Operation(summary = "Création multiple de PrixMagasin")
    public ResponseEntity<List<PrixMagasin>> createPrixMagasins(
            @RequestParam("prixMagasin") String prixString,
            @RequestParam(value = "images", required = false) List<MultipartFile> imageFiles
    ) throws Exception {
        List<PrixMagasin> prixList = new ObjectMapper().readValue(prixString, new TypeReference<List<PrixMagasin>>() {});
        return new ResponseEntity<>(prixService.createPrixMagasinList(prixList, imageFiles), HttpStatus.CREATED);
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codePrix}")
    @Operation(summary = "Modifier un PrixMagasin")
    public ResponseEntity<PrixMagasin> updatePrixMagasin(
            @PathVariable String codePrix,
            @RequestParam("prixMagasin") String prixString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws Exception {
        PrixMagasin prix = new ObjectMapper().readValue(prixString, PrixMagasin.class);
        return new ResponseEntity<>(prixService.updatePrixMagasin(prix, codePrix, imageFile), HttpStatus.OK);
    }

    // ========================= ACTIVATION / DESACTIVATION =========================
    @PutMapping("/{codePrix}/enable")
    @Operation(summary = "Valider un prix")
    public ResponseEntity<String> enablePrix(@PathVariable String codePrix) throws Exception {
        prixService.enablePrix(codePrix);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/{codePrix}/disable")
    @Operation(summary = "Non validé un prix")
    public ResponseEntity<String> disablePrix(@PathVariable String codePrix) throws Exception {
        prixService.disablePrix(codePrix);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    @PutMapping("/batch/{numFiche}/enable")
    @Operation(summary = "Valider tous les prix par numéro de fiche")
    public ResponseEntity<String> enableAll(@PathVariable String numFiche) throws Exception {
        prixService.enableAll(numFiche);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/batch/{numFiche}/disable")
    @Operation(summary = "Non validé tous les prix par numéro de fiche")
    public ResponseEntity<String> disableAll(@PathVariable String numFiche) throws Exception {
        prixService.disableAll(numFiche);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codePrix}")
    @Operation(summary = "Supprimer un PrixMagasin")
    public ResponseEntity<String> deletePrixMagasin(@PathVariable String codePrix) {
        return ResponseEntity.ok(prixService.deleteByIdprix(codePrix));
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{codePrix}")
    @Operation(summary = "Récupérer un PrixMagasin par code")
    public ResponseEntity<PrixMagasin> getById(@PathVariable String codePrix) throws Exception {
        return ResponseEntity.ok(prixService.getById(codePrix));
    }

    @GetMapping("/fiche/{numFiche}")
    @Operation(summary = "Récupérer tous les PrixMagasin par fiche")
    public ResponseEntity<List<PrixMagasin>> getAllByFiche(@PathVariable String numFiche) {
        return ResponseEntity.ok(prixService.getAllByNumFiche(numFiche));
    }

    @GetMapping("/produit")
    @Operation(summary = "Récupérer tous les prix par produit avec pagination")
    public ResponseEntity<List<PrixMagasin>> getByProduit(
            @RequestParam String codeProduit,
            @RequestParam int size
    ) {
        Pageable pageable = PageRequest.of(0, size);
        return ResponseEntity.ok(prixService.getAllByIdProduit(codeProduit, pageable));
    }

    @GetMapping("/latest/produit")
    @Operation(summary = "Récupérer la dernière collecte par produit")
    public ResponseEntity<List<PrixMagasin>> getLatestByProduit(@RequestParam String codeProduit) {
        return ResponseEntity.ok(prixService.getLatestPriceProduct(codeProduit));
    }

    @GetMapping("/magasin")
    @Operation(summary = "Récupérer tous les prix d'un magasin")
    public ResponseEntity<List<PrixMagasin>> getByMagasin(@RequestParam String codeMagasin) {
        return ResponseEntity.ok(prixService.getAllPrixByMagasin(codeMagasin));
    }

    @GetMapping("/magasin/distinct")
    @Operation(summary = "Récupérer tous les prix d'un magasin par produit unique")
    public ResponseEntity<List<PrixMagasin>> getByMagasinByProduct(@RequestParam String codeMagasin) {
        return ResponseEntity.ok(prixService.getAllByIdMagasinByProduct(codeMagasin));
    }

    @GetMapping("/all")
    @Operation(summary = "Récupérer tous les PrixMagasin")
    public ResponseEntity<List<PrixMagasin>> getAll() {
        return ResponseEntity.ok(prixService.getAll());
    }

    @GetMapping("/enqueteur/{codeEnqueteur}/not-validated")
    @Operation(summary = "Récupérer tous les PrixMagasin non validés par enquêteur")
    public ResponseEntity<List<PrixMagasin>> getNotValidatedByEnqueteur(@PathVariable String codeEnqueteur) {
        return ResponseEntity.ok(prixService.getAllByEnqueteurAndStatutFalse(codeEnqueteur));
    }

    // ========================= IMAGE =========================
    @GetMapping("/{codePrix}/images")
    @Operation(summary = "Récupérer l'image d'un PrixMagasin")
    public ResponseEntity<byte[]> getImage(@PathVariable String codePrix) {
        try {
            PrixMagasin prix = prixRepository.findByCodePrix(codePrix);
            if (prix == null || prix.getImage() == null) return ResponseEntity.notFound().build();

            byte[] imageBytes = fileUpload.getImageByName(prix.getImage());
            MediaType contentType = detectContentType(prix.getImage());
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