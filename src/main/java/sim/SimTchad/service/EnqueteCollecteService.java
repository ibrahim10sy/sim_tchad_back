package sim.SimTchad.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.EnqueteCollecte;
import sim.SimTchad.model.EnqueteCollecteDTO;
import sim.SimTchad.model.PrixMarcheDTO;
import sim.SimTchad.repository.EnqueteCollecteRepo;
import sim.SimTchad.service.CodeGenerator;

@Service
public class EnqueteCollecteService {

    @Autowired
    EnqueteCollecteRepo mRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public EnqueteCollecte createEnqueteCollecte(EnqueteCollecte e) {
        System.out.println("add enquete collecte");
        e.setDateEnregistrement(codeGenerator.genereateDate());
        Long newId = mRepository.findMaxIdEnquete() + 1;
        e.setIdEnquete(newId);
        return mRepository.save(e);
    }

    public EnqueteCollecte updateEnqueteCollecte(EnqueteCollecte e, String id) {

        EnqueteCollecte r = mRepository.findByNumFiche(id);
        r.setEnqueteur(e.getEnqueteur());
        r.setDateEnquete(e.getDateEnquete());
        r.setPrixMarches(e.getPrixMarches());
        r.setMarche(e.getMarche());
        r.setCommune(e.getCommune());
        r.setDateModif(codeGenerator.genereateDate());
        return mRepository.save(r);
    }

    public EnqueteCollecte getId(String numFiche) {
        EnqueteCollecte r = mRepository.findByNumFiche(numFiche);
        return r;
    }
    // public EnqueteCollecte getFicheWithPrix(String numFiche) {
    //     EnqueteCollecte r = mRepository.findByNumFiche(numFiche);
    //     return r;
    // }

    // public EnqueteCollecte getFicheWithPrix(String numFiche) {
    //     return mRepository.findByNumFiche(numFiche)
    //             .orElseThrow(() -> new IllegalStateException("Fiche non trouvée avec le numéro : " + numFiche));
    // }

    // public EnqueteCollecteDTO getFicheWithPrix(String numFiche) {
    //  EnqueteCollecte enquete = mRepository.findWithPrixMarchesByNumFiche(numFiche)
    //             .orElseThrow(() -> new RuntimeException("Fiche non trouvée avec numFiche: " + numFiche));

    //     EnqueteCollecteDTO dto = new EnqueteCollecteDTO();
    //     dto.setNumFiche(enquete.getNumFiche());
    //     dto.setDateEnquete(enquete.getDateEnquete());
    //     dto.setDateEnregistrement(enquete.getDateEnregistrement());
    //     dto.setPrixMarches(enquete.getPrixMarches());

    //     return dto;
    // }

    public EnqueteCollecteDTO getFicheWithPrix(String numFiche) {
    EnqueteCollecte enquete = mRepository.findWithPrixMarchesByNumFiche(numFiche)
            .orElseThrow(() -> new RuntimeException("Fiche non trouvée avec numFiche: " + numFiche));

    EnqueteCollecteDTO dto = new EnqueteCollecteDTO();
    dto.setIdEnquete(enquete.getIdEnquete() != null ? enquete.getIdEnquete() : null );
    dto.setNumFiche(enquete.getNumFiche());
    dto.setDateEnquete(enquete.getDateEnquete());
    dto.setDateEnregistrement(enquete.getDateEnregistrement());

    List<PrixMarcheDTO> prixDTOs = enquete.getPrixMarches().stream().map(p -> {
        PrixMarcheDTO pdto = new PrixMarcheDTO();
        pdto.setIdPrixMarche(p.getIdPrixMarche());
        pdto.setCodePrix(p.getCodePrix());
        pdto.setVariete(p.getVariete());
        pdto.setAge(p.getAge());
        pdto.setPrixUnite1(p.getPrixUnite1());
        pdto.setPrixUnite2(p.getPrixUnite2());
        pdto.setPrixUnite3(p.getPrixUnite3());
        pdto.setUniteMesure2(p.getUniteMesure2());
        pdto.setUniteMesure3(p.getUniteMesure3());
        pdto.setPrixTransport(p.getPrixTransport());
        pdto.setQualiteProduit(p.getQualiteProduit());
        pdto.setFournisseur(p.getFournisseur());
        pdto.setClientPrincipal(p.getClientPrincipal());
        pdto.setUniteTransport(p.getUniteTransport());
        pdto.setEtatRoute(p.getEtatRoute());
        pdto.setOrigineProduit(p.getOrigineProduit());
        pdto.setImage(p.getImage());
        pdto.setLatitude(p.getLatitude());
        pdto.setLongitude(p.getLongitude());
        pdto.setMoyenTransport(p.getMoyenTransport());
        pdto.setObservation(p.getObservation());
        pdto.setStatut(p.getStatut());
        pdto.setDateAjout(p.getDateAjout());
        pdto.setDateModif(p.getDateModif());
        return pdto;
    }).toList();

    dto.setPrixMarches(prixDTOs);

    return dto;
    }

