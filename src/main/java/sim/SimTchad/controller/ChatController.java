package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.ChatbotUsers;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Marche;
import sim.SimTchad.service.ChatService;

@RestController
@RequestMapping("/api/chat-users")
public class ChatController {

    @Autowired
    ChatService chatService;

    @PostMapping
    @Operation(summary = "Création de ChatbotUsers")
    public ResponseEntity<ChatbotUsers> saveChatbotUsers(@RequestBody ChatbotUsers u) {
        return new ResponseEntity<>(chatService.createChatbotUsers(u), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modification du user")
    public ResponseEntity<ChatbotUsers> updatedChatbotUsers(@RequestBody ChatbotUsers c, @PathVariable Long id) {
        return new ResponseEntity<>(chatService.updateChatbotUsers(c, id), HttpStatus.CREATED);
    }

    @PostMapping("/{idChatUser}/abonnements")
    public ResponseEntity<?> addMarcheToActeur(@PathVariable Long idChatUser, @RequestBody List<Marche> marches) {
        try {
            ChatbotUsers c = chatService.addMarcheToChatUser(idChatUser, marches);
            return ResponseEntity.ok(c);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récuperer par code ")
    public ResponseEntity<ChatbotUsers> getById(@PathVariable Long id) throws Exception {
        return new ResponseEntity<>(chatService.getById(id), HttpStatus.CREATED);
    }

    @GetMapping("/phone/{phoneNumber}")
    @Operation(summary = "Récuperer par numéro de téléphone ")
    public ResponseEntity<ChatbotUsers> getById(@PathVariable String phoneNumber) throws Exception {
        return new ResponseEntity<>(chatService.getByPhoneNumber(phoneNumber), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ChatbotUsers>> getAll() {
        return new ResponseEntity<>(chatService.getAllChatbotUsers(), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Suppression des ChatbotUserss")
    public String deleteChatbotUserss(@PathVariable Long id) {
        return chatService.deleteChatbotUsers(id);
    }
}