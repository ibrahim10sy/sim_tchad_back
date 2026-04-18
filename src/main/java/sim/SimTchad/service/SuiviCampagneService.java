package sim.SimTchad.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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

import java.util.*;
import java.io.*;
import java.util.stream.Stream;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.Commune;
import sim.SimTchad.model.EnqueteCampagne;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Personnel;
import sim.SimTchad.model.Produit;
import sim.SimTchad.model.SuiviCampagne;
import sim.SimTchad.model.SuiviFlux;
import sim.SimTchad.repository.SuiviCampagneRepository;

@Service
public class SuiviCampagneService {

    @Autowired
    SuiviCampagneRepository vRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    SendMessage send;

    public SuiviCampagne createSuiviCampagne(SuiviCampagne b) {

        if (b.getCodeSuiviCampagne() != null) {
            SuiviCampagne a = vRepository.findByCodeSuiviCampagne(b.getCodeSuiviCampagne());

            if (a != null) {
                new IllegalStateException("Existe déjà avec le même code");
            }
        }

          Long currentMaxId = vRepository.findMaxIdSuiviCampagne();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);

         long newId = idGenerator.getAndIncrement();
            int random = new Random().nextInt(9000) + 1000;
            String code = "Col_" + random + "_" + newId;
        
        b.setCodeSuiviCampagne(code);
        b.setDateAjout(codeGenerator.genereateDate());
        return vRepository.save(b);
    }
    public List<SuiviCampagne> createSuiviCampagneList(List<SuiviCampagne> b) {

        List<SuiviCampagne> savedList = new ArrayList<>();

          Long currentMaxId = vRepository.findMaxIdSuiviCampagne();
        AtomicLong idGenerator = new AtomicLong((currentMaxId != null) ? currentMaxId + 1 : 1L);
         for (SuiviCampagne a : b) {
            System.out.println("Boucle");

            long newId = idGenerator.getAndIncrement();
            int random = new Random().nextInt(9000) + 1000;
            String code = "Col_" + random + "_" + newId;

             a.setCodeSuiviCampagne(code);
             a.setDateAjout(codeGenerator.genereateDate());

            System.out.println("Ajout");
            SuiviCampagne saveSuivi = vRepository.save(a);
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

     public ResponseEntity<String> sendMessageToAdmin(List<SuiviCampagne> prixList) throws Exception {
        System.out.println("Debut.....");

        if (prixList == null || prixList.isEmpty()) {
            return new ResponseEntity<>("Liste des Suivis vide", HttpStatus.BAD_REQUEST);
        }

        SuiviCampagne m = prixList.get(0);
        EnqueteCampagne enquete = m.getEnqueteCampagne();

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
                String filename = "enquete_" + "FICHE-"+enquete.getNumFiche() + ".pdf";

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

    public byte[] generateEnquetePdfBytes(List<SuiviCampagne> prixList, EnqueteCampagne enquete) throws DocumentException, IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        SuiviCampagne m = prixList.get(0);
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
       PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

    Stream.of("Produit(s)", "Superficie (Ha)", "Quantité","Unite", "Statut", "Date Semence", "Date Ajout")
      .forEach(header -> {
          PdfPCell cell = new PdfPCell(new Phrase(header));
          cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
          cell.setHorizontalAlignment(Element.ALIGN_CENTER);
          table.addCell(cell);
      });

        for (SuiviCampagne suivi : prixList) {
            // Concaténer les noms des produits si plusieurs
            

            table.addCell(String.valueOf(suivi.getProduit().getNomProduit()));
            table.addCell(String.valueOf(suivi.getSuperficieHa()));
            table.addCell(String.valueOf(suivi.getQuantiteProduit()));
            table.addCell(String.valueOf(suivi.getUniteMesure()));
            table.addCell(String.valueOf(suivi.getStatut()));
            table.addCell(String.valueOf(suivi.getDateSemi() != null ? suivi.getDateSemi() : "N/A"));
            table.addCell(String.valueOf(suivi.getDateAjout() != null ? suivi.getDateAjout() : "N/A"));
        }
        document.add(table);


        document.add(table);
        document.close();

        return out.toByteArray();
    }

    public SuiviCampagne updateSuiviCampagne(SuiviCampagne b, String code) {
        SuiviCampagne var = vRepository.findByCodeSuiviCampagne(code);

        var.setBassinProduction(b.getBassinProduction());
        var.setDateSemi(b.getDateSemi());
        var.setSuperficieHa(b.getSuperficieHa());
        var.setProduit(b.getProduit());
        var.setVariete(b.getVariete());
        var.setCommentaire(b.getCommentaire());
        var.setCampagne(b.getCampagne());
        var.setActeur(b.getActeur());
        var.setVariete(b.getVariete());
        var.setUniteMesure(b.getUniteMesure());
        var.setQuantiteProduit(b.getQuantiteProduit());
        var.setDateModif(codeGenerator.genereateDate());
        var.setLatitude(b.getLatitude());
        var.setLongitude(b.getLongitude());
        var.setCommune(b.getCommune());
        var.setStatut("En cours");

        return vRepository.save(var);
    }

    public SuiviCampagne getById(String codeSuiviCampagne) {
        SuiviCampagne SuiviCampagne = vRepository.findByCodeSuiviCampagne(codeSuiviCampagne);
        if (SuiviCampagne == null) {
            new IllegalStateException("Non trouvé");
        }
        return SuiviCampagne;
    }

    public List<SuiviCampagne> getAllByNumFiche(String numFiche) {
        List<SuiviCampagne> prix = vRepository.findByEnqueteCampagne_NumFiche(numFiche);

        if (prix.isEmpty()) {
            new IllegalStateException("Prix Marche non trouvé");
        }

        return prix;
    }


     public List<SuiviCampagne> getAllByEnqueteurAndStatutFalse(String codeEnqueteur) {
        List<SuiviCampagne> a = vRepository.findByEnqueteur_CodeEnqueteurAndStatut(codeEnqueteur, "Non valide");

        if (a.isEmpty()) {
            new IllegalStateException("Suivi Campagne non trouvee");
        }

        return a;
    }

    public ResponseEntity<String> enableSuiviCampagne(String codeSuiviCampagne) throws Exception {
        Optional<SuiviCampagne> e = Optional.ofNullable(vRepository.findByCodeSuiviCampagne(codeSuiviCampagne));

        if (e.isPresent()) {
            e.get().setStatut("Valide");
            vRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeSuiviCampagne, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<String> disableSuiviCampagne(String codeSuiviCampagne) throws Exception {
        Optional<SuiviCampagne> e = Optional.ofNullable(vRepository.findByCodeSuiviCampagne(codeSuiviCampagne));

        if (e.isPresent()) {
            e.get().setStatut("Non valide");
            vRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeSuiviCampagne, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<String> enableAll(String numFiche) {
        List<SuiviCampagne> s = vRepository.findByEnqueteCampagne_NumFiche(numFiche);

        if (s.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Suivi Campagne non trouvé");
        }

        s.forEach(p -> p.setStatut("Valide"));
        vRepository.saveAll(s);

        return ResponseEntity.ok("Validé avec succès");
    }

    public ResponseEntity<String> disableAll(String numFiche) {
        List<SuiviCampagne> s = vRepository.findByEnqueteCampagne_NumFiche(numFiche);

        if (s.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Suivi Campagne non trouvé");
        }

        s.forEach(p -> p.setStatut("Non valide"));
        vRepository.saveAll(s);

        return ResponseEntity.ok("Désactivé avec succès");
    }

    public List<SuiviCampagne> getAllSuiviCampagnes() {
        List<SuiviCampagne> SuiviCampagneList = vRepository.findAll();

        if (SuiviCampagneList.isEmpty()) {
            throw new ResourceNotFoundException("Liste vide");
        }

        return SuiviCampagneList;
    }

    public String deleteSuiviCampagne(String codeSuiviCampagne) {
        SuiviCampagne SuiviCampagne = vRepository.findByCodeSuiviCampagne(codeSuiviCampagne);
        vRepository.delete(SuiviCampagne);
        return "Supprimé avec success";
    }
}
