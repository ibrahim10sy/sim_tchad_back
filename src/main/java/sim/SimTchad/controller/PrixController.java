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

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.dto.DonneeSpecifiqueRequest;
import sim.SimTchad.model.PrixMagasin;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.model.UniteConventionnelle;
import sim.SimTchad.model.Validation;
import sim.SimTchad.repository.PrixMarcheRepository;
import sim.SimTchad.repository.UniteRepository;
import sim.SimTchad.service.FileUpload;
import sim.SimTchad.service.FileUploade;
import sim.SimTchad.service.PrixMarcheService;

@RestController
@RequestMapping("/api/prix-marches")
public class PrixController {

    @Autowired
    private PrixMarcheService prixService;

    @Autowired
    private FileUploade fileUpload;

    @Autowired
    private PrixMarcheRepository prixRepository;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Création d'un PrixMarche")
    public ResponseEntity<PrixMarche> createPrixMarche(
            @RequestParam("prixMarche") String prixString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) throws Exception {
        PrixMarche prix = new ObjectMapper().readValue(prixString, PrixMarche.class);
        return new ResponseEntity<>(prixService.createPrixMarche(prix, imageFile), HttpStatus.CREATED);
    }

    @PostMapping("/batch")
    @Operation(summary = "Création multiple de PrixMarche")
    public ResponseEntity<List<PrixMarche>> createPrixMarches(
            @RequestParam("prixMarche") String prixString,
            @RequestParam(value = "donneesSpecifiques", required = false) String donneesString,
            @RequestParam(value = "images", required = false) List<MultipartFile> imageFiles) throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        List<PrixMarche> prixList = mapper.readValue(prixString, new TypeReference<List<PrixMarche>>() {
        });

        List<List<DonneeSpecifiqueRequest>> donnees = null;

        if (donneesString != null && !donneesString.isEmpty()) {
            donnees = mapper.readValue(
                    donneesString,
                    new TypeReference<List<List<DonneeSpecifiqueRequest>>>() {
                    });
        }

        List<PrixMarche> result = prixService.createPrixMarcheList(
                prixList,
                imageFiles,
                donnees);

        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
    // @PostMapping("/batch")
    // @Operation(summary = "Création multiple de PrixMarche")
    // public ResponseEntity<List<PrixMarche>> createPrixMarches(
    // @RequestParam("prixMarche") String prixString,
    // @RequestParam(value = "images", required = false) List<MultipartFile>
    // imageFiles
    // ) throws Exception {
    // List<PrixMarche> prixList = new ObjectMapper().readValue(prixString, new
    // TypeReference<List<PrixMarche>>() {});
    // return new ResponseEntity<>(prixService.createPrixMarcheList(prixList,
    // imageFiles), HttpStatus.CREATED);
    // }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codePrix}")
    @Operation(summary = "Modifier un PrixMarche")
    public ResponseEntity<PrixMarche> updatePrixMarche(
            @PathVariable String codePrix,
            @RequestParam("prixMarche") String prixString,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) throws Exception {
        PrixMarche prix = new ObjectMapper().readValue(prixString, PrixMarche.class);
        return new ResponseEntity<>(prixService.updatePrixMarche(prix, codePrix, imageFile), HttpStatus.OK);
    }

    // ========================= ACTIVATION / DESACTIVATION
    // =========================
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
    public ResponseEntity<String> enableAllPrix(@PathVariable String numFiche) throws Exception {
        prixService.enableAll(numFiche);
        return ResponseEntity.accepted().body("Activé avec succès");
    }

    @PutMapping("/batch/{numFiche}/disable")
    @Operation(summary = "Non validé tous les prix par numéro de fiche")
    public ResponseEntity<String> disableAllPrix(@PathVariable String numFiche) throws Exception {
        prixService.disableAll(numFiche);
        return ResponseEntity.accepted().body("Désactivé avec succès");
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codePrix}")
    @Operation(summary = "Supprimer un PrixMarche")
    public ResponseEntity<String> deletePrixMarche(@PathVariable String codePrix) {
        return ResponseEntity.ok(prixService.deleteByIdprix(codePrix));
    }

    @GetMapping("/getByCodeMarcheDistinct")
    @Operation(summary = "Récuperer tout les prix d'un  marche par produit")
    public ResponseEntity<List<PrixMarche>> getByIdByMarchebyProduct(
            @RequestParam String codeMarche
    // @RequestParam int size
    ) {
        // Pageable pageable = PageRequest.of(0, size);
        return new ResponseEntity<>(prixService.getAllByIdMarcheByProduct(codeMarche), HttpStatus.OK);
    }

    // ========================= RECUPERATION =========================
    @GetMapping("/{codePrix}")
    @Operation(summary = "Récupérer un PrixMarche par code")
    public ResponseEntity<PrixMarche> getById(@PathVariable String codePrix) throws Exception {
        return ResponseEntity.ok(prixService.getById(codePrix));
    }

