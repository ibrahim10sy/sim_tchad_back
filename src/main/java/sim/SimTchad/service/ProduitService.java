package sim.SimTchad.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import sim.SimTchad.model.Marche;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.model.Produit;
import sim.SimTchad.repository.ProduitRepository;

@Service
public class ProduitService {
    
    @Autowired
    ProduitRepository pRepository;
    @Autowired
    FileUploade fileUpload;
    @Autowired
    CodeGenerator codeGenerator;

    public Produit createProduit(Produit produit, MultipartFile imageFile) throws Exception{
        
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

                produit.setImage(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }

            // String codes = codeGenerator.genererCode();
        if(produit.getCodeProduit() != null){
            Produit a = pRepository.findByCodeProduit(produit.getCodeProduit());
            if(a != null){
                throw new IllegalArgumentException("Un produit existe déjà avec le même code");
            }
        }

            produit.setDateAjout(codeGenerator.genereateDate());

            Produit p = pRepository.save(produit);
            if (imageFile != null && !imageFile.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/produits/"
                    + p.getCodeProduit()
                    + "/images";
            p.setImageUrl(logoUrl);
            return pRepository.save(p);
        }

            return p;
}

        public Produit updateProduit(Produit produit, MultipartFile imageFile,String codeProduit) throws Exception{
            Produit p = pRepository.findByCodeProduit(codeProduit);
            p.setNomProduit(produit.getNomProduit());
            p.setDescription(produit.getDescription());
            p.setCategorieProduit(produit.getCategorieProduit());
            p.setDateModif(codeGenerator.genereateDate());
           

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

                p.setImage(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }
                
                Produit pr = pRepository.save(p);
                    if (imageFile != null && !imageFile.isEmpty()) {
                    String logoUrl = "https://api.sim-prix.net/api/produits/"
                            + pr.getCodeProduit()
                            + "/images";
                    pr.setImageUrl(logoUrl);
                    return pRepository.save(pr);
                }

                return pr;
            }

            public Produit getProduitById(String codeProduit) {
                Produit p = pRepository.findByCodeProduit(codeProduit);
                return p;
            }

            public List<Produit> getProduitByCategorie(String libelle) {
                List<Produit> p = pRepository.findByCategorieProduit_libelle(libelle);
                return p;
            }

            // public List<Produit> getProduitByForme(String libelle) {
            //     List<Produit> p = pRepository.findByFormeProduit_libelle(libelle);
            //     return p;
            // }

            public List<Produit> getAllProduits() {
                List<Produit> produitList = pRepository.findAll();

                if(produitList.isEmpty())
                    new IllegalStateException("Aucun produit trouvé");
                
                produitList = produitList
                .stream()
                .sorted((s1, s2) -> s2.getNomProduit().compareTo(s1.getNomProduit()))
                .collect(Collectors.toList());

                return produitList;
            }

             public ResponseEntity<String> enableProduit(String codeProduit) throws Exception {
                Optional<Produit> e = Optional.ofNullable(pRepository.findByCodeProduit(codeProduit));
                if (e.isPresent()) {
                    e.get().setStatut(true);
                    pRepository.save(e.get());
                    return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
                } else {
                    return new ResponseEntity<>("Non trouvé avec l'ID " + codeProduit, HttpStatus.BAD_REQUEST);
                }
            }

            public ResponseEntity<String> disableProduit(String codeProduit) throws Exception {
                Optional<Produit> e = Optional.ofNullable(pRepository.findByCodeProduit(codeProduit));
                if (e.isPresent()) {
                    e.get().setStatut(false);
                    pRepository.save(e.get());
                    return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
                } else {
                    return new ResponseEntity<>("Non trouvé avec l'ID " + codeProduit, HttpStatus.BAD_REQUEST);
                }
            }

            public String deleteProduitById(String codeProduit) {
                Produit p = pRepository.findByCodeProduit(codeProduit);
                pRepository.delete(p);
                return "Produit supprimé avec succès";
            }
}
