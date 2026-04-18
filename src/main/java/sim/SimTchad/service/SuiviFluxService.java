package sim.SimTchad.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
 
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

import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.Commune;
import sim.SimTchad.model.EnqueteSuivi;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.model.PrixMagasin;
import sim.SimTchad.model.SuiviFlux;
import sim.SimTchad.repository.EnqueteSuiviRepo;
import sim.SimTchad.repository.EnqueteurRepository;
import sim.SimTchad.repository.SuiviFluxRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.io.*;
import java.util.stream.Stream;

@Service
public class SuiviFluxService {

    @Autowired
    SuiviFluxRepository aRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    SendMessage send;
    @Autowired
    FileUploade fileUpload;
    @Autowired
    EnqueteSuiviRepo EnqueteSuiviRepo;
    @Autowired
    EnqueteurRepository enqueteurRepository;
    @Autowired
    EnqueteSuiviRepo mRepository;

    public SuiviFlux createSuivi(SuiviFlux b) {

        if (b.getCodeSuivi() != null) {
            SuiviFlux a = aRepository.findByCodeSuivi(b.getCodeSuivi());

            if (a != null) {
                new IllegalStateException("Existe déjà avec le même code");
            }
        }

        Long currentMaxId = aRepository.findMaxIdSuivi();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);

        long newId = idGenerator.getAndIncrement();
        int random = new Random().nextInt(9000) + 1000;
        String code = "Col_" + random + "_" + newId;

