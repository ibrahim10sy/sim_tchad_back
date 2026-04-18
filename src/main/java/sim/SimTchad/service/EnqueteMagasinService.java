package sim.SimTchad.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.EnqueteCollecte;
import sim.SimTchad.model.EnqueteMagasin;
import sim.SimTchad.model.EnqueteMagasinDTO;
import sim.SimTchad.model.PrixMagasinDTO;
import sim.SimTchad.repository.EnqueteMagasinRepo;
import sim.SimTchad.service.CodeGenerator;

@Service
public class EnqueteMagasinService {

    @Autowired
    EnqueteMagasinRepo mRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public EnqueteMagasin createEnqueteMagasin(EnqueteMagasin e) {
        e.setDateEnregistrement(codeGenerator.genereateDate());
        Long newId = mRepository.findMaxIdEnquete() + 1;
        e.setIdEnquete(newId);
        return mRepository.save(e);
    }

    public EnqueteMagasin updateEnqueteMagasin(EnqueteMagasin e, String id) {

        EnqueteMagasin r = mRepository.findByNumFiche(id);
        r.setEnqueteur(e.getEnqueteur());
        r.setDateEnquete(e.getDateEnquete());
        r.setPrixMagasin(e.getPrixMagasin());
        r.setMagasin(e.getMagasin());
        r.setCommune(e.getCommune());
        r.setDateModif(codeGenerator.genereateDate());
        return mRepository.save(r);
    }

    public List<EnqueteMagasinDTO> getAllFicheWithPrix() {
        List<EnqueteMagasin> enquetes = mRepository.findAllWithPrixMagasins();

        return enquetes.stream().map(enquete -> {
            EnqueteMagasinDTO dto = new EnqueteMagasinDTO();
             dto.setIdEnquete(enquete.getIdEnquete() != null ? enquete.getIdEnquete() : null );
            dto.setNumFiche(enquete.getNumFiche() != null ? enquete.getNumFiche() : null );
            dto.setDateEnquete(enquete.getDateEnquete() != null ? enquete.getDateEnquete() : null );
            dto.setDateEnregistrement(enquete.getDateEnregistrement() != null ? enquete.getDateEnregistrement() : null);

            dto.setMagasin(
                enquete.getMagasin() != null ? enquete.getMagasin().getNomMagasin() : null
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


            List<PrixMagasinDTO> prixDTOs = enquete.getPrixMagasin().stream().map(p -> {
                PrixMagasinDTO pdto = new PrixMagasinDTO();
                pdto.setIdPrixMagasin(p.getIdPrixMagasin());
                pdto.setCodePrix(p.getCodePrix());
                pdto.setUniteMesure(p.getUniteMesure());
                pdto.setPrixBordChamp(p.getPrixBordChamp());
                pdto.setStockDisponible(p.getStockDisponible());
                pdto.setVariete(p.getVariete());
                pdto.setAge(p.getAge());
                pdto.setPrixTransport(p.getPrixTransport());
                pdto.setPrixVente(p.getPrixVente());
                pdto.setUniteTransport(p.getUniteTransport());
                pdto.setMoyenTransport(p.getMoyenTransport());
                pdto.setQualiteProduit(p.getQualiteProduit());
                pdto.setObservation(p.getObservation());
                pdto.setStatut(p.getStatut());
                pdto.setImage(p.getImage());
                pdto.setLatitude(p.getLatitude());
                pdto.setLongitude(p.getLongitude());
                pdto.setDateEnregistrement(p.getDateEnregistrement());
                pdto.setDateAjout(p.getDateAjout());
                pdto.setDateModif(p.getDateModif());
                pdto.setBassinProduction(p.getBassinProduction() != null ? p.getBassinProduction().getLibelle() : null);
                pdto.setProduit(p.getProduit() != null ? p.getProduit().getNomProduit() : null);
                pdto.setNiveau(p.getNiveau() != null ? p.getNiveau().getLibelle() : null);
                return pdto;
            }).toList();

            dto.setPrixMagasin(prixDTOs);
            return dto;
        }).toList();
    }

    public EnqueteMagasin getId(String numFiche) {
        EnqueteMagasin r = mRepository.findByNumFiche(numFiche);
        return r;
    }

    public EnqueteMagasin getEnquete(String numFiche) {
        EnqueteMagasin r = mRepository.findByNumFiche(numFiche);
        if (r == null) {
           throw new IllegalStateException("EnqueteMagasin introuvable avec id :" + numFiche);
        }

        return r;
    }

    public List<EnqueteMagasin> getAllEnqueteMagasins() {
        List<EnqueteMagasin> enquete= mRepository.findAll();

        if (enquete.isEmpty()) {
            new IllegalStateException("EnqueteMagasin non trouvé");
        }

        // enquete = enquete
        //         .stream()
        //         .sorted((s1, s2) -> s2.getDateEnquete().compareTo(s1.getDateEnquete()))
        //         .collect(Collectors.toList());
        return enquete;
    }

    public String deleteByNumEnqueteMagasin(String numFiche) {
        EnqueteMagasin e = mRepository.findByNumFiche(numFiche);

        if (e == null) {
            new IllegalStateException("EnqueteMagasin à supprimer n'existe pas");
        }

        mRepository.delete(e);
        return "EnqueteMagasin supprimé avec succèss";
    }

}
