package sim.SimTchad.service;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.EnqueteCampagne;
import sim.SimTchad.model.EnqueteCampagneDTO;
import sim.SimTchad.model.Produit;
import sim.SimTchad.model.SuiviCampagneDTO;
import sim.SimTchad.repository.EnqueteCampagneRepo;

@Service
public class EnqueteCampagneService {
    
    @Autowired
    EnqueteCampagneRepo mRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public EnqueteCampagne createEnqueteCampagne(EnqueteCampagne e) {
        e.setDateEnregistrement(codeGenerator.genereateDate());
        Long newId = mRepository.findMaxIdEnquete() + 1;
        e.setIdEnquete(newId);
        return mRepository.save(e);
    }

    public EnqueteCampagne updateEnqueteCampagne(EnqueteCampagne e, String id) {

        EnqueteCampagne r = mRepository.findByNumFiche(id);
        r.setEnqueteur(e.getEnqueteur());
        r.setDateEnquete(e.getDateEnquete());
        r.setCommune(e.getCommune());
        r.setDateModif(codeGenerator.genereateDate());
        return mRepository.save(r);
    }

    public List<EnqueteCampagneDTO> getAllFicheWithPrix() {
        List<EnqueteCampagne> enquetes = mRepository.findAllWithSuivi();

        return enquetes.stream().map(enquete -> {
            EnqueteCampagneDTO dto = new EnqueteCampagneDTO();
            dto.setIdEnquete(enquete.getIdEnquete() != null ? enquete.getIdEnquete() : null );
            dto.setNumFiche(enquete.getNumFiche() != null ? enquete.getNumFiche() : null );
            dto.setDateEnquete(enquete.getDateEnquete() != null ? enquete.getDateEnquete() : null );
            dto.setDateEnregistrement(enquete.getDateEnregistrement() != null ? enquete.getDateEnregistrement() : null);

            dto.setCommune(
                enquete.getCommune() != null ? enquete.getCommune().getNom() : null
            );

            dto.setEnqueteur(
                enquete.getEnqueteur() != null ? enquete.getEnqueteur().getNomEnqueteur() : null
            );

            dto.setSuperviseur(
                (enquete.getEnqueteur() != null && enquete.getEnqueteur().getPersonnel() != null)
                    ? enquete.getEnqueteur().getPersonnel().getNomPersonnel()
                    : null
            );
            dto.setContactEnqueteur(
                enquete.getEnqueteur() != null ? enquete.getEnqueteur().getWhatsApp() : null
            );

            dto.setContactSuperviseur(
                (enquete.getEnqueteur() != null && enquete.getEnqueteur().getPersonnel() != null)
                    ? enquete.getEnqueteur().getPersonnel().getWhatsApp()
                    : null
            );

            List<SuiviCampagneDTO> prixDTOs = enquete.getSuiviCampagne().stream().map(p -> {
                SuiviCampagneDTO pdto = new SuiviCampagneDTO();
                pdto.setIdSuiviCampagne(p.getIdSuiviCampagne());
                pdto.setCodeSuiviCampagne(p.getCodeSuiviCampagne());
                pdto.setCommentaire(p.getCommentaire() != null ? p.getCommentaire() : "RAS");
                pdto.setDateSemi(p.getDateSemi());
                pdto.setUniteMesure(p.getUniteMesure());
                pdto.setSuperficieHa(p.getSuperficieHa());
                pdto.setQuantiteProduit(p.getQuantiteProduit());
                pdto.setStatut(p.getStatut());
                pdto.setDateAjout(p.getDateAjout());
                pdto.setDateModif(p.getDateModif());
                pdto.setProduit(p.getProduit() != null ? p.getProduit().getNomProduit() : null);

                // pdto.setVariete(p.getVariete() != null ? p.getVariete().getLibelle() : null);
                pdto.setCampagne(
                    p.getCampagne() != null 
                        ? p.getCampagne().getAnneeDebut() + " - " + p.getCampagne().getAnneeFin()
                        : null
                );

                pdto.setCommune(p.getCommune() != null ? p.getCommune().getNom() : null);
                return pdto;
            }).toList();

            dto.setSuiviCampagne(prixDTOs);
            return dto;
        }).toList();
    }

    public EnqueteCampagne getId(String numFiche) {
        EnqueteCampagne r = mRepository.findByNumFiche(numFiche);
        return r;
    }

    public EnqueteCampagne getEnquete(String numFiche) {
        EnqueteCampagne r = mRepository.findByNumFiche(numFiche);
        if (r == null) {
           throw new IllegalStateException("EnqueteCampagne introuvable avec id :" + numFiche);
        }

        return r;
    }

    public List<EnqueteCampagne> getAllEnqueteCampagnes() {
        List<EnqueteCampagne> enquete= mRepository.findAll();

        if (enquete.isEmpty()) {
            new IllegalStateException("EnqueteCampagne non trouvé");
        }

        // enquete = enquete
        //         .stream()
        //         .sorted((s1, s2) -> s2.getDateEnquete().compareTo(s1.getDateEnquete()))
        //         .collect(Collectors.toList());
        return enquete;
    }

    public String deleteByNumEnqueteCampagne(String numFiche) {
        EnqueteCampagne e = mRepository.findByNumFiche(numFiche);

        if (e == null) {
            new IllegalStateException("EnqueteCampagne à supprimer n'existe pas");
        }

        mRepository.delete(e);
        return "EnqueteCampagne supprimé avec succèss";
    }

}