        b.setCodeSuivi(code);
        b.setDateAjout(codeGenerator.genereateDate());
        return aRepository.save(b);
    }

    public List<SuiviFlux> createSuiviList(List<SuiviFlux> b) {

        List<SuiviFlux> savedList = new ArrayList<>();
        
        if (b == null || b.isEmpty()) {
        return savedList;
        }


         try {
        SuiviFlux m = b.get(0);

        EnqueteSuivi enquete = mRepository
                .findByNumFiche(m.getEnqueteSuivi().getNumFiche());

        if (enquete == null) {
            throw new RuntimeException("EnqueteSuivi introuvable");
        }

        // Mise à jour des champs souhaités
        enquete.setCommune(m.getCommune());

        mRepository.save(enquete);

    } catch (Exception e) {
        e.printStackTrace();
    }

        Long currentMaxId = aRepository.findMaxIdSuivi();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);
        for (SuiviFlux a : b) {
            System.out.println("Boucle");

            long newId = idGenerator.getAndIncrement();
            int random = new Random().nextInt(9000) + 1000;
            String code = "Col_" + random + "_" + newId;

            a.setCodeSuivi(code);
            a.setDateAjout(codeGenerator.genereateDate());

            System.out.println("Ajout");

            SuiviFlux saveSuivi = aRepository.save(a);
            savedList.add(saveSuivi);
        }

        try {
            long sendStartTime = System.currentTimeMillis();
            System.out.println("Envoi du message après ajout...");
            sendMessageToAdmin(savedList);
            long sendEndTime = System.currentTimeMillis();
            System.out.println("Temps d'envoi du message : " + (sendEndTime - sendStartTime) + " ms");
        } catch (Exception e) {
            System.err.println("Échec de l'envoi du message : " + e.getMessage());
        }
        return savedList;
    }

    public ResponseEntity<String> sendMessageToAdmin(List<SuiviFlux> prixList) throws Exception {
        System.out.println("Debut.....");

        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des Suivis vide", HttpStatus.BAD_REQUEST);
        }

        SuiviFlux m = prixList.get(0);
        EnqueteSuivi enquete = m.getEnqueteSuivi();
        // EnqueteSuivi enquete = EnqueteSuiviRepo.findByNumFiche(m.getEnqueteSuivi().getNumFiche());
        Enqueteur enqueteur = m.getEnqueteur();
        Personnel per = enqueteur.getPersonnel();

        Set<String> numeros = new HashSet<>();

        if (enqueteur != null && enqueteur.getWhatsApp() != null) {
            numeros.add(enqueteur.getWhatsApp());
        }
        if (per != null && per.getWhatsApp() != null) {
            numeros.add(per.getWhatsApp());
        }

        if (!numeros.isEmpty()) {
            try {
                byte[] pdfBytes = generateEnquetePdfBytes(prixList, enquete);
                String msg = "Résumé de l'enquête : " + "FICHE-"+enquete.getNumFiche();
                String filename = "enquete_" + enquete.getNumFiche() + ".pdf";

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

    public byte[] generateEnquetePdfBytes(List<SuiviFlux> prixList, EnqueteSuivi enquete) throws DocumentException, IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();
          SuiviFlux m = prixList.get(0);
          Commune com = m.getCommune();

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
        Paragraph title = new Paragraph("Système d'information sur les Marchés du Riz et de l'oignon au Cameroun", new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD));
        document.add(title);
        document.add(new Paragraph(" "));

        Paragraph titre = new Paragraph("Résumé de l'Enquête", new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD));
        titre.setAlignment(Element.ALIGN_CENTER);
        document.add(titre);
        document.add(new Paragraph(" ")); // ligne vide

        document.add(new Paragraph("Numéro de fiche : " + "FICHE-"+enquete.getNumFiche()));
        document.add(new Paragraph("Point de collecte : " + com.getNom()));
        document.add(new Paragraph(" ")); // ligne vide

        document.add(new Paragraph("Produits et Prix Collectés :", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        document.add(new Paragraph(" ")); // ligne vide

        // Création du tableau
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

        Stream.of("Produit", "Flux entrant (T)", "Flux sortant (T)",
                "Disponibilite", "Difficulte", "Date collecte")
                .forEach(header -> {
                    PdfPCell cell = new PdfPCell(new Phrase(header));
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(cell);
                });

        for (SuiviFlux prix : prixList) {
            table.addCell(prix.getProduit().getNomProduit());
            table.addCell(String.valueOf(prix.getFluxEntrantTonne()));
            table.addCell(String.valueOf(prix.getFluxSortantTonne()));
            table.addCell(String.valueOf(prix.getDisponibilite()));
            table.addCell(String.valueOf(prix.getDifficulte()));
            table.addCell(String.valueOf(prix.getDateCollecte()));
        }

        document.add(table);
        document.close();

        return out.toByteArray();
    }

    public SuiviFlux updateSuivi(SuiviFlux b, String codeSuivi) {
        SuiviFlux var = aRepository.findByCodeSuivi(codeSuivi);

        var.setObservation(b.getObservation());
        var.setFluxEntrantTonne(b.getFluxEntrantTonne());
        var.setFluxSortantTonne(b.getFluxSortantTonne());
        var.setDisponibilite(b.getDisponibilite());
        var.setDifficulte(b.getDifficulte());
        var.setDateCollecte(b.getDateCollecte());
        var.setProduit(b.getProduit());
        var.setNiveau(b.getNiveau());
        var.setLatitude(b.getLatitude());
        var.setUniteMesure(b.getUniteMesure());
        var.setLongitude(b.getLongitude());
        var.setCommune(b.getCommune());
        var.setStatut("En cours");
        var.setDateModif(codeGenerator.genereateDate());

        return aRepository.save(var);
    }

    public SuiviFlux getById(String codeSuivi) {
        SuiviFlux s = aRepository.findByCodeSuivi(codeSuivi);

        if (s == null) {
            new IllegalStateException("Suivi non trouvé");
        }
        return s;
    }

    public List<SuiviFlux> getAllByEnqueteurAndStatutFalse(String codeEnqueteur) {
        List<SuiviFlux> a = aRepository.findByEnqueteur_CodeEnqueteurAndStatut(codeEnqueteur, "Non valide");

        if (a.isEmpty()) {
            new IllegalStateException("Suivi flux non trouvee");
        }

        return a;
    }

    public ResponseEntity<String> enableSuivi(String codeSuivi) throws Exception {
        Optional<SuiviFlux> e = Optional.ofNullable(aRepository.findByCodeSuivi(codeSuivi));

        if (e.isPresent()) {
            e.get().setStatut("Valide");
            aRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeSuivi, HttpStatus.BAD_REQUEST);
        }

    }

    public List<SuiviFlux> getAllByNumFiche(String numFiche) {
        List<SuiviFlux> prix = aRepository.findByEnqueteSuivi_NumFiche(numFiche);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }

    public ResponseEntity<String> disableSuivi(String codeSuivi) throws Exception {
        Optional<SuiviFlux> e = Optional.ofNullable(aRepository.findByCodeSuivi(codeSuivi));

        if (e.isPresent()) {
            e.get().setStatut("Non valide");
            aRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeSuivi, HttpStatus.BAD_REQUEST);
        }

    }

    public List<SuiviFlux> getAllSuivi() {
        List<SuiviFlux> sList = aRepository.findAll();

        if (sList.isEmpty()) {
            throw new ResourceNotFoundException("Liste vide");
        }

        return sList;
    }

   public ResponseEntity<String> enableAll(String numFiche) {

    if (numFiche == null || numFiche.trim().isEmpty()) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Le numéro de fiche est requis");
    }

    List<SuiviFlux> s = aRepository.findByEnqueteSuivi_NumFiche(numFiche);

    if (s == null || s.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Aucun suivi trouvé pour ce numéro de fiche");
    }

    boolean numFicheCorrect = s.stream().allMatch(p ->
        p.getEnqueteSuivi() != null &&
        numFiche.equals(p.getEnqueteSuivi().getNumFiche())
    );

    if (!numFicheCorrect) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Numéro de fiche incorrect");
    }


    s.forEach(p -> p.setStatut("Valide"));
    aRepository.saveAll(s);

    return ResponseEntity.ok("Validé avec succès");
}


    public ResponseEntity<String> disableAll(String numFiche) {
        // Vérifie que le paramètre n'est pas vide ou nul
        if (numFiche == null || numFiche.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Le numéro de fiche est requis");
        }

        List<SuiviFlux> s = aRepository.findByEnqueteSuivi_NumFiche(numFiche);

        // Vérifie si la liste est vide ou contient des objets sans EnqueteSuivi associé
        if (s == null || s.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Aucun suivi trouvé pour ce numéro de fiche");
        }

        boolean numFicheTrouve = s.stream().allMatch(p -> 
            p.getEnqueteSuivi() != null && numFiche.equals(p.getEnqueteSuivi().getNumFiche())
        );

        if (!numFicheTrouve) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Numéro de fiche incorrect");
        }

        s.forEach(p -> p.setStatut("Non valide"));
        aRepository.saveAll(s);

        return ResponseEntity.ok("Désactivé avec succès");
    }

    public String deleteSuivi(String codeSuivi) {
        SuiviFlux s = aRepository.findByCodeSuivi(codeSuivi);
        aRepository.delete(s);
        return "Supprimé avec success";
    }
}
