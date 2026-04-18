package sim.SimTchad.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.NoContentException;
import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.Commune;
import sim.SimTchad.repository.ActeurRepository;

@Service
public class ActeurService {

    @Autowired
    ActeurRepository pRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    FileUploade fileUpload;

    public Acteur createActeur(Acteur acteur, MultipartFile imageFile) throws Exception {

        if (imageFile != null) {
            String imageLocation = "/sim";
            try {
                Path imageRootLocation = Paths.get(imageLocation);
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                String imageName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(imageName);
                Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
                String onlineImagePath = fileUpload.uploadImageToFTP(imagePath, imageName);

                acteur.setLogo(imageName);
            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage());
            }
        }

       
        if ((acteur.getCodeActeur() != null)) {
            // Vérifier si un acteur a le même numéro de téléphone et le même numéro WhatsApp
            Acteur existingActeur = pRepository.findByCodeActeur(acteur.getCodeActeur());
            if (existingActeur != null) {
                // Si un acteur avec le même numéro de téléphone et le même numéro WhatsApp existe déjà
                throw new IllegalArgumentException("Un compte avec le même code existe déjà");
            }
        }

        if ((acteur.getPassword() != null)) {
            //On hashe le mot de passe
            // String passWordHasher = passwordEncoder.encode(acteur.getPassword());
            String passWordHasher = passwordEncoder.encode(acteur.getPassword());
            acteur.setPassword(passWordHasher);
        }

