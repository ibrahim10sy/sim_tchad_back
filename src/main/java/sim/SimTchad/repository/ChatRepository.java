package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sim.SimTchad.model.ChatbotUsers;

public interface ChatRepository extends JpaRepository<ChatbotUsers, Long> {

    ChatbotUsers findByIdChatUser(Long idChatUser);

    ChatbotUsers findByPhoneNumber(String phoneNumber);


}
