package sim.SimTchad.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.EnqueteCampagne;
import sim.SimTchad.model.EnqueteCampagneDTO;
import sim.SimTchad.model.EnqueteSuivi;
import sim.SimTchad.model.EnqueteSuiviDTO;
import sim.SimTchad.model.Produit;
import sim.SimTchad.model.SuiviCampagneDTO;
import sim.SimTchad.model.SuiviFluxDTO;
import sim.SimTchad.repository.EnqueteSuiviRepo;

@Service
public class EnqueteSuiviService {
    
    @Autowired
    EnqueteSuiviRepo mRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public EnqueteSuivi createEnqueteSuivi(EnqueteSuivi e) {
        e.setDateEnregistrement(codeGenerator.genereateDate());
        Long newId = mRepository.findMaxIdEnquete() + 1;
        e.setIdEnquete(newId);
        return mRepository.save(e);
    }

    public EnqueteSuivi updateEnqueteSuivi(EnqueteSuivi e, String id) {

        EnqueteSuivi r = mRepository.findByNumFiche(id);
        r.setEnqueteur(e.getEnqueteur());
        r.setDateEnquete(e.getDateEnquete());
        r.setCommune(e.getCommune());
        r.setDateModif(codeGenerator.genereateDate());
        return mRepository.save(r);
    }

    public List<EnqueteSuiviDTO> getAllFicheWithPrix() {
        List<EnqueteSuivi> enquetes = mRepository.findAllWithSuivi();

        return enquetes.stream().map(enquete -> {
            EnqueteSuiviDTO dto = new EnqueteSuiviDTO();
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

            List<SuiviFluxDTO> prixDTOs = enquete.getSuiviFlux().stream().map(p -> {
                SuiviFluxDTO pdto = new SuiviFluxDTO();
                pdto.setIdSuivi(p.getIdSuivi());
                pdto.setCodeSuivi(p.getCodeSuivi());
                pdto.setObservation(p.getObservation() != null ? p.getObservation() : "RAS");
                pdto.setDateCollecte(p.getDateCollecte());
                pdto.setFluxEntrantTonne(p.getFluxEntrantTonne());
                pdto.setFluxSortantTonne(p.getFluxSortantTonne());
                pdto.setDisponibilite(p.getDisponibilite());
                pdto.setDifficulte(p.getDifficulte());
                pdto.setStatut(p.getStatut());
                pdto.setDateAjout(p.getDateAjout());
                pdto.setDateModif(p.getDateModif());
                pdto.setProduit(p.getProduit() != null ? p.getProduit().getNomProduit() : null);
                pdto.setNiveau(p.getNiveau() != null ? p.getNiveau().getLibelle() : null);
                pdto.setCommune(p.getCommune() != null ? p.getCommune().getNom() : null);
                return pdto;
            }).toList();

            dto.setSuiviFlux(prixDTOs);
            return dto;
        }).toList();
    }

    public EnqueteSuivi getId(String numFiche) {
        EnqueteSuivi r = mRepository.findByNumFiche(numFiche);
        return r;
    }

    public EnqueteSuivi getEnquete(String numFiche) {
        EnqueteSuivi r = mRepository.findByNumFiche(numFiche);
        if (r == null) {
            throw new IllegalStateException("EnqueteSuivi introuvable avec id :" + numFiche);
        }

        return r;
    }

    public List<EnqueteSuivi> getAllEnqueteSuivis() {
        List<EnqueteSuivi> enquete= mRepository.findAll();

        if (enquete.isEmpty()) {
            new IllegalStateException("EnqueteSuivi non trouvé");
        }

        // enquete = enquete
        //         .stream()
        //         .sorted((s1, s2) -> s2.getDateEnquete().compareTo(s1.getDateEnquete()))
        //         .collect(Collectors.toList());
        return enquete;
    }

    public String deleteByNumEnqueteSuivi(String numFiche) {
        EnqueteSuivi e = mRepository.findByNumFiche(numFiche);

        if (e == null) {
            new IllegalStateException("EnqueteSuivi à supprimer n'existe pas");
        }

        mRepository.delete(e);
        return "EnqueteSuivi supprimé avec succèss";
    }

}