    @GetMapping("/fiche/{numFiche}")
    @Operation(summary = "Récupérer tous les PrixMarche par fiche")
    public ResponseEntity<List<PrixMarche>> getAllByFiche(@PathVariable String numFiche) {
        return ResponseEntity.ok(prixService.getAllByNumFiche(numFiche));
    }

    @GetMapping("/marche")
    @Operation(summary = "Récupérer tous les prix par code de marche")
    public ResponseEntity<List<PrixMarche>> getByMarche(@RequestParam String codeMarche) {
        return ResponseEntity.ok(prixService.getAllByIdMarche(codeMarche));
    }

    @GetMapping("/produit")
    @Operation(summary = "Récupérer tous les prix par code produit avec pagination")
    public ResponseEntity<List<PrixMarche>> getByProduit(
            @RequestParam String codeProduit,
            @RequestParam int size) {
        Pageable pageable = PageRequest.of(0, size);
        return ResponseEntity.ok(prixService.getAllByIdProduit(codeProduit, pageable));
    }

    @GetMapping("/enqueteur/{id}")
    @Operation(summary = "Récupérer tous les prix par enquêteur")
    public ResponseEntity<List<PrixMarche>> getByEnqueteur(@PathVariable Long id) {
        return ResponseEntity.ok(prixService.getAllByIdEnquete(id));
    }

    @GetMapping("/region/{nom}")
    @Operation(summary = "Récupérer tous les prix par région")
    public ResponseEntity<List<PrixMarche>> getByRegion(@PathVariable String nom) {
        return ResponseEntity.ok(prixService.getAllByRegion(nom));
    }

    @GetMapping("/commune/{nom}")
    @Operation(summary = "Récupérer tous les prix par commune")
    public ResponseEntity<List<PrixMarche>> getByCommune(@PathVariable String nom) {
        return ResponseEntity.ok(prixService.getAllByCommune(nom));
    }

    @GetMapping("/latest/produit")
    @Operation(summary = "Récupérer la dernière collecte par produit")
    public ResponseEntity<List<PrixMarche>> getLatestByProduit(@RequestParam String codeProduit) {
        return ResponseEntity.ok(prixService.getLatestPriceProduct(codeProduit));
    }

    @GetMapping("/latest/categorie")
    @Operation(summary = "Récupérer la dernière collecte par catégorie")
    public ResponseEntity<List<PrixMarche>> getLatestByCategorie(@RequestParam String codeCategorie) {
        return ResponseEntity.ok(prixService.getLatestPriceCategorie(codeCategorie));
    }

    @GetMapping("/all")
    @Operation(summary = "Récupérer tous les PrixMarches")
    public ResponseEntity<List<PrixMarche>> getAll() {
        return ResponseEntity.ok(prixService.getAll());
    }

    @GetMapping("/validated")
    @Operation(summary = "Récupérer tous les PrixMarches validés")
    public ResponseEntity<List<PrixMarche>> getValidated() {
        return ResponseEntity.ok(prixService.getAllByTrue());
    }

    @GetMapping("/prix/allValidation")
    @Operation(summary = "Récupérer tous les PrixMarches validés")
    public Page<Validation> getValidations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return prixService.getAllValidation(page, size);
    }

    @GetMapping("/not-validated")
    @Operation(summary = "Récupérer tous les PrixMarches non validés")
    public ResponseEntity<List<PrixMarche>> getNotValidated() {
        return ResponseEntity.ok(prixService.getAllByFalse());
    }

    @GetMapping("/enqueteur/{codeEnqueteur}/not-validated")
    @Operation(summary = "Récupérer tous les PrixMagasin non validés par enquêteur")
    public ResponseEntity<List<PrixMarche>> getNotValidatedByEnqueteur(@PathVariable String codeEnqueteur) {
        return ResponseEntity.ok(prixService.getAllByEnqueteurAndStatutFalse(codeEnqueteur));
    }

    // ========================= IMAGE =========================
    @GetMapping("/{codePrix}/images")
    @Operation(summary = "Récupérer l'image d'un PrixMarche")
    public ResponseEntity<byte[]> getImage(@PathVariable String codePrix) {
        try {
            PrixMarche prix = prixRepository.findByCodePrix(codePrix);
            if (prix == null || prix.getImage() == null) {
                return ResponseEntity.notFound().build();
            }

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

    // ========================= RECHERCHE =========================
    @GetMapping("/search/produit")
    public ResponseEntity<List<Validation>> searchByProduit(@RequestParam String produit) {
        return ResponseEntity.ok(prixService.searchProduit(produit));
    }

    @GetMapping("/search/categorie")
    public ResponseEntity<List<Validation>> searchByCategorie(@RequestParam String categorie) {
        return ResponseEntity.ok(prixService.searchCategorie(categorie));
    }

    @GetMapping("/search/marche")
    public ResponseEntity<List<Validation>> searchByMarche(@RequestParam String marche) {
        return ResponseEntity.ok(prixService.searchMarche(marche));
    }
}