    public List<EnqueteCollecteDTO> getAllFicheWithPrix() {
        List<EnqueteCollecte> enquetes = mRepository.findAllWithPrixMarches();

        return enquetes.stream().map(enquete -> {
            EnqueteCollecteDTO dto = new EnqueteCollecteDTO();
            dto.setNumFiche(enquete.getNumFiche() != null ? enquete.getNumFiche() : null );
            dto.setDateEnquete(enquete.getDateEnquete() != null ? enquete.getDateEnquete() : null );
            dto.setDateEnregistrement(enquete.getDateEnregistrement() != null ? enquete.getDateEnregistrement() : null);

            dto.setMarche(
                enquete.getMarche() != null ? enquete.getMarche().getNomMarche() : null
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


            List<PrixMarcheDTO> prixDTOs = enquete.getPrixMarches().stream().map(p -> {
                PrixMarcheDTO pdto = new PrixMarcheDTO();
                pdto.setIdPrixMarche(p.getIdPrixMarche());
                pdto.setCodePrix(p.getCodePrix());
                pdto.setVariete(p.getVariete());
                pdto.setAge(p.getAge());
                pdto.setPrixUnite1(p.getPrixUnite1());
                pdto.setPrixUnite2(p.getPrixUnite2());
                pdto.setPrixUnite3(p.getPrixUnite3());
                pdto.setUniteMesure2(p.getUniteMesure2());
                pdto.setUniteMesure3(p.getUniteMesure3());
                pdto.setPrixTransport(p.getPrixTransport());
                pdto.setQualiteProduit(p.getQualiteProduit());
                pdto.setFournisseur(p.getFournisseur());
                pdto.setClientPrincipal(p.getClientPrincipal());
                pdto.setUniteTransport(p.getUniteTransport());
                pdto.setEtatRoute(p.getEtatRoute());
                pdto.setOrigineProduit(p.getOrigineProduit());
                pdto.setImage(p.getImage());
                pdto.setLatitude(p.getLatitude());
                pdto.setLongitude(p.getLongitude());
                pdto.setMoyenTransport(p.getMoyenTransport());
                pdto.setObservation(p.getObservation());
                pdto.setStatut(p.getStatut());
                pdto.setDateAjout(p.getDateAjout());
                pdto.setDateModif(p.getDateModif());
                pdto.setProduit(p.getProduit() != null ? p.getProduit().getNomProduit() : "Produit inconnu");
                pdto.setNiveau(p.getNiveau() != null ? p.getNiveau().getLibelle() : null);
                return pdto;
            }).toList();

            dto.setPrixMarches(prixDTOs);
            return dto;
        }).toList();
    }


//     public List<EnqueteCollecteDTO> getAllFicheWithPrix() {
//     List<EnqueteCollecte> enquetes = mRepository.findWithPrixMarches();

//     return enquetes.stream().map(enquete -> {
//         EnqueteCollecteDTO dto = new EnqueteCollecteDTO();
//         dto.setNumFiche(enquete.getNumFiche());
//         dto.setDateEnquete(enquete.getDateEnquete());
//         dto.setDateEnregistrement(enquete.getDateEnregistrement());

//         List<PrixMarcheDTO> prixDTOs = enquete.getPrixMarches().stream().map(p -> {
//             PrixMarcheDTO pdto = new PrixMarcheDTO();
//            pdto.setIdPrixMarche(p.getIdPrixMarche());
//             pdto.setCodePrix(p.getCodePrix());
//             pdto.setVariete(p.getVariete());
//             pdto.setAge(p.getAge());
//             pdto.setPrixUnite1(p.getPrixUnite1());
//             pdto.setPrixUnite2(p.getPrixUnite2());
//             pdto.setPrixUnite3(p.getPrixUnite3());
//             pdto.setUniteMesure2(p.getUniteMesure2());
//             pdto.setUniteMesure3(p.getUniteMesure3());
//             pdto.setPrixTransport(p.getPrixTransport());
//             pdto.setQualiteProduit(p.getQualiteProduit());
//             pdto.setFournisseur(p.getFournisseur());
//             pdto.setClientPrincipal(p.getClientPrincipal());
//             pdto.setUniteTransport(p.getUniteTransport());
//             pdto.setEtatRoute(p.getEtatRoute());
//             pdto.setOrigineProduit(p.getOrigineProduit());
//             pdto.setImage(p.getImage());
//             pdto.setLatitude(p.getLatitude());
//             pdto.setLongitude(p.getLongitude());
//             pdto.setMoyenTransport(p.getMoyenTransport());
//             pdto.setObservation(p.getObservation());
//             pdto.setStatut(p.getStatut());
//             pdto.setDateAjout(p.getDateAjout());
//             pdto.setDateModif(p.getDateModif());
//             return pdto;
//         }).toList();

//         dto.setPrixMarches(prixDTOs);
//         return dto;
//     }).toList();
// }



    public EnqueteCollecte getEnquete(String numFiche) {
        EnqueteCollecte r = mRepository.findByNumFiche(numFiche);
        if (r == null) {
            throw new IllegalStateException("EnqueteCollecte introuvable avec id :" + numFiche);
        }

        return r;
    }

    public List<EnqueteCollecte> getAllEnqueteCollectes() {
        List<EnqueteCollecte> enqueteCollectes = mRepository.findAll();

        if (enqueteCollectes.isEmpty()) {
            new IllegalStateException("EnqueteCollecte non trouvé");
        }

        return enqueteCollectes;
    }

    public String deleteByNumEnqueteCollecte(String numFiche) {
        EnqueteCollecte e = mRepository.findByNumFiche(numFiche);

        if (e == null) {
            new IllegalStateException("EnqueteCollecte à supprimer n'existe pas");
        }

        mRepository.delete(e);
        return "EnqueteCollecte supprimé avec succèss";
    }
}
