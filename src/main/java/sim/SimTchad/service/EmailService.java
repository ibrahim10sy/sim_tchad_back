package sim.SimTchad.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Alerte;

@Service
public class EmailService {



    @Autowired
    private JavaMailSender javaMailSender;

    @Value
    ("Simro.contact@gmail.com")
    private String sender;


    public String sendSimpleMail(Alerte alerte) {

        try {

            // Creating a simple mail message
            SimpleMailMessage mailMessage
                = new SimpleMailMessage();

            // Setting up necessary details
            mailMessage.setFrom(sender);
            mailMessage.setTo(alerte.getEmail());
            mailMessage.setText(alerte.getMessage());
            mailMessage.setSubject(alerte.getSujet());
 
            // Sending the mail
            javaMailSender.send(mailMessage);
            return "Email envoyer avec succès...";
        }
 
        // Catch block to handle the exceptions
        catch (Exception e) {
            return "Erreur lors de l'envoi de l'email ";
        }
    }   
    
    
}

