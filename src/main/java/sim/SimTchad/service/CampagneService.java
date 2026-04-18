package sim.SimTchad.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.Campagne;
import sim.SimTchad.model.CategorieProduit;
import sim.SimTchad.repository.CampagneRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CampagneService {

    @Autowired
    CampagneRepository vRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    FileUploade fileUpload;

    public Campagne createCampagne(Campagne b, MultipartFile fichier) throws Exception {

        if (b.getCodeCampagne() != null) {
            Campagne a = vRepository.findByCodeCampagne(b.getCodeCampagne());

            if (a != null) {
                new IllegalStateException("Existe déjà avec le même code");
            }
        }

        if (fichier != null) {
            try {
                // Utilisation d'un dossier temporaire sûr
                String tempDir = System.getProperty("java.io.tmpdir");
                Path imageRootLocation = Paths.get(tempDir, "sim"); // ex: /tmp/sim
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                // Génération d'un nom unique pour l'image
                String imageName = UUID.randomUUID().toString() + "_" + fichier.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(imageName);

                // Copie du fichier uploadé vers le dossier temporaire
                Files.copy(fichier.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

                // Upload sur FTP
                String onlineImagePath = fileUpload.uploadFileToFTP(imagePath, imageName);

                b.setFicheRapport(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }
        Campagne save = vRepository.save(b);

        if (fichier != null && !fichier.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/campagnes/"
                    + save.getIdCampagne()
                    + "/file";
            save.setFicheRapportUrl(logoUrl);
            return vRepository.save(save);
        }

        b.setDateAjout(codeGenerator.genereateDate());
        return vRepository.save(b);
    }

    public Campagne updateCampagne(Campagne b, String codeCampagne, MultipartFile fichier) throws Exception {
        Campagne var = vRepository.findByCodeCampagne(codeCampagne);

        var.setCommentaire(b.getCommentaire());
        var.setAnneeDebut(b.getAnneeDebut());
        var.setAnneeFin(b.getAnneeFin());
        var.setDateModif(codeGenerator.genereateDate());



         if (fichier != null) {
            try {
                // Utilisation d'un dossier temporaire sûr
                String tempDir = System.getProperty("java.io.tmpdir");
                Path imageRootLocation = Paths.get(tempDir, "sim"); // ex: /tmp/sim
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                // Génération d'un nom unique pour l'image
                String imageName = UUID.randomUUID().toString() + "_" + fichier.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(imageName);

                // Copie du fichier uploadé vers le dossier temporaire
                Files.copy(fichier.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

                // Upload sur FTP
                String onlineImagePath = fileUpload.uploadFileToFTP(imagePath, imageName);

                var.setFicheRapport(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }
        Campagne save = vRepository.save(var);

        if (fichier != null && !fichier.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/campagnes/"
                    + save.getIdCampagne()
                    + "/file";
            save.setFicheRapportUrl(logoUrl);
            return vRepository.save(var);
        }

        return save;
    }

    public Campagne getById(String codeCompagne) {
        Campagne Campagne = vRepository.findByCodeCampagne(codeCompagne);
        if (Campagne == null) {
            new IllegalStateException("Non trouvé");
        }
        return Campagne;
    }

    public ResponseEntity<String> enableCampagne(String codeCompagne) throws Exception {
        Optional<Campagne> e = Optional.ofNullable(vRepository.findByCodeCampagne(codeCompagne));

        if (e.isPresent()) {
            e.get().setStatut(true);
            vRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeCompagne, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<String> disableCampagne(String codeCompagne) throws Exception {
        Optional<Campagne> e = Optional.ofNullable(vRepository.findByCodeCampagne(codeCompagne));

        if (e.isPresent()) {
            e.get().setStatut(false);
            vRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeCompagne, HttpStatus.BAD_REQUEST);
        }

    }

    public List<Campagne> getAllCampagnes() {
        List<Campagne> CampagneList = vRepository.findAll();

        if (CampagneList.isEmpty()) {
            throw new ResourceNotFoundException("Liste vide");
        }

        return CampagneList;
    }

    public String deleteCampagne(String codeCompagne) {
        Campagne campagne = vRepository.findByCodeCampagne(codeCompagne);
        vRepository.delete(campagne);
        return "Supprimé avec success";
    }
}
