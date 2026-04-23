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
import org.springframework.scheduling.annotation.Async;
// import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.*;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfDocument;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import sim.SimTchad.config.GreenApiConfig;
import sim.SimTchad.dto.DonneeSpecifiqueRequest;
import sim.SimTchad.model.Acteur;
import sim.SimTchad.model.CaracteristiqueProduit;
import sim.SimTchad.model.Commune;
import sim.SimTchad.model.Correspondant;
import sim.SimTchad.model.DonneeSpecifique;
import sim.SimTchad.model.EnqueteCollecte;
import sim.SimTchad.model.EnqueteCollecteDTO;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.GroupContact;
import sim.SimTchad.model.Marche;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.model.Validation;
import sim.SimTchad.repository.ActeurRepository;
import sim.SimTchad.repository.CaracteristiqueProduitRepository;
import sim.SimTchad.repository.CommuneRepository;
import sim.SimTchad.repository.CorrespondantRepository;
import sim.SimTchad.repository.EnqueteCollecteRepo;
import sim.SimTchad.repository.EnqueteurRepository;
import sim.SimTchad.repository.MarcheRepository;
import sim.SimTchad.repository.PrixMarcheRepository;
import sim.SimTchad.repository.ValidationRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
// import org.springframework.scheduling.annotation.Async;
// import java.util.concurrent.CompletableFuture;

@Service
public class PrixMarcheService {

    @Autowired
    PrixMarcheRepository pRepository;
    @Autowired
    ActeurRepository acteurRepository;
    @Autowired
    EnqueteCollecteRepo enqueteCollecteRepo;
    @Autowired
    EnqueteurRepository enqueteurRepository;
    @Autowired
    CorrespondantRepository correspondantRepository;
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
    @Autowired
    MarcheRepository marcheRepository;
    @Autowired
    CommuneRepository communeRepository;
    @Autowired
    CaracteristiqueProduitRepository caracteristiqueRepository;
    @Autowired
    DonneeSpecifiqueService donneeSpecifiqueService;
    @Autowired
    ValidationRepository validationRepository;

    SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH);
    DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    // @Autowired
    // AsyncSendService asyncSendService;

    public PrixMarche createPrixMarche(PrixMarche prix, MultipartFile imageFile) throws Exception {

        Long currentMaxId = pRepository.findMaxIdPrixMarche();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);

        if (prix.getCodePrix() != null) {
            PrixMarche a = pRepository.findByCodePrix(prix.getCodePrix());
            if (a != null) {
                throw new IllegalArgumentException("Une collecte marche existe déjà avec le même code");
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

        var newId = idGenerator.getAndIncrement();
        int random = new Random().nextInt(9000) + 1000;
        String code = "Col_" + random + "_" + newId;

        prix.setCodePrix(code);
        prix.setStatut("En cours");
        prix.setDateEnregistrement(codeGenerator.genereateDate());

        PrixMarche p = pRepository.save(prix);

        if (imageFile != null && !imageFile.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/prix-marches/"
                    + p.getIdPrixMarche()
                    + "/images";
            p.setImageUrl(logoUrl);
            pRepository.save(p);
        }
        return p;
    }

    public List<PrixMarche> createPrixMarcheList(List<PrixMarche> prixList, List<MultipartFile> imageFiles,
            List<List<DonneeSpecifiqueRequest>> donneesSpecifiquesList)
            throws Exception {
        long startTime = System.currentTimeMillis();
        System.out.println("Début ajout");

        if (prixList == null || prixList.isEmpty()) {
            throw new IllegalArgumentException("La liste de prix est vide");
        }

        Long currentMaxId = pRepository.findMaxIdPrixMarche();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);

        List<PrixMarche> savedPrixList = new ArrayList<>();

        int imageIndex = 0; // pour suivre les images utilisées

        for (int i = 0; i < prixList.size(); i++) {
            PrixMarche prix = prixList.get(i);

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

            System.out.println("Ajout de l'objet PrixMarche avec le code : " + code);

            PrixMarche savedPrix = pRepository.save(prix);

            if (donneesSpecifiquesList != null && i < donneesSpecifiquesList.size()) {
                List<DonneeSpecifiqueRequest> requests = donneesSpecifiquesList.get(i);

                donneeSpecifiqueService.saveAll(savedPrix, requests);
            }

            // ✅ Correction ici
            if (imageUploaded) {
                String logoUrl = "https://api.sim-prix.net/api/prix-marches/"
                        + savedPrix.getCodePrix()
                        + "/images";
                savedPrix.setImageUrl(logoUrl);
                pRepository.save(savedPrix);
            }

            savedPrixList.add(savedPrix);
        }

        System.out.println("Temps d'ajout des PrixMarche : " + (System.currentTimeMillis() - startTime) + " ms");

        try {
            long sendStartTime = System.currentTimeMillis();
            sendMessageToAdmin(savedPrixList);
            System.out.println("Temps d'envoi du message : " + (System.currentTimeMillis() - sendStartTime) + " ms");
        } catch (Exception e) {
            System.err.println("Échec de l'envoi du message : " + e.getMessage());
        }

        return savedPrixList;
    }

    @Async
    public ResponseEntity<String> sendMessageToAdmin(List<PrixMarche> prixList) throws Exception {
        System.out.println("Debut.....");
        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des prix vide", HttpStatus.BAD_REQUEST);
        }

        PrixMarche m = prixList.get(0);
        EnqueteCollecte enquete = m.getEnqueteCollecte();

        Enqueteur enqueteur = m.getEnqueteur();
        Personnel per = enqueteur.getPersonnel();

        Set<String> numeros = new HashSet<>();

        if (enqueteur != null && enqueteur.getWhatsApp() != null)
            numeros.add(enqueteur.getWhatsApp());
        if (per != null && per.getWhatsApp() != null)
            numeros.add(per.getWhatsApp());

        if (!numeros.isEmpty()) {
            try {
                byte[] pdfBytes = generateEnquetePdfBytes(prixList, enquete, enqueteur);
                String msg = "Résumé de l'enquête";

                String filename = "rapport_enquete"
                        // (m.getMarche() != null ? m.getMarche().getNomMarche() : "")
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

    public byte[] generateEnquetePdfBytes(List<PrixMarche> prixList, EnqueteCollecte enquete, Enqueteur enqueteur)
            throws DocumentException, IOException {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 54, 36); // Marges ajustées
        PdfWriter.getInstance(document, out);
        document.open();

        PrixMarche m = (prixList != null && !prixList.isEmpty()) ? prixList.get(0) : null;
        Marche marche = (m != null)
                ? marcheRepository.findById(m.getMarche().getIdMarche())
                        .orElseThrow(() -> new IllegalArgumentException("Non trouvé"))
                : null;
        // Commune commune = (m != null) ?
        // communeRepository.findById(enquete.getCommune().getIdCommune()).orElseThrow(()
        // -> new IllegalArgumentException("Non trouvé")) : null;
        Commune commune = (m != null) ? communeRepository.findById(m.getMarche().getCommune().getIdCommune())
                .orElseThrow(() -> new IllegalArgumentException("Non trouvé")) : null;

        // Styles
        BaseColor SIM_GREEN = new BaseColor(0, 128, 0);
        BaseColor LIGHT_GRAY = new BaseColor(245, 245, 245);
        Font mainTitleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, SIM_GREEN);
        Font subTitleFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.DARK_GRAY);
        Font labelFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);

        // ===== Logo =====
        try {
            Image logo = Image.getInstance("classpath:static/logo.jpeg");
            logo.scaleToFit(80, 80);
            logo.setAlignment(Image.ALIGN_CENTER);
            document.add(logo);
        } catch (Exception e) {
            System.err.println("Logo non trouvé : " + e.getMessage());
        }

        // ===== En-tête =====
        Paragraph title = new Paragraph("SYSTÈME D'INFORMATION SUR LES MARCHÉS (SIM TCHAD)", mainTitleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subTitle = new Paragraph("RAPPORT D'ENQUÊTE", subTitleFont);
        subTitle.setAlignment(Element.ALIGN_CENTER);
        subTitle.setSpacingAfter(20f);
        document.add(subTitle);

        // ===== Section Informations (Mise en forme en grille) =====
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(20f);

        addInfoCell(infoTable, "Numéro de fiche :", (enquete != null ? "FICHE-" + enquete.getNumFiche() : "N/A"),
                labelFont, valueFont);
        addInfoCell(infoTable, "Collecteur :", (enqueteur != null ? enqueteur.getNomEnqueteur() : "N/A"), labelFont,
                valueFont);
        addInfoCell(infoTable, "Point de collecte :", (marche != null ? marche.getNomMarche() : "N/A"), labelFont,
                valueFont);
        addInfoCell(infoTable, "Contact :", (enqueteur != null ? enqueteur.getWhatsApp() : "N/A"), labelFont,
                valueFont);
        addInfoCell(infoTable, "Localisation :",
                (commune != null ? commune.getNom() + " (" + commune.getDepartement().getProvince().getNom() + ")"
                        : "N/A"),
                labelFont, valueFont);
        addInfoCell(infoTable, "Date du collecte :", sdf.format(new Date()), labelFont, valueFont);

        document.add(infoTable);

        // ===== Titre Tableau =====
        Paragraph tableTitle = new Paragraph("DÉTAILS DES PRODUITS ET PRIX COLLECTÉS", labelFont);
        tableTitle.setSpacingAfter(10f);
        document.add(tableTitle);

        // ===== Tableau de données =====
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 3, 2, 2, 2, 2, 3, 2 }); // Largeurs relatives des colonnes

        // En-têtes
        Stream.of("Produit", "Etat du produit", "Prix (kg)", "Prix (UML)", "Date", "Commerçant", "Statut")
                .forEach(header -> {
                    PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                    cell.setBackgroundColor(SIM_GREEN);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(6);
                    cell.setBorderColor(BaseColor.WHITE);
                    table.addCell(cell);
                });

        // Données
        boolean alternate = false;
        for (PrixMarche prix : prixList) {
            BaseColor bgColor = alternate ? LIGHT_GRAY : BaseColor.WHITE;

            table.addCell(createStyledCell(prix.getProduit() != null ? prix.getProduit().getNomProduit() : "-",
                    cellFont, bgColor));
            table.addCell(createStyledCell(prix.getQualiteProduit(), cellFont, bgColor));
            table.addCell(createStyledCell(prix.getPrixUnite1() + " F", cellFont, bgColor));
            table.addCell(createStyledCell(prix.getPrixUnite2() + " / " + prix.getUniteMesure2(), cellFont, bgColor));
            table.addCell(createStyledCell(prix.getDateAjout() != null ? prix.getDateAjout().substring(0, 10) : "-",
                    cellFont, bgColor));
            table.addCell(createStyledCell(prix.getCommercant(), cellFont, bgColor));
            table.addCell(createStyledCell(prix.getStatut(), cellFont, bgColor));

            alternate = !alternate;
        }

        document.add(table);
        document.close();

        return out.toByteArray();
    }

    // Méthodes utilitaires pour garder le code propre
    private void addInfoCell(PdfPTable table, String label, String value, Font lFont, Font vFont) {
        PdfPCell cell = new PdfPCell();
        // cell.setBorder(Rectangle.NO_BORDER);
        Phrase p = new Phrase();
        p.add(new Chunk(label + " ", lFont));
        p.add(new Chunk(value, vFont));
        cell.addElement(p);
        cell.setPaddingBottom(8f);
        table.addCell(cell);
    }

    private PdfPCell createStyledCell(String text, Font font, BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "N/A", font));
        cell.setPadding(5);
        cell.setBackgroundColor(bgColor);
        cell.setBorderColor(new BaseColor(220, 220, 220));
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    public PrixMarche updatePrixMarche(PrixMarche prix, String codePrix, MultipartFile imageFile) throws Exception {

        PrixMarche prixx = pRepository.findByCodePrix(codePrix);

        // =========================
        // UPDATE CHAMPS
        // =========================
        prixx.setMarche(prix.getMarche());
        prixx.setNiveau(prix.getNiveau());
        prixx.setObservation(prix.getObservation());
        prixx.setOrigineProduit(prix.getOrigineProduit());
        prixx.setPrixUnite1(prix.getPrixUnite1());
        prixx.setPrixUnite2(prix.getPrixUnite2());
        prixx.setPrixUnite3(prix.getPrixUnite3());
        prixx.setPrixTransport(prix.getPrixTransport());
        prixx.setFournisseur(prix.getFournisseur());
        prixx.setClientPrincipal(prix.getClientPrincipal());
        prixx.setEtatRoute(prix.getEtatRoute());
        prixx.setVariete(prix.getVariete());
        prixx.setAge(prix.getAge());
        prixx.setProduit(prix.getProduit());
        prixx.setUniteMesure2(prix.getUniteMesure2());
        prixx.setUniteMesure3(prix.getUniteMesure3());
        prixx.setCommercant(prix.getCommercant());
        prixx.setStatut("En cours");
        prixx.setDateModif(codeGenerator.genereateDate());
        prixx.setLatitude(prix.getLatitude());
        prixx.setLongitude(prix.getLongitude());
        prixx.setUniteTransport(prix.getUniteTransport());
        prixx.setMoyenTransport(prix.getMoyenTransport());
        prixx.setQualiteProduit(prix.getQualiteProduit());

        // =========================
        // 🔥 UPDATE DONNEES SPECIFIQUES
        // =========================
        if (prix.getDonneesSpecifiques() != null) {

            List<DonneeSpecifiqueRequest> requests = prix.getDonneesSpecifiques()
                    .stream()
                    .map(d -> {
                        DonneeSpecifiqueRequest r = new DonneeSpecifiqueRequest();
                        r.setCaracteristiqueId(d.getCaracteristique().getId());
                        r.setValeur(d.getValeur());
                        return r;
                    })
                    .toList();

            donneeSpecifiqueService.updateAll(
                    prixx.getIdPrixMarche(),
                    requests);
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

                prixx.setImage(imageName);

                // Optionnel : supprimer le fichier temporaire après upload
                Files.deleteIfExists(imagePath);

            } catch (IOException e) {
                throw new Exception("Erreur lors du traitement du fichier image : " + e.getMessage(), e);
            }
        }
        // =========================
        // SAVE
        // =========================
        PrixMarche pr = pRepository.save(prixx);

        // =========================
        // IMAGE
        // =========================
        if (imageFile != null && !imageFile.isEmpty()) {
            String logoUrl = "https://api.sim-prix.net/api/prix-marches/"
                    + pr.getCodePrix()
                    + "/images";
            pr.setImageUrl(logoUrl);
            return pRepository.save(pr);
        }

        return pr;
    }

    public PrixMarche getById(String codePrix) {
        PrixMarche prix = pRepository.findByCodePrix(codePrix);
        return prix;
    }

    public List<PrixMarche> getAll() {
        List<PrixMarche> prix = pRepository.findAll();

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }
        return prix;
    }

    public List<Validation> searchProduit(String produit) {
        System.out.println("produit" + produit);
        if (produit != null && produit.length() >= 3) {
            return validationRepository.findDerniersPrixParProduit(produit);
        }
        return new ArrayList<>();
    }

    public List<Validation> searchCategorie(String categorie) {
        if (categorie != null) {
            return validationRepository.findDerniersPrixParCategorie(categorie);
        }
        return new ArrayList<>();
    }

    public List<Validation> searchMarche(String marche) {
        if (marche != null) {
            return validationRepository.findDerniersPrixParMarche(marche);
        }
        return new ArrayList<>();
    }

    public List<Validation> getDerniersPrixParMarcheEtProduit() {
        return validationRepository.findDerniersPrixParMarcheEtProduit();
    }

    public Page<Validation> getAllValidation(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Validation> validations = validationRepository.findAll(pageable);

        if (validations.isEmpty()) {
            throw new IllegalStateException("Aucune validation trouvée");
        }

        return validations;
    }
    // public List<Validation> getAllValidation() {
    // List<Validation> prix = validationRepository.findAll();

    // if (prix.isEmpty()) {
    // new IllegalStateException("Prix Marche non trouvé");
    // }

    // return prix;
    // }

    public ResponseEntity<String> enablePrix(String codePrix) throws Exception {
        Optional<PrixMarche> p = Optional.ofNullable(pRepository.findByCodePrix(codePrix));
        if (p.isPresent()) {
            p.get().setStatut("Valide");
            pRepository.save(p.get());
            return new ResponseEntity<>("Validé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>(" non trouvé avec l'ID " + codePrix, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<String> disablePrix(String codePrix) throws Exception {

        Optional<PrixMarche> p = Optional.ofNullable(pRepository.findByCodePrix(codePrix));

        if (p.isPresent()) {

            PrixMarche prix = p.get();
            EnqueteCollecte enq = prix.getEnqueteCollecte();
            // changer statut
            prix.setStatut("Non valide");
            pRepository.save(prix);

            Enqueteur enqueteur = prix.getEnqueteur();

            if (enqueteur != null) {

                String numero = enqueteur.getWhatsApp();
                String nomCollecteur = enqueteur.getNomEnqueteur();
                String dateSync = prix.getDateEnregistrement();

                String message = "Bonjour " + nomCollecteur + ",\n\n"
                        + "Les données ci joint, ont été rejetées par l'Adminstrateur.\n\n"
                        + "Collecteur : " + nomCollecteur + "\n"
                        + "Veuillez synchroniser votre application, pour faire les corrections.\n\n"
                        + "Merci pour votre collaboration.";

                // récupérer toutes les données de la même enquête
                List<PrixMarche> prixList = pRepository
                        .findByEnqueteCollecte_NumFiche(prix.getEnqueteCollecte().getNumFiche());

                // génération du PDF
                byte[] pdfBytes = generateEnquetePdfBytes(prixList, enq, enqueteur);

                // envoyer le PDF
                sendMessageToCollector(numero, pdfBytes, "rapport_enquete.pdf", message);
            }

            return new ResponseEntity<>("Prix désactivé et PDF envoyé", HttpStatus.OK);

        } else {
            return new ResponseEntity<>("Prix non trouvé avec le code " + codePrix, HttpStatus.BAD_REQUEST);
        }
    }

    public List<PrixMarche> getAllByIdMarche(String codeMarche) {
        Pageable pageable = PageRequest.of(0, 10);
        List<PrixMarche> prix = pRepository.findByMarche_CodeMarche(codeMarche, pageable);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMarche> getAllByIdMarcheByProduct(String codeMarche) {
        Pageable pageable = PageRequest.of(0, 20);
        List<PrixMarche> prix = pRepository.findLatestPricesByMarche(codeMarche, pageable);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    // public List<PrixMarche> getAllByIdMagasinByProduct(String codeMagasin) {
    // List<PrixMarche> prix = pRepository.findLatestPricesByMagasin(codeMagasin);

    // if (prix.isEmpty()) {
    // new IllegalStateException("Prix Marche non trouvé");
    // }

    // prix = prix
    // .stream()
    // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
    // .collect(Collectors.toList());

    // return prix;
    // }
    // public List<PrixMarche> getAllByIdMagasinByProduct(String codeMagasin) {
    // Pageable pageable = PageRequest.of(0, 10);
    // List<PrixMarche> prix =
    // pRepository.findLatestPricesByMagasin(codeMagasin,pageable);

    // if (prix.isEmpty()) {
    // new IllegalStateException("Prix Marche non trouvé");
    // }

    // // prix = prix
    // // .stream()
    // // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
    // // .collect(Collectors.toList());

    // return prix;
    // }

    public List<PrixMarche> getLatestPriceCategorie(String codeCategorie) {
        Pageable pageable = PageRequest.of(0, 10);
        List<PrixMarche> prix = pRepository.findLatestPricesByCategorie(codeCategorie, pageable);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());

        return prix;
    }

    public List<PrixMarche> getLatestPriceProduct(String codeProduit) {
        Pageable pageable = PageRequest.of(0, 15);
        List<PrixMarche> prix = pRepository.findLatestPricesByProduit(codeProduit, pageable);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());

        return prix;
    }

    public List<PrixMarche> getAllByIdProduit(String codeProduit, Pageable p) {
        List<PrixMarche> prix = pRepository.findByProduit_CodeProduit(codeProduit, p);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMarche> getAllByCommune(String nom) {
        List<PrixMarche> prix = pRepository.findByEnqueteCollecte_Commune_Nom(nom);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMarche> getAllByRegion(String nom) {
        List<PrixMarche> prix = pRepository.findByEnqueteCollecte_Commune_Departement_Province_Nom(nom);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMarche> getAllByIdEnquete(Long idEnquete) {
        List<PrixMarche> prix = pRepository.findByEnqueteCollecte_IdEnquete(idEnquete);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMarche> getAllByNumFiche(String numFiche) {
        List<PrixMarche> prix = pRepository.findByEnqueteCollecte_NumFiche(numFiche);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public ResponseEntity<String> enableAll(String numFiche) {
        List<PrixMarche> prix = pRepository.findByEnqueteCollecte_NumFiche(numFiche);

        if (prix.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Prix Marche non trouvé");
        }

        prix.forEach(p -> p.setStatut("Valide"));
        pRepository.saveAll(prix);

        long sendStartTime = System.currentTimeMillis();
        System.out.println("Envoi des messages après la validation...");

        // Envoi au groupe WhatsApp
        try {
            sendMessageToGroup(prix);
            System.out.println("Message envoyé au groupe.");
        } catch (Exception e) {
            System.err.println("Échec de l'envoi au groupe : " + e.getMessage());
        }

        try {
            sendMessageToAdmin(prix);
            System.out.println("Temps d'envoi du message : " + (System.currentTimeMillis() - sendStartTime) + " ms");
        } catch (Exception e) {
            System.err.println("Échec de l'envoi du message : " + e.getMessage());
        }

        long sendEndTime = System.currentTimeMillis();
        System.out.println("Temps total d'envoi : " + (sendEndTime - sendStartTime) + " ms");

        // Add validation prix
        try {
            addValidation(prix);
            System.out.println("Données ajouter.");
        } catch (Exception e) {
            System.err.println("Échec de l'ajout : " + e.getMessage());
        }

        return ResponseEntity.ok("Validé avec succès");
    }

    // @Async
    // public ResponseEntity<String> sendMessageToSMS(List<PrixMarche> prixList)
    // throws Exception {

    // System.out.println("Début de l'envoi asynchrone...");

    // if (prixList == null || prixList.isEmpty()) {
    // return ResponseEntity
    // .status(HttpStatus.BAD_REQUEST)
    // .body("Liste des prix vide");
    // }

    // try {
    // /*
    // * =========================
    // * 1. Récupération du contexte
    // * =========================
    // */
    // Optional<PrixMarche> premierOpt = prixList.stream()
    // .filter(p -> p.getProduit() != null &&
    // p.getMarche() != null &&
    // p.getPrixUnite1() > 0)
    // .findFirst();

    // if (premierOpt.isEmpty()) {
    // return ResponseEntity
    // .status(HttpStatus.BAD_REQUEST)
    // .body("Aucun prix valide trouvé");
    // }

    // PrixMarche p = premierOpt.get();

    // String region = p.getMarche()
    // .getCommune()

    // .getDepartement()
    // .getProvince()
    // .getNom();

    // String nomMarche = p.getMarche().getNomMarche();
    // String dateEnquete = p.getEnqueteCollecte().getDateEnquete().toString();

    // /*
    // * =========================
    // * 2. Regroupement des prix (kg) par produit
    // * =========================
    // */
    // Map<String, List<Double>> prixParProduit = new HashMap<>();

    // for (PrixMarche pm : prixList) {
    // if (pm.getProduit() == null)
    // continue;
    // if (pm.getPrixUnite1() <= 0)
    // continue;

    // String nomProduit = pm.getProduit().getNomProduit();

    // prixParProduit
    // .computeIfAbsent(nomProduit, k -> new ArrayList<>())
    // .add(pm.getPrixUnite1());
    // }

    // if (prixParProduit.isEmpty()) {
    // return ResponseEntity
    // .status(HttpStatus.BAD_REQUEST)
    // .body("Aucun prix valide par produit");
    // }

    // /*
    // * =========================
    // * 3. Construction du SMS (FORMAT DEMANDÉ)
    // * =========================
    // */
    // StringBuilder messageBuilder = new StringBuilder();
    // messageBuilder.append("Marché ")
    // .append(nomMarche)
    // .append(" le ")
    // .append(dateEnquete)
    // .append(" (au kg)\n")
    // .append("---\n");

    // List<String> lignesProduits = new ArrayList<>();

    // for (Map.Entry<String, List<Integer>> entry : prixParProduit.entrySet()) {
    // double mediane = calculerMediane(entry.getValue());

    // lignesProduits.add(
    // entry.getKey() + " : " + String.format("%.0f", mediane) + " F");
    // }

    // // Séparateur " / " entre produits
    // messageBuilder.append(String.join(" / ", lignesProduits));

    // String messageFinal = messageBuilder.toString();

    // /*
    // * =========================
    // * 4. Découpage SMS (160 caractères)
    // * =========================
    // */
    // List<String> messages = decouperMessage(messageFinal, 160);

    // /*
    // * =========================
    // * 5. Récupération des numéros
    // * =========================
    // */
    // List<String> numeros = correspondantRepository
    // .findDistinctPhoneNumbersByRegion(region)
    // .stream()
    // .filter(tel -> tel != null && !tel.trim().isEmpty())
    // .toList();

    // if (numeros.isEmpty()) {
    // return ResponseEntity
    // .status(HttpStatus.NOT_FOUND)
    // .body("Aucun numéro trouvé pour la région : " + region);
    // }

    // /*
    // * =========================
    // * 6. Envoi des SMS
    // * =========================
    // */
    // for (String msg : messages) {
    // System.out.println("Envoi SMS (" + msg.length() + " caractères) : " + msg);
    // // orangesms.sendSimpleSms(
    // // "Evolution des prix marché",
    // // "Simro",
    // // msg,
    // // numeros);
    // }

    // return ResponseEntity.ok(
    // "Envoi SMS lancé pour la région " + region +
    // " (" + messages.size() + " SMS)");

    // } catch (Exception e) {
    // throw new Exception("Erreur d'envoi SMS (async) : " + e.getMessage(), e);
    // }
    // }

    private double calculerMediane(List<Integer> valeurs) {
        if (valeurs == null || valeurs.isEmpty())
            return 0;

        Collections.sort(valeurs);

        int size = valeurs.size();
        if (size % 2 == 1) {
            return valeurs.get(size / 2);
        } else {
            return (valeurs.get(size / 2 - 1) + valeurs.get(size / 2)) / 2.0;
        }
    }

    private List<String> decouperMessage(String message, int tailleMax) {
        List<String> parts = new ArrayList<>();
        int index = 0;

        while (index < message.length()) {
            parts.add(
                    message.substring(
                            index,
                            Math.min(index + tailleMax, message.length())));
            index += tailleMax;
        }

        return parts;
    }

    @Async
    public ResponseEntity<String> addValidation(List<PrixMarche> prixList) throws Exception {
        System.out.println("Début de l'ajout...");

        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des prix vide", HttpStatus.BAD_REQUEST);
        }

        try {
            for (PrixMarche prix : prixList) {
                Validation validation = new Validation();

                validation.setDateValidation(codeGenerator.genereateDate());
                validation.setNumFiche(
                        prix.getEnqueteCollecte() != null ? prix.getEnqueteCollecte().getNumFiche() : null);
                validation.setProvince(
                        prix.getEnqueteCollecte() != null
                                ? prix.getEnqueteCollecte().getCommune().getDepartement()
                                        .getProvince().getNom()
                                : null);
                validation.setDepartement(
                        prix.getEnqueteCollecte() != null
                                ? prix.getEnqueteCollecte().getCommune().getDepartement().getNom()
                                : null);

                validation.setCommune(
                        prix.getEnqueteCollecte() != null ? prix.getEnqueteCollecte().getCommune().getNom() : null);
                validation.setLocalite(
                        prix.getEnqueteCollecte() != null ? prix.getEnqueteCollecte().getMarche().getLocalite() : null);
                validation.setMarche(
                        prix.getMarche() != null ? prix.getMarche().getNomMarche() : null);
                validation.setCategorie(
                        prix.getProduit() != null ? prix.getProduit().getCategorieProduit().getFiliere().getLibelle()
                                : null);

                validation.setCodeProduit(
                        prix.getProduit() != null ? prix.getProduit().getCodeProduit() : null);

                validation.setIdProduit(
                        prix.getProduit() != null ? prix.getProduit().getIdProduit() : null);
                validation.setUniteLocal(prix.getUniteMesure2() != null ? prix.getUniteMesure2() : null);
                validation.setUniteEquivalence(prix.getUniteMesure1() != null ? prix.getUniteMesure1() : null);
                validation.setSousCategorie(
                        prix.getProduit() != null ? prix.getProduit().getCategorieProduit().getLibelle() : null);
                validation.setProduit(
                        prix.getProduit() != null ? prix.getProduit().getNomProduit() : null);
                validation.setQualiteProduit(
                        prix.getQualiteProduit() != null ? prix.getQualiteProduit() : null);
                validation.setPhoto(prix.getProduit().getImage());
                validation.setDateCollecte(
                        prix.getEnqueteCollecte() != null ? prix.getEnqueteCollecte().getDateEnquete() : null);
                validation.setDateEnregistrement(prix.getDateEnregistrement());
                validation.setPrix(String.valueOf(prix.getPrixUnite1()));
                validation.setVariete(
                        prix.getVariete() != null ? prix.getVariete() : null);
                validation.setNiveauApprovisionnement(
                        prix.getNiveau() != null ? prix.getNiveau().getLibelle() : null);
                validation.setEnqueteur(
                        prix.getEnqueteur() != null ? prix.getEnqueteur().getNomEnqueteur() : null);
                validation.setCodeEnqueteur(
                        prix.getEnqueteur() != null ? prix.getEnqueteur().getCodeEnqueteur() : null);
                validation.setNumeroEnqueteur(
                        prix.getEnqueteur() != null ? prix.getEnqueteur().getTelephone() : null);
                validation.setSuperviseur(
                        prix.getEnqueteur() != null ? prix.getEnqueteur().getPersonnel().getNomPersonnel() : null);
                validation.setNumeroSuperviseur(
                        prix.getEnqueteur() != null ? prix.getEnqueteur().getPersonnel().getTelephone() : null);

                validationRepository.save(validation);
            }

            return ResponseEntity.ok("Validation ajoutée avec succès.");
        } catch (Exception e) {
            throw new Exception("Erreur d'envoi (async) : " + e.getMessage());
        }
    }

    @Async
    public ResponseEntity<String> sendMessageToCollector(String numero, byte[] pdfBytes, String filename, String msg)
            throws Exception {

        System.out.println("Début de l'envoi du PDF asynchrone...");

        try {

            send.sendFile(numero, pdfBytes, filename, msg);

            return ResponseEntity.ok("Le PDF a été envoyé avec succès au collecteur.");

        } catch (Exception e) {
            throw new Exception("Erreur d'envoi du PDF : " + e.getMessage());
        }
    }

    @Async
    public ResponseEntity<String> sendMessageToGroup(List<PrixMarche> prixList) throws Exception {
        System.out.println("Début de l'envoi asynchrone...");

        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des prix vide", HttpStatus.BAD_REQUEST);
        }

        PrixMarche m = prixList.get(0);
        EnqueteCollecte enquete = m.getEnqueteCollecte();
        Enqueteur enqueteur = enquete.getEnqueteur();

        try {
            byte[] pdfBytes = generateEnquetePdfBytes(prixList, enquete, enqueteur);
            String msg = "Résumé de l'enquête";

            String filename = "enquete_" +
                    (m.getMarche() != null ? m.getMarche().getNomMarche() : "")
                    + ".pdf";

            List<String> groupIds = getAllGroupIds();

            if (groupIds.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Aucun groupe trouvé.");
            }

            for (String groupId : groupIds) {
                // envoie message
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

    public ResponseEntity<String> disableAll(String numFiche) {
        List<PrixMarche> prix = pRepository.findByEnqueteCollecte_NumFiche(numFiche);

        if (prix.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Prix Marche non trouvé");
        }

        prix.forEach(p -> p.setStatut("Non valide"));
        pRepository.saveAll(prix);

        return ResponseEntity.ok("Validé avec succès");
    }

    public List<PrixMarche> getAllByTrue() {
        List<PrixMarche> prix = pRepository.findByStatut("Valide");

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());

        return prix;
    }

    public List<PrixMarche> getAllByFalse() {
        List<PrixMarche> prix = pRepository.findByStatutIn(List.of("Non valide", "En cours"));

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public List<PrixMarche> getAllByEnqueteurAndStatutFalse(String codeEnqueteur) {
        List<PrixMarche> prix = pRepository.findByEnqueteur_CodeEnqueteurAndStatut(codeEnqueteur, "Non valide");

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvee");
        }

        return prix;
    }

    public List<PrixMarche> getAllByIdEnqueteurAndMarcheTrue(String code, String codeMarche) {
        List<PrixMarche> prix = pRepository.findByEnqueteur_CodeEnqueteurAndMarche_CodeMarcheAndStatut(code, codeMarche,
                "Valide");

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());

        return prix;
    }

    public List<PrixMarche> getAllByIdEnqueteurAndMarcheFalse(String code, String codeMarche) {
        List<PrixMarche> prix = pRepository.findByEnqueteur_CodeEnqueteurAndMarche_CodeMarcheAndStatut(code, codeMarche,
                "Non valide");

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        // prix = prix
        // .stream()
        // .sorted((s1, s2) -> s2.getDateAjout().compareTo(s1.getDateAjout()))
        // .collect(Collectors.toList());

        return prix;
    }

    public Page<PrixMarche> getMarcheByCritere(String marche, Double prixUnite1, Integer prixUnite2,
            Pageable pageable) {
        Page<PrixMarche> m = pRepository.findByPrixByCritere(marche, prixUnite1, prixUnite2, pageable);

        if (m.isEmpty()) {
            new IllegalStateException("Aucun prix marche trouvee avec ces criteres");
        }

        return m;
    }

    // public Page<PrixMarche> getPrixByCritere(String categorie,String
    // marche,Integer prixUnite1, Integer prixUnite2, Pageable pageable) {
    // Page<PrixMarche> m = pRepository.findByPrixByCritere(categorie,marche,
    // prixUnite1, prixUnite2,pageable);

    // if(m.isEmpty()){
    // throw new EntityNotFoundException("Aucun prix marche trouvee avec ces
    // criteres");
    // }

    // return m;
    // }

    public String deleteByIdprix(String code) {
        PrixMarche n = pRepository.findByCodePrix(code);
        if (n == null) {
            new IllegalStateException("Aucun donnée trouvée");
        }
        pRepository.delete(n);
        return "Supprimé avec succèss";
    }
}
