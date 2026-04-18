package sim.SimTchad.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.TypeMarche;
import sim.SimTchad.model.UniteConventionnelle;
import sim.SimTchad.repository.UniteRepository;

import org.springframework.http.HttpStatus;

import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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
public class UniteService {

    @Autowired
    UniteRepository uniteRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    FileUploade fileUpload;

    public UniteConventionnelle createUnite(UniteConventionnelle unite, MultipartFile imageFile) throws Exception {
        UniteConventionnelle unites = uniteRepository.findByLibelle(unite.getLibelle());

        if (unites != null) {
            new IllegalStateException("cet Unité existe déjà");
        }

        if (imageFile != null) {
            try {
                // Utilisation d'un dossier temporaire sûr
                String tempDir = System.getProperty("java.io.tmpdir");
                Path imageRootLocation = Paths.get(tempDir, "sim"); // ex: /tmp/sim
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                // Génération d'un nom unique pour l'image
                String imageName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(imageName);

                // Copie du fichier uploadé vers le dossier temporaire
                Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

                // Upload sur FTP
                String onlineImagePath = fileUpload.uploadImageToFTP(imagePath, imageName);

                unite.setImage(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }

        unite.setDateAjout(codeGenerator.genereateDate());
        UniteConventionnelle save = uniteRepository.save(unite);

        if (imageFile != null && !imageFile.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/unites/"
                    + save.getIdUnite()
                    + "/images";
            save.setImageUrl(logoUrl);
            return uniteRepository.save(unite);
        }

        return save;
    }

    public UniteConventionnelle updateUnite(UniteConventionnelle unite, Long idUnite, MultipartFile imageFile) throws Exception {
        UniteConventionnelle unites = uniteRepository.findByIdUnite(idUnite);

        unites.setLibelle(unite.getLibelle());
        unites.setSigle(unite.getSigle());
        unites.setDescription(unite.getDescription());
        unites.setConversion(unite.getConversion());
        unites.setUniteStock(unite.getUniteStock());
        unites.setDateModif(codeGenerator.genereateDate());


        if (imageFile != null) {
            try {
                // Utilisation d'un dossier temporaire sûr
                String tempDir = System.getProperty("java.io.tmpdir");
                Path imageRootLocation = Paths.get(tempDir, "sim"); // ex: /tmp/sim
                if (!Files.exists(imageRootLocation)) {
                    Files.createDirectories(imageRootLocation);
                }

                // Génération d'un nom unique pour l'image
                String imageName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
                Path imagePath = imageRootLocation.resolve(imageName);

                // Copie du fichier uploadé vers le dossier temporaire
                Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

                // Upload sur FTP
                String onlineImagePath = fileUpload.uploadImageToFTP(imagePath, imageName);

                unites.setImage(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }

        UniteConventionnelle  save = uniteRepository.save(unites);

        if (imageFile != null && !imageFile.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/unites/"
                    + save.getIdUnite()
                    + "/images";
            save.setImageUrl(logoUrl);
            return uniteRepository.save(save);
        }

        return save;
    }

    public Page<UniteConventionnelle> getAllUnitePageable(Pageable pageable) {
        return uniteRepository.findAll(pageable);
    }

    public UniteConventionnelle getById(Long idUnite) {
        UniteConventionnelle unite = uniteRepository.findByIdUnite(idUnite);
        if (unite == null) {
            new IllegalStateException("Unite non trouvé ");
        }
        return unite;
    }

    public ResponseEntity<String> disableUnite(Long idUnite) throws Exception {
        Optional<UniteConventionnelle> e = Optional.ofNullable(uniteRepository.findByIdUnite(idUnite));
        if (e.isPresent()) {
            e.get().setStatut(false);
            uniteRepository.save(e.get());
            return new ResponseEntity<>("Désactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + idUnite, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<String> enableUnite(Long idUnite) throws Exception {
        Optional<UniteConventionnelle> e = Optional.ofNullable(uniteRepository.findByIdUnite(idUnite));
        if (e.isPresent()) {
            e.get().setStatut(true);
            uniteRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + idUnite, HttpStatus.BAD_REQUEST);
        }
    }

    public List<UniteConventionnelle> getAllUnites() {
        List<UniteConventionnelle> uniteList = uniteRepository.findAll();

        if (uniteList.isEmpty()) {
            throw new ResourceNotFoundException("Liste sous region vide");
        }

        uniteList = uniteList
                .stream().sorted((u1, u2) -> u2.getLibelle().compareTo(u1.getLibelle()))
                .collect(Collectors.toList());

        return uniteList;

    }

    public String deleteUnite(Long idUnite) {
        UniteConventionnelle unite = uniteRepository.findByIdUnite(idUnite);
        uniteRepository.delete(unite);
        return "Supprimé avec success";
    }
}
