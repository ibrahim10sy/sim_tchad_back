package sim.SimTchad.service;

import java.util.*;
// import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
// import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfDocument;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import sim.SimTchad.config.GreenApiConfig;
import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.EnqueteMagasin;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.GroupContact;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.model.PrixMagasin;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.repository.ActeurRepository;
import sim.SimTchad.repository.EnqueteMagasinRepo;
import sim.SimTchad.repository.EnqueteurRepository;
import sim.SimTchad.repository.PrixMagasinRepository;

import java.io.*;
import java.util.stream.Collectors;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.*;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PrixMagasinService {

    @Autowired
    PrixMagasinRepository pRepository;
    @Autowired
    ActeurRepository acteurRepository;
    @Autowired
    EnqueteMagasinRepo enqueteMagasinRepo;
    @Autowired
    EnqueteurRepository enqueteurRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    EmailService emailService;
    @Autowired
    SendMessage send;
    @Autowired
    FileUploade fileUpload;
    @Autowired
    GreenApiConfig greenApiConfig;

    public PrixMagasin createPrixMagasin(PrixMagasin prix, MultipartFile imageFile) throws Exception {

        Long currentMaxId = pRepository.findMaxIdPrixMagasin();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);

        if (prix.getCodePrix() != null) {
            PrixMagasin a = pRepository.findByCodePrix(prix.getCodePrix());
            if (a != null) {
                throw new IllegalArgumentException("Une collecte existe déjà avec le même code");
            }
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

                prix.setImage(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }

        long newId = idGenerator.getAndIncrement();
        int random = new Random().nextInt(9000) + 1000;
        String code = "Col_" + random + "_" + newId;

        prix.setCodePrix(code);
        prix.setStatut("En cours");
        prix.setDateEnregistrement(codeGenerator.genereateDate());

        PrixMagasin p = pRepository.save(prix);

        if (imageFile != null && !imageFile.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/prix-magasins/"
                    + p.getIdPrixMagasin()
                    + "/images";
            p.setImageUrl(logoUrl);
            pRepository.save(p);
        }
        return p;
    }

    public List<PrixMagasin> createPrixMagasinList(List<PrixMagasin> prixList, List<MultipartFile> imageFiles)
            throws Exception {
        long startTime = System.currentTimeMillis();
        System.out.println("Début ajout");

        if (prixList == null || prixList.isEmpty()) {
            throw new IllegalArgumentException("La liste de prix est vide");
        }

        Long currentMaxId = pRepository.findMaxIdPrixMagasin();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);

        List<PrixMagasin> savedPrixList = new ArrayList<>();

        int imageIndex = 0;

        for (PrixMagasin prix : prixList) {
            long newId = idGenerator.getAndIncrement();
            int random = new Random().nextInt(9000) + 1000;
            String code = "Col_" + random + "_" + newId;

            prix.setCodePrix(code);
            prix.setDateEnregistrement(codeGenerator.genereateDate());

            boolean imageUploaded = false; // ✅ suivre si une image est ajoutée

            if (imageFiles != null && imageIndex < imageFiles.size()) {
                MultipartFile imageFile = imageFiles.get(imageIndex);

                if (imageFile != null && !imageFile.isEmpty()) {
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

                        prix.setImage(imageName);

                        // Optionnel : supprimer le fichier temporaire après upload
                        Files.deleteIfExists(imagePath);

                    } catch (IOException e) {
                        throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
                    }
                }
            }

            System.out.println("Ajout de l'objet PrixMagasin avec le code : " + code);
            PrixMagasin savedPrix = pRepository.save(prix);

            // ✅ Correction ici
            if (imageUploaded) {
                String logoUrl = "https://api.sim-prix.net/api/prix-magasins/"
                        + savedPrix.getIdPrixMagasin()
                        + "/images";
                savedPrix.setImageUrl(logoUrl);
                pRepository.save(savedPrix);
            }

            savedPrixList.add(savedPrix);
        }

        long ajoutEndTime = System.currentTimeMillis();
        System.out.println("Temps d'ajout des PrixMagasin : " + (ajoutEndTime - startTime) + " ms");
        try {
            long sendStartTime = System.currentTimeMillis();
            System.out.println("Envoi du message après ajout...");
            // sendMessageToAdmin(savedPrixList);
            long sendEndTime = System.currentTimeMillis();
            System.out.println("Temps d'envoi du message : " + (sendEndTime - sendStartTime) + " ms");
        } catch (Exception e) {
            System.err.println("Échec de l'envoi du message : " + e.getMessage());
        }
        return savedPrixList;
    }

    public ResponseEntity<String> sendMessageToAdmin(List<PrixMagasin> prixList) throws Exception {
        System.out.println("Debut.....");
        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des prix vide", HttpStatus.BAD_REQUEST);
        }

        PrixMagasin m = prixList.get(0);
        EnqueteMagasin enquete = m.getEnqueteMagasin();
        // EnqueteMagasin enquete =
        // EnqueteMagasinRepo.findByNumFiche(m.getEnqueteMagasin().getNumFiche());
        Enqueteur enqueteur = m.getEnqueteur();
        Personnel per = enqueteur.getPersonnel();
        // Acteur admins = enqueteur.getActeur();
        // Enqueteur enqueteur =
        // enqueteurRepository.findByCodeEnqueteur(m.getEnqueteur().getCodeEnqueteur());

        Set<String> numeros = new HashSet<>();
        // if (admins != null && admins.getWhatsApp() != null) {
        // numeros.add(admins.getWhatsApp());
        // }
        if (enqueteur != null && enqueteur.getWhatsApp() != null) {
            numeros.add(enqueteur.getWhatsApp());
        }
        if (per != null && per.getWhatsApp() != null) {
            numeros.add(per.getWhatsApp());
        }

        if (!numeros.isEmpty()) {
            try {
                byte[] pdfBytes = generateEnquetePdfBytes(prixList, enquete, enqueteur);
                String msg = "Résumé de l'enquête : " +
                        (m.getMagasin() != null ? m.getMagasin().getNomMagasin() : "");

                String filename = "enquete_" +
                        (m.getMagasin() != null ? m.getMagasin().getNomMagasin() : "")
                        + ".pdf";

                for (String num : numeros) {
                    send.sendFile(num, pdfBytes, filename, msg);
                    System.out.println("Envoi de la notification aux numéros : " + num);

                }

                return ResponseEntity.ok("PDF envoyé avec succès aux destinataires");
            } catch (Exception e) {
                throw new Exception("Erreur lors de l'envoi du PDF : " + e.getMessage());
            }
        }

        return new ResponseEntity<>("Aucun administrateur ou enquêteur trouvé", HttpStatus.NOT_FOUND);
    }

    public byte[] generateEnquetePdfBytes(List<PrixMagasin> prixList, EnqueteMagasin enquete, Enqueteur enqueteur)
            throws DocumentException, IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        PrixMagasin m = (prixList != null && !prixList.isEmpty()) ? prixList.get(0) : null;
        Magasin magasin = (m != null) ? m.getMagasin() : null;

        // Ajouter un logo (à gauche, redimensionné)
        try {
            Image logo = Image.getInstance("classpath:static/logo.jpeg"); // ou un chemin absolu
            logo.scaleToFit(90, 90);
            logo.setAlignment(Image.ALIGN_CENTER);
            document.add(logo);
        } catch (Exception e) {
            // Si le logo ne se charge pas, ce n'est pas bloquant
            System.err.println("Logo non trouvé ou erreur : " + e.getMessage());
        }

        document.add(new Paragraph(" "));
        Paragraph title = new Paragraph("Système d'information sur les Marchés du Riz et de l'oignon au Cameroun",
                new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD));
        document.add(title);
        document.add(new Paragraph(" "));

        Paragraph titre = new Paragraph("Résumé de l'Enquête", new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD));
        titre.setAlignment(Element.ALIGN_CENTER);
        document.add(titre);
        document.add(new Paragraph(" ")); // ligne vide

        document.add(new Paragraph("Numéro de fiche : " + enquete.getNumFiche()));
        // Infos Enquête
        document.add(new Paragraph(
                "Numéro de fiche : FICHE-" + (enquete != null ? enquete.getNumFiche() : "Non renseigné")));
        document.add(
                new Paragraph("Point de collecte : " + (magasin != null ? magasin.getNomMagasin() : "Non renseigné")));
        document.add(
                new Paragraph("Collecteur : " + (enqueteur != null ? enqueteur.getNomEnqueteur() : "Non renseigné")));
        document.add(new Paragraph("Contact : " + (enqueteur != null ? enqueteur.getWhatsApp() : "Non renseigné")));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Produits et Prix Collectés :", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        document.add(new Paragraph(" ")); // ligne vide

        // Création du tableau
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

        Stream.of("Produit", "Prix bord champ (F CFA)", "Prix de vente (F CFA)",
                "Quantité", "Date de la collecte", "Statut")
                .forEach(header -> {
                    PdfPCell cell = new PdfPCell(new Phrase(header));
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cell);
                });

        for (PrixMagasin prix : prixList) {
            table.addCell(prix.getProduit().getNomProduit());
            // table.addCell(String.valueOf(prix.getPrixVente()));
            // table.addCell(String.valueOf(prix.getPrixBordChamp()));
            table.addCell(String.valueOf(prix.getPrixBordChamp() + "/" + prix.getUniteMesure()));
            table.addCell(String.valueOf(prix.getPrixVente() + "/" + prix.getUniteMesure()));
            table.addCell(String.valueOf(prix.getStockDisponible()));
            table.addCell(String.valueOf(prix.getDateAjout()));
            table.addCell(prix.getStatut() != null ? prix.getStatut() : "Non défini");
        }

        document.add(table);
        document.close();

        return out.toByteArray();
    }

   
    public PrixMagasin updatePrixMagasin(PrixMagasin prix, String codePrix, MultipartFile imageFile) throws Exception {

        PrixMagasin prixx = pRepository.findByCodePrix(codePrix);
        prixx.setMagasin(prix.getMagasin());
        prixx.setNiveau(prix.getNiveau());
        prixx.setObservation(prix.getObservation());
        prixx.setPrixBordChamp(prix.getPrixBordChamp());
        prixx.setPrixVente(prix.getPrixVente());
        prixx.setPrixTransport(prix.getPrixTransport());
        prixx.setVariete(prix.getVariete());
        prixx.setAge(prix.getAge());
        prixx.setStockDisponible(prix.getStockDisponible());
        prixx.setProduit(prix.getProduit());
        prixx.setStatut("En cours");
        prixx.setDateModif(codeGenerator.genereateDate());
        // prixx.setCodePrix(prix.getCodePrix());
        prixx.setLatitude(prix.getLatitude());
        prixx.setLongitude(prix.getLongitude());
        prixx.setUniteMesure(prix.getUniteMesure());
        prixx.setUniteTransport(prix.getUniteTransport());
        prixx.setMoyenTransport(prix.getMoyenTransport());
        prixx.setQualiteProduit(prix.getQualiteProduit());

       if (imageFile != null && !imageFile.isEmpty()) {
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

                        prixx.setImage(imageName);

                        // Optionnel : supprimer le fichier temporaire après upload
                        Files.deleteIfExists(imagePath);

                    } catch (IOException e) {
                        throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
                    }
                }

                 PrixMagasin savedPrix = pRepository.save(prixx);

            // ✅ Correction ici
            if (imageFile != null && !imageFile.isEmpty()) {
                String logoUrl = "https://api.sim-prix.net/api/prix-magasins/"
                        + savedPrix.getIdPrixMagasin()
                        + "/images";
                savedPrix.setImageUrl(logoUrl);
                pRepository.save(savedPrix);
            }
            
        return savedPrix;
    }

    public PrixMagasin getById(String codePrix) {
        PrixMagasin prix = pRepository.findByCodePrix(codePrix);
        return prix;
    }

    public List<PrixMagasin> getAll() {
        List<PrixMagasin> prix = pRepository.findAll();

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Magasin non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());
        return prix;
    }

    public List<PrixMagasin> getAllByNumFiche(String numFiche) {
        List<PrixMagasin> prix = pRepository.findByEnqueteMagasin_NumFiche(numFiche);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMagasin> getAllByEnqueteurAndStatutFalse(String codeEnqueteur) {
        List<PrixMagasin> prix = pRepository.findByEnqueteur_CodeEnqueteurAndStatut(codeEnqueteur, "Non valide");

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Magasin non trouvee");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());
        return prix;
    }

    public ResponseEntity<String> enablePrix(String codePrix) throws Exception {
        Optional<PrixMagasin> p = Optional.ofNullable(pRepository.findByCodePrix(codePrix));
        if (p.isPresent()) {
            p.get().setStatut("Valide");
            pRepository.save(p.get());
            return new ResponseEntity<>("Validé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>(" non trouvé avec l'ID " + codePrix, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<String> disablePrix(String codePrix) throws Exception {
        Optional<PrixMagasin> p = Optional.ofNullable(pRepository.findByCodePrix(codePrix));
        if (p.isPresent()) {
            p.get().setStatut("Non valide");
            pRepository.save(p.get());
            return new ResponseEntity<>("Non valide avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>(" non trouvé avec l'ID " + codePrix, HttpStatus.BAD_REQUEST);
        }
    }

    public List<PrixMagasin> getAllByIdMagasinByProduct(String codeMagasin) {
        Pageable pageable = PageRequest.of(0, 15);
        List<PrixMagasin> prix = pRepository.findLatestPricesByMagasin(codeMagasin, pageable);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Magasin non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());
        return prix;
    }

    public ResponseEntity<String> enableAll(String numFiche) {
        List<PrixMagasin> prix = pRepository.findByEnqueteMagasin_NumFiche(numFiche);

        if (prix.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Prix Magasin non trouvé");
        }

        prix.forEach(p -> p.setStatut("Valide"));
        pRepository.saveAll(prix);

        try {
            long sendStartTime = System.currentTimeMillis();
            System.out.println("Envoi du message après ajout...");
            sendMessageToGroup(prix);
            long sendEndTime = System.currentTimeMillis();
            System.out.println("Temps d'envoi du message : " + (sendEndTime - sendStartTime) + " ms");
        } catch (Exception e) {
            System.err.println("Échec de l'envoi du message : " + e.getMessage());
        }

        return ResponseEntity.ok("Validé avec succès");
    }

    public ResponseEntity<String> sendMessageToGroup(List<PrixMagasin> prixList) throws Exception {
        System.out.println("Début de l'envoi asynchrone...");

        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des prix vide", HttpStatus.BAD_REQUEST);
        }

        PrixMagasin m = prixList.get(0);
        EnqueteMagasin enquete = m.getEnqueteMagasin();
        Enqueteur enqueteur = enquete.getEnqueteur();

        try {
            byte[] pdfBytes = generateEnquetePdfBytes(prixList, enquete, enqueteur);
            String msg = "Résumé de l'enquête : " +
                    (m.getMagasin() != null ? m.getMagasin().getNomMagasin() : "");

            String filename = "enquete_" +
                    (m.getMagasin() != null ? m.getMagasin().getNomMagasin() : "")
                    + ".pdf";

            List<String> groupIds = getAllGroupIds();
            if (groupIds.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Aucun groupe trouvé.");
            }

            for (String groupId : groupIds) {
                send.sendFileToGroup(groupId, pdfBytes, filename, msg);
                System.out.println("Envoi de la notification aux numéros : " + groupId);
            }

            return ResponseEntity.ok("L'envoi du PDF est en cours pour tous les groupes (mode asynchrone).");
        } catch (Exception e) {
            throw new Exception("Erreur d'envoi (async) : " + e.getMessage());
        }
    }

    private List<String> getAllGroupIds() {
        String apiKey = greenApiConfig.getApiId();
        String apiToken = greenApiConfig.getApiToken();
        String apiUrl = greenApiConfig.getApiUrl();

        try {
            String fullUrl = apiUrl + apiKey + "/getContacts/" + apiToken + "?group=true";
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<GroupContact[]> response = restTemplate.getForEntity(fullUrl, GroupContact[].class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return Arrays.stream(response.getBody())
                        .map(GroupContact::getId)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des groupes : " + e.getMessage());
        }
        return Collections.emptyList();
    }

    public List<PrixMagasin> getAllByIdProduit(String codeProduit, Pageable p) {
        List<PrixMagasin> prix = pRepository.findByProduit_CodeProduit(codeProduit, p);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());
        return prix;
    }

    public List<PrixMagasin> getAllPrixByMagasin(String codeMagasin) {
        List<PrixMagasin> prix = pRepository.findByMagasin_CodeMagasin(codeMagasin);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMagasin> getLatestPriceProduct(String codeProduit) {

        Pageable pageable = PageRequest.of(0, 20);
        List<PrixMagasin> prix = pRepository.findLatestPricesByProduit(codeProduit, pageable);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }
        return prix;
    }

    public ResponseEntity<String> disableAll(String numFiche) {
        List<PrixMagasin> prix = pRepository.findByEnqueteMagasin_NumFiche(numFiche);

        if (prix.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Prix Magasin non trouvé");
        }

        prix.forEach(p -> p.setStatut("Non valide"));
        pRepository.saveAll(prix);

        return ResponseEntity.ok("Validé avec succès");
    }

    public String deleteByIdprix(String code) {
        PrixMagasin n = pRepository.findByCodePrix(code);
        if (n == null) {
            new IllegalStateException("Aucun donnée trouvée");
        }
        pRepository.delete(n);
        return "Supprimé avec succèss";
    }
}
