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
import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.Commune;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.model.Marche;
import sim.SimTchad.repository.ActeurRepository;
import sim.SimTchad.repository.CommuneRepository;
import sim.SimTchad.repository.EnqueteurRepository;

@Service
public class EnqueteurService {

    @Autowired
    EnqueteurRepository pRepository;
    @Autowired
    CommuneRepository cRepository;
     @Autowired
    ActeurRepository aRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    PasswordEncoder passwordEncoder;

    public Enqueteur createEnqueteur(Enqueteur e) {
        Commune c = cRepository.findByIdCommune(e.getCommune().getIdCommune());
        Acteur ac = aRepository.findByIdActeur(e.getActeur().getIdActeur());

        if (c == null) {
             throw new EntityNotFoundException("Commune obligatoire");
        }
       
        if (ac == null) {
             throw new EntityNotFoundException("Acteur obligatoire");
        }

        if ((e.getCodeEnqueteur() != null)) {
            // Vérifier si un Superviseur a le même numéro de téléphone et le même numéro WhatsApp
            Enqueteur existingSuperviseur = pRepository.findByCodeEnqueteur(e.getCodeEnqueteur());
            if (existingSuperviseur != null) {
                // Si un Superviseur avec le même numéro de téléphone et le même numéro WhatsApp existe déjà
                throw new IllegalArgumentException("Un compte avec le même code existe déjà");
            }
        }
        // Long newId = pRepository.findMaxIdEnqueteur() + 1;
        //On hashe le mot de passe
        // String passWordHasher = passwordEncoder.encode(Superviseur.getPassword());
        String passWordHasher = passwordEncoder.encode(e.getPassword());
        e.setPassword(passWordHasher);

        e.setDateAjout(codeGenerator.genereateDate());
        return pRepository.save(e);
    }

    public Enqueteur updateEnqueteur(Enqueteur e, String codeEnqueteur) {

        Enqueteur ac = pRepository.findByCodeEnqueteur(codeEnqueteur);

        ac.setNomEnqueteur(e.getNomEnqueteur());
        ac.setEmail(e.getEmail());
        ac.setAdresse(e.getAdresse());
        ac.setCommune(e.getCommune());
        ac.setTelephone(e.getTelephone());
        ac.setWhatsApp(e.getWhatsApp());
        ac.setActeur(e.getActeur());
        ac.setPersonnel(e.getPersonnel());
        ac.setDateModif(codeGenerator.genereateDate());
        ac.setObservation(e.getObservation());
        ac.setIsAnader(e.getIsAnader());

        // ac.setMarche(e.getMarche());
        // ac.setMagasin(e.getMagasin());

        if (e.getCodeEnqueteur() != null && !e.getCodeEnqueteur().equals(codeEnqueteur)) {
            // Vérifier si un Superviseur a le même numéro de téléphone et le même numéro WhatsApp
            Enqueteur existingSuperviseur = pRepository.findByCodeEnqueteur(e.getCodeEnqueteur());
            if (existingSuperviseur != null) {
                // Si un Superviseur avec le même numéro de téléphone et le même numéro WhatsApp existe déjà
                throw new IllegalArgumentException("Un compte avec le même code existe déjà");
            }
            ac.setCodeEnqueteur(e.getCodeEnqueteur());
        }
        return pRepository.save(ac);
    }

    public Enqueteur updatePassWord(String codeEnqueteur, String newPassWord) throws Exception {
        Optional<Enqueteur> eOpt = Optional.ofNullable(pRepository.findByCodeEnqueteur(codeEnqueteur));

        if (eOpt.isPresent()) {
            Enqueteur e = eOpt.get();

            // Hacher le nouveau mot de passe
            String hashedPassword = passwordEncoder.encode(newPassWord);
            e.setPassword(hashedPassword);
            e.setResetPassword(true);
            e.setDateModif(LocalDateTime.now().toString());

            return pRepository.save(e);
        } else {
            throw new Exception("Enqueteur non trouvé avec l'ID : " + codeEnqueteur);
        }
    }