        // String codes = codeGenerator.genererCode();
        acteur.setDateAjout(codeGenerator.genereateDate());
        return pRepository.save(acteur);
    }

    public Acteur updateActeur(Acteur acteur, Long idActeur, MultipartFile imageFile) throws Exception {

        Acteur ac = pRepository.findByIdActeur(idActeur);
        if (ac == null) {
            throw new IllegalArgumentException("Aucun acteur trouvé");
        }
        if (imageFile != null) {
            String imageLocation = "/sim";
            try {
                Path imageRootLocation = Paths.get(imageLocation);
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                String imageName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(imageName);
                Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
                String onlineImagePath = fileUpload.uploadImageToFTP(imagePath, imageName);

                ac.setLogo(imageName);
            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage());
            }
        }

        ac.setNomActeur(acteur.getNomActeur());
        ac.setEmail(acteur.getEmail());
        ac.setAdresse(acteur.getAdresse());
        ac.setLocalite(acteur.getLocalite());
        ac.setTelephone(acteur.getTelephone());
        ac.setWhatsApp(acteur.getWhatsApp());
        ac.setTypeActeur(acteur.getTypeActeur());
        ac.setLien(acteur.getLien());
        ac.setCategorieProduit(acteur.getCategorieProduit());
        ac.setObservation(acteur.getObservation());
        ac.setLatitude(acteur.getLatitude());
        ac.setLongitude(acteur.getLongitude());

        ac.setDateModif(codeGenerator.genereateDate());
       
        return pRepository.save(ac);
    }

    public Acteur updatePassWord(Long idActeur, String newPassWord) throws Exception {
        Optional<Acteur> acteurOpt = Optional.ofNullable(pRepository.findByIdActeur(idActeur));

        if (acteurOpt.isPresent()) {
            Acteur acteur = acteurOpt.get();

            // Hacher le nouveau mot de passe
            // String hashedPassword = passwordEncoder.encode(newPassWord);
            // acteur.setPassword(hashedPassword);
            acteur.setDateModif(LocalDateTime.now().toString());

            return pRepository.save(acteur);
        } else {
            throw new Exception("Acteur non trouvé avec l'ID : " + idActeur);
        }
    }

    public Acteur getById(Long idActeur) {
        Acteur ac = pRepository.findByIdActeur(idActeur);

        if (ac == null) {
            new IllegalStateException("Acteur non trouvée");
        }

        return ac;
    }
   
    public List<Acteur> getByLibelle() {
        List<Acteur> ac = pRepository.findByTypeActeur_Libelle("OPA");

        if (ac.isEmpty()) {
            new IllegalStateException("Acteur non trouvée");
        }

        return ac;
    }

    public List<Acteur> getAll() {
        List<Acteur> acteur = pRepository.findAll();

        if (acteur.isEmpty()) {
            new IllegalStateException("Acteur non trouvé");
        }

        acteur = acteur
                .stream()
                .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
                .collect(Collectors.toList());

        return acteur;
    }

    // public List<Acteur> getEnqueteur(String codeEnqueteur) {
    //     List<Acteur>  r= pRepository.findActeursByEnqueteur(codeEnqueteur);
    //     return r;
    // }

    // public List<Acteur> getAllByIdEnqueteur(Long idEnqueteur) {
    //     List<Acteur> acteur = pRepository.findByEnqueteur_IdEnqueteur(idEnqueteur);
    //     if (acteur.isEmpty()) {
    //         new IllegalStateException("Acteur non trouvé");
    //     }
    //     acteur = acteur
    //         .stream()
    //         .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
    //         .collect(Collectors.toList());
    //     return acteur;
    // }
    public ResponseEntity<String> disableActeur(Long id) throws Exception {
        Optional<Acteur> acteur = pRepository.findById(id);
        if (acteur.isPresent()) {
            acteur.get().setStatutActeur(false);
            pRepository.save(acteur.get());
            // Alerte alerte = new Alerte(acteur.get().getEmailActeur(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur " , "Desactivation de compte par l'administrateur de koumi");
            // alerte.setId(idGenerator.genererCode());
            // alerteRepository.save(alerte);
            // emailService.sendSimpleMail(alerte);
            // messageService.sendMessagePersonnalAndSave(acteur.get().getWhatsAppActeur(), "Votre compte a été desactivé par l'administrateur vous ne pouvez plus acceder à votre compte veuillez contacter l'administrateur ");
            return new ResponseEntity<>("L'acteur " + acteur.get().getNomActeur() + " a été désactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Admin non trouvé avec l'ID " + id, HttpStatus.BAD_REQUEST);
        }
    }

    //activer un acteur
    public ResponseEntity<String> enableActeur(Long id) throws Exception {
        Optional<Acteur> acteur = pRepository.findById(id);
        if (acteur.isPresent()) {
            acteur.get().setStatutActeur(true);
            pRepository.save(acteur.get());
            //  Alerte alerte = new Alerte(acteur.get().getEmailActeur(), "Votre compte a été activé par l'admin vous pouvez acceder votre compte" , "Activation de compte par l'administrateur de koumi");
            //  alerte.setId(idGenerator.genererCode());
            //  alerteRepository.save(alerte);
            //  emailService.sendSimpleMail(alerte);
            //  messageService.sendMessagePersonnalAndSave(acteur.get().getWhatsAppActeur(), "Votre compte a été activé par l'admin vous pouvez acceder votre compte");
            return new ResponseEntity<>("Le compte de " + acteur.get().getNomActeur() + " a été activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Acteur non trouvé avec l'ID " + id, HttpStatus.BAD_REQUEST);
        }
    }

    //Se connecter
    public Acteur loginActeur(String codeActeur, String password) {
        Acteur acteur = pRepository.findByCodeActeur(codeActeur);

        if (acteur == null || !passwordEncoder.matches(password, acteur.getPassword())) {
            throw new EntityNotFoundException("Code ou mot de passe incorrect");
        }

        // if(acteur.getStatutActeur()==false){
        //     throw new NoContentException("Connexion échoué votre compte  est desactivé \n veuillez contacter l'administrateur pour la procedure d'activation de votre compte !");
        // }
        return acteur;
    }

    

    public String deleteById(Long idActeur) {
        Acteur n = pRepository.findByIdActeur(idActeur);
        if (n == null) {
            new IllegalStateException("Aucun donnée trouvée");
        }
        pRepository.delete(n);
        return "Supprimé avec succèss";
    }
}
