package sim.SimTchad.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.ChatbotUsers;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Marche;
import sim.SimTchad.repository.ChatRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    ChatRepository cRepository;


    public ChatbotUsers createChatbotUsers(ChatbotUsers chatbotUsers) {
        ChatbotUsers chat = cRepository.findByPhoneNumber(chatbotUsers.getPhoneNumber());
        if(chat != null){
            new IllegalStateException("Ce user existe déjà");
        }
        return cRepository.save(chatbotUsers);
    }

    public ChatbotUsers updateChatbotUsers(ChatbotUsers chatbotUsers, Long id) {
        ChatbotUsers chatbotUserss = cRepository.findByIdChatUser(id);

        chatbotUserss.setUsername(chatbotUsers.getUsername());
        chatbotUserss.setNom(chatbotUsers.getNom());
        chatbotUserss.setPrenom(chatbotUsers.getPrenom());
        chatbotUserss.setAdresse(chatbotUsers.getAdresse());
        chatbotUserss.setLangue(chatbotUsers.getLangue());
        chatbotUserss.setPhoneNumber(chatbotUsers.getPhoneNumber());
        return cRepository.save(chatbotUserss);
    }

    public ChatbotUsers getById(Long id) {
        ChatbotUsers chatbotUserss = cRepository.findByIdChatUser(id);

        if (chatbotUserss == null) {
            new IllegalStateException("ChatbotUsers non trouvé ");
        }
        return chatbotUserss;
    }

    public ChatbotUsers getByPhoneNumber(String phoneNumber) {
        ChatbotUsers chatbotUserss = cRepository.findByPhoneNumber(phoneNumber);

        if (chatbotUserss == null) {
            new IllegalStateException("ChatbotUsers non trouvé ");
        }
        return chatbotUserss;
    }

    public List<ChatbotUsers> getAllChatbotUsers() {
        List<ChatbotUsers> chatbotUsersList = cRepository.findAll();

        if (chatbotUsersList.isEmpty()) {
            throw new ResourceNotFoundException("Liste sous region vide");
        }

        return chatbotUsersList;
    }

    public ChatbotUsers addMarcheToChatUser(Long idChatUser, List<Marche> marche) throws Exception {
        Optional<ChatbotUsers> chatOpt = Optional.ofNullable(cRepository.findByIdChatUser(idChatUser));

        if (chatOpt == null) {
            new IllegalStateException("Chat non trouvé");
        }
        if (chatOpt.isPresent()) {
            ChatbotUsers c = chatOpt.get();

            c.getMarche().addAll(marche);

            return cRepository.save(c);
        } else {
            throw new Exception("Enqueteur non trouvé avec l'ID : " + idChatUser);
        }
    }

    public String deleteChatbotUsers(Long id) {
        ChatbotUsers chatbotUserss = cRepository.findByIdChatUser(id);
        cRepository.delete(chatbotUserss);
        return "Supprimé avec success";
    }
}