    public ResponseEntity<String> disableEnqueteur(String codeEnqueteur) throws Exception {
        Optional<Enqueteur> e = Optional.ofNullable(pRepository.findByCodeEnqueteur(codeEnqueteur));
        if (e.isPresent()) {
            e.get().setStatutEnqueteur(false);
            pRepository.save(e.get());
            // Alerte alerte = new Alerte(acteur.get().getEmailActeur(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur " , "Desactivation de compte par l'administrateur de koumi");
            // alerte.setId(idGenerator.genererCode());
            // alerteRepository.save(alerte);
            // emailService.sendSimpleMail(alerte);
            // messageService.sendMessagePersonnalAndSave(acteur.get().getWhatsAppActeur(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur ");
            return new ResponseEntity<>("Enqueteur " + e.get().getNomEnqueteur() + " a été désactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Admin non trouvé avec l'ID " + codeEnqueteur, HttpStatus.BAD_REQUEST);
        }
    }

    //activer un acteur
    public ResponseEntity<String> enableEnqueteur(String codeEnqueteur) throws Exception {
        Optional<Enqueteur> e = Optional.ofNullable(pRepository.findByCodeEnqueteur(codeEnqueteur));
        if (e.isPresent()) {
            e.get().setStatutEnqueteur(true);
            pRepository.save(e.get());

            // messageService.sendMessagePersonnalAndSave(acteur.get().getWhatsAppActeur(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur ");
            return new ResponseEntity<>("Enqueteur " + e.get().getNomEnqueteur() + " a été activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Admin non trouvé avec l'ID " + codeEnqueteur, HttpStatus.BAD_REQUEST);
        }
    }

    public Enqueteur getById(String codeEnqueteur) {
        Enqueteur ac = pRepository.findByCodeEnqueteur(codeEnqueteur);
        return ac;
    }

  
    public List<Enqueteur> getAll() {
        List<Enqueteur> e = pRepository.findAll();

        if (e.isEmpty()) {
            new IllegalStateException("Enqueteur non trouvé");
        }

        e = e
                .stream()
                .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
                .collect(Collectors.toList());

        return e;
    }

    //Se connecter 
    public Enqueteur loginEnqueteur(String codeEnqueteur, String password) {
    System.out.println("Login attempt: codeEnqueteur=" + codeEnqueteur);

    if (codeEnqueteur == null || codeEnqueteur.isBlank()) {
        throw new IllegalStateException("Le code enqueteur est obligatoire");
    }

    String codeEn = codeEnqueteur.trim();
    String pass = password.trim();

    System.out.println("Trimmed values: code=" + codeEn + ", password=" + pass);

    Enqueteur enqueteur = pRepository.findByCodeEnqueteur(codeEn);
    System.out.println("Enqueteur fetched: " + (enqueteur != null));

    if (enqueteur == null || !passwordEncoder.matches(pass, enqueteur.getPassword())) {
        System.out.println("Login failed: password mismatch or enqueteur null");
        throw new EntityNotFoundException("Code ou mot de passe incorrect");
    }

    System.out.println("Login success for: " + enqueteur.getNomEnqueteur());
    return enqueteur;
}
    // public Enqueteur loginEnqueteur(String codeEnqueteur, String password) {

    //    if (codeEnqueteur == null || codeEnqueteur.isBlank()) {
    //          new IllegalStateException("Le code enqueteur est obligatoire");
    //     }

    //     // on supprime les blancs superflus
    //     String codeEn = codeEnqueteur.trim();
    //     String pass = password.trim();

    //    Enqueteur enqueteur = pRepository.findByCodeEnqueteur(codeEn);

    //    if (enqueteur == null || !passwordEncoder.matches(pass, enqueteur.getPassword())) {
    //         throw new EntityNotFoundException("Code ou mot de passe incorrect");
    //     }

       
    //     return enqueteur;
    // }

    public String deleteById(String codeEnqueteur) {
        Enqueteur n = pRepository.findByCodeEnqueteur(codeEnqueteur);
        if (n == null) {
            new IllegalStateException("Aucun donnée trouvée");
        }
        pRepository.delete(n);
        return "Supprimé avec succèss";
    }
}
