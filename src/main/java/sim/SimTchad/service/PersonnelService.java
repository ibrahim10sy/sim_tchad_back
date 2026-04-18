package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.NoContentException;
import sim.SimTchad.model.NiveauApprovisionnement;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.repository.PersonnelRepository;

@Service
public class PersonnelService {

    @Autowired
    PersonnelRepository pRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    PasswordEncoder passwordEncoder;

    public Personnel createPersonnel(Personnel personnel){

        if (personnel.getEmail() != null && !personnel.getEmail().isEmpty()) {
            // Vérifier si un Personnel a le même email
            Personnel existingPersonnelAvecMemeType = pRepository.findByEmail(personnel.getEmail());
            if (existingPersonnelAvecMemeType != null) {
                // Si un Personnel avec le même email existe déjà
                throw new IllegalArgumentException("Un compte avec le même email existe déjà");
            }
        }

        if(personnel.getCodePersonnel() != null ){
            Personnel a = pRepository.findByCodePersonnel(personnel.getCodePersonnel());
            if(a != null){
                throw new IllegalArgumentException("Un compte existe déjà avec le même code");
            }
        }

        Long newId = pRepository.findMaxIdPersonnel() + 1;
        String passWordHasher = passwordEncoder.encode(personnel.getPassword());
        personnel.setPassword(passWordHasher);
        // String codes = codeGenerator.genererCode();
        
        personnel.setDateAjout(codeGenerator.genereateDate());
        return pRepository.save(personnel);
    }

    public Personnel updatePersonnel(Personnel personnel, String codePersonnel){

        Personnel ac = pRepository.findByCodePersonnel(codePersonnel);
    
        ac.setNomPersonnel(personnel.getNomPersonnel());
        ac.setEmail(personnel.getEmail());
        ac.setAdresse(personnel.getAdresse());
        ac.setLocalite(personnel.getLocalite());
        ac.setTelephone(personnel.getTelephone());
        ac.setWhatsApp(personnel.getWhatsApp());
        ac.setDateModif(codeGenerator.genereateDate());
        ac.setRole(personnel.getRole());
    
    return pRepository.save(ac);
    }

    public Personnel updatePassWord(String codePersonnel, String newPassWord) throws Exception {
        Optional<Personnel> personnel = Optional.ofNullable(pRepository.findByCodePersonnel(codePersonnel));
    
        if (personnel.isPresent()) {
            Personnel p = personnel.get();
    
            // Hacher le nouveau mot de passe
            String hashedPassword = passwordEncoder.encode(newPassWord);
            p.setPassword(hashedPassword);
            p.setDateModif(LocalDateTime.now().toString());
    
            return pRepository.save(p);
        } else {
            throw new Exception("Personnel non trouvé avec l'ID : " + codePersonnel);
        }
    }

    public Personnel getById(String codePersonnel){
        Personnel ac = pRepository.findByCodePersonnel(codePersonnel);
        return ac;
    }

    public List<Personnel> getAll() {
        List<Personnel> personnel = pRepository.findAll();

        if (personnel.isEmpty()) {
            new IllegalStateException("Personnel non trouvé");
        }

        personnel = personnel
            .stream()
            .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
            .collect(Collectors.toList());

        return personnel;
    }

     public ResponseEntity<String> disablePersonnel(String codePersonnel) throws Exception {
        Optional<Personnel> personnel = Optional.ofNullable(pRepository.findByCodePersonnel(codePersonnel));
        if (personnel.isPresent()) {
            personnel.get().setStatutPersonnel(false);
            pRepository.save(personnel.get());
            // Alerte alerte = new Alerte(Personnel.get().getEmailPersonnel(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur " , "Desactivation de compte par l'administrateur de koumi");
            // alerte.setId(idGenerator.genererCode());
            // alerteRepository.save(alerte);
            // emailService.sendSimpleMail(alerte);
            // messageService.sendMessagePersonnalAndSave(Personnel.get().getWhatsAppPersonnel(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur ");
            return new ResponseEntity<>("L'Personnel " + personnel.get().getNomPersonnel() + " a été désactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Admin non trouvé avec l'ID " + codePersonnel, HttpStatus.BAD_REQUEST);
        }
    }
    
     //activer un Personnel
    public ResponseEntity<String> enablePersonnel(String codePersonnel) throws Exception {
        Optional<Personnel> personnel = Optional.ofNullable(pRepository.findByCodePersonnel(codePersonnel));
        if (personnel.isPresent()) {
            personnel.get().setStatutPersonnel(true);
            pRepository.save(personnel.get());
            //  Alerte alerte = new Alerte(Personnel.get().getEmailPersonnel(), "Votre compte a été activé par l'admin vous pouvez acceder votre compte" , "Activation de compte par l'administrateur de koumi");
            //  alerte.setId(idGenerator.genererCode());
            //  alerteRepository.save(alerte);
            //  emailService.sendSimpleMail(alerte);
            //  messageService.sendMessagePersonnalAndSave(Personnel.get().getWhatsAppPersonnel(), "Votre compte a été activé par l'admin vous pouvez acceder votre compte");
            return new ResponseEntity<>("Le compte de " + personnel.get().getNomPersonnel() +  " a été activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Personnel non trouvé avec l'ID " + codePersonnel, HttpStatus.BAD_REQUEST);
        }
    }

     //Se connecter 
     public Personnel loginPersonnel(String email, String password){
        Personnel personnel = pRepository.findByEmail(email);
        if (personnel == null || !passwordEncoder.matches(password, personnel.getPassword())) {
            throw new EntityNotFoundException("Code ou mot de passe incorrect");
        }

        // if(personnel.getStatutPersonnel()==false){
        //     throw new NoContentException("Connexion échoué votre compte  est desactivé \n veuillez contacter l'administrateur pour la procedure d'activation de votre compte !");
        // }
        return personnel;
        }

    public String deleteById(String codePersonnel){
        Personnel n = pRepository.findByCodePersonnel(codePersonnel);
        if(n == null){
            new IllegalStateException("Aucun donnée trouvée");
        }
        pRepository.delete(n);
        return "Supprimé avec succèss";
    }

}
