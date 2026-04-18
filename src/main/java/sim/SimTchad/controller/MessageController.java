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
import sim.SimTchad.service.FileUploade;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import sim.SimTchad.model.Messages;
import sim.SimTchad.model.UniteConventionnelle;
import sim.SimTchad.repository.MessageRepository;
import sim.SimTchad.service.FileUpload;
import sim.SimTchad.service.MessageService;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    MessageService messageService;
    @Autowired
    MessageRepository uRepository;
    @Autowired
    FileUploade fileUpload;

    @PostMapping("/addMessage")
    @Operation(summary = "Création de message")
    public ResponseEntity<Messages> saveUnite(
            @Valid @RequestParam("message") String messageString,
            @RequestParam(value = "audio", required = false) MultipartFile audioFile
    ) throws Exception {

        Messages u = new Messages();
        try {
            u = new JsonMapper().readValue(messageString, Messages.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout Produit : " + e.getMessage());
        }
        return new ResponseEntity<>(messageService.createMessage(u, audioFile), HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Modification de message")
    public ResponseEntity<Messages> updateMessage(
            @Valid @RequestParam("message") String messageString,
            @Valid @PathVariable Long id,
            @RequestParam(value = "audio", required = false) MultipartFile audioFile
    ) throws Exception {

        Messages u = new Messages();
        try {
            u = new JsonMapper().readValue(messageString, Messages.class);
        } catch (JsonProcessingException e) {
            throw new Exception("Erreur lors de l'ajout Produit : " + e.getMessage());
        }
        return new ResponseEntity<>(messageService.updateMessage(u,id, audioFile), HttpStatus.CREATED);
    }

    @GetMapping("/{id}/audio")
    public ResponseEntity<byte[]> getAudio(@PathVariable Long id) {
        try {
            // Récupérer le nom de l'image associée 
            Messages u = uRepository.findByIdMessage(id);
            if (u == null || u.getAudio() == null) {
                return ResponseEntity.notFound().build();
            }

            String audioName = u.getAudio();

            // Récupérer l'image à partir du serveur FTP
            byte[] imageBytes = fileUpload.getImageByName(audioName);

            // Détecter le type de contenu de l'image en fonction de son extension
            MediaType contentType = determineContentTypeAudio(audioName);

            // Retourner l'image avec le type de contenu approprié
            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(imageBytes);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private MediaType determineContentTypeAudio(String audioName) {
    String lowerCaseaudioName = audioName.toLowerCase();
    if (lowerCaseaudioName.endsWith(".mp3")) {
        return MediaType.valueOf("audio/mpeg");
    } else if (lowerCaseaudioName.endsWith(".wav")) {
        return MediaType.valueOf("audio/wav");
    } else if (lowerCaseaudioName.endsWith(".ogg")) {
        return MediaType.valueOf("audio/ogg");
    }

    return MediaType.APPLICATION_OCTET_STREAM;
    }

    @GetMapping("/getAllMessage")
    public ResponseEntity<List<Messages>> getAll() {
        return new ResponseEntity<>(messageService.getAllMessage(), HttpStatus.CREATED);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<Messages> getById(@PathVariable Long id) {
        return new ResponseEntity<>(messageService.getById(id), HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Suppression d'un message")
    public String deleteUnites(@PathVariable Long id) {
        return messageService.deleteMessage(id);
    }
}
