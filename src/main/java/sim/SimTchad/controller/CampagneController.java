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
import sim.SimTchad.service.FileUploade;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.model.Campagne;
import sim.SimTchad.model.UniteConventionnelle;
import sim.SimTchad.repository.CampagneRepository;
import sim.SimTchad.service.CampagneService;
import sim.SimTchad.service.FileUpload;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

@RestController 
@RequestMapping("/api/campagnes")
public class CampagneController {

    @Autowired
    CampagneService vService;
    @Autowired
    FileUploade fileUpload;
    @Autowired
    CampagneRepository cRepository;

    @PostMapping
    @Operation(summary = "Création de addCampagne")
    public ResponseEntity<Campagne> saveCampagne(
            @Valid @RequestParam("campagne") String campagneString,
            @RequestParam(value = "file", required = false) MultipartFile fichier
    ) throws Exception {

        Campagne u = new Campagne();
        try {
            u = new JsonMapper().readValue(campagneString, Campagne.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout Produit : " + e.getMessage());
        }
        return new ResponseEntity<>(vService.createCampagne(u, fichier), HttpStatus.CREATED);
    }

    @PutMapping("/{codeCampagne}")
    @Operation(summary = "Modification de Campagne")
    public ResponseEntity<Campagne> updateCampagne(
            @Valid @RequestParam("campagne") String campagneString,
            @Valid @PathVariable String codeCampagne,
            @RequestParam(value = "file", required = false) MultipartFile fichier
    ) throws Exception {

        Campagne u = new Campagne();
        try {
            u = new JsonMapper().readValue(campagneString, Campagne.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout Produit : " + e.getMessage());
        }
        return new ResponseEntity<>(vService.updateCampagne(u, codeCampagne, fichier), HttpStatus.OK);
    }

    @GetMapping("/{codeCampagne}/file")
    public ResponseEntity<byte[]> getFile(@PathVariable String codeCampagne) {
        try {
            Campagne u = cRepository.findByCodeCampagne(codeCampagne);
            if (u == null || u.getFicheRapport() == null) {
                return ResponseEntity.notFound().build();
            }

            String fileName = u.getFicheRapport();
            byte[] imageBytes = fileUpload.getFileByName(fileName);
            MediaType contentType = detectContentType(fileName);

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(imageBytes);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private MediaType detectContentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();

        switch (extension) {
            case "pdf":
                return MediaType.APPLICATION_PDF;
            case "doc":
            case "docx":
                return MediaType.APPLICATION_OCTET_STREAM;
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    @PutMapping("/{codeCampagne}/enable")
    @Operation(summary = "Activé laCampagne Production")
    public ResponseEntity<String> enablep(@PathVariable String codeCampagne) throws Exception {
        vService.enableCampagne(codeCampagne);
        return new ResponseEntity<>("activé avec succès", HttpStatus.ACCEPTED);
    }

    @PutMapping("/{codeCampagne}/disable")
    @Operation(summary = "Desactivé laCampagne")
    public ResponseEntity<String> disableCampagne(@PathVariable String codeCampagne) throws Exception {
        vService.disableCampagne(codeCampagne);
        return new ResponseEntity<>("desactivé avec succès", HttpStatus.ACCEPTED);
    }

    @GetMapping("/{codeCampagne}")
    @Operation(summary = "Récuperer par code ")
    public ResponseEntity<Campagne> getById(@PathVariable String codeCampagne) throws Exception {
        return new ResponseEntity<>(vService.getById(codeCampagne), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Campagne>> getAll() {
        return new ResponseEntity<>(vService.getAllCampagnes(), HttpStatus.CREATED);
    }

    @DeleteMapping("/{codeCampagne}")
    @Operation(summary = "Suppression desCampagnes")
    public String deleteCampagnes(@PathVariable String codeCampagne) {
        return vService.deleteCampagne(codeCampagne);
    }
}