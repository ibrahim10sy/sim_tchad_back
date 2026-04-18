package sim.SimTchad.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class ChatbotUsers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idChatUser;

    @Column(nullable = true)
    private String username;
    
    @Column(nullable = true)
    private String nom;
   
    @Column(nullable = true)
    private String prenom;
  
    @Column(nullable = true)
    private String adresse;

    @Column(nullable = true)
    private String phoneNumber;

    @Column(nullable = true)
    private String langue;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "chat_marche",
        joinColumns = @JoinColumn(name = "id_chat"),
        inverseJoinColumns = @JoinColumn(name = "id_marche"))
    private List<Marche> marche;
}
