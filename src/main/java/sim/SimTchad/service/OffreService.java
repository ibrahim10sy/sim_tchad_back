package sim.SimTchad.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Demande;
import sim.SimTchad.model.Offre;
import sim.SimTchad.repository.OffreRepository;

@Service
public class OffreService {
    
    @Autowired
    OffreRepository offreRepository;
   @Autowired
    CodeGenerator codeGenerator;

    public Offre createOffre(Offre offre){

        if(offre.getCodeOffre() != null){
            Offre a = offreRepository.findByCodeOffre(offre.getCodeOffre());

            if(a != null){
                throw new IllegalArgumentException("Une offre existe déjà avec le même code");
            }

        }
            offre.setDateAjout(codeGenerator.genereateDate());
            return offreRepository.save(offre);
    }
    
    public Offre getById(String codeOffre){
        Offre f = offreRepository.findByCodeOffre(codeOffre);
        return f;
    }

    public List<Offre> getAllOffre(){
        List<Offre> offres = offreRepository.findAll();

        if(offres.isEmpty()){
            new IllegalStateException("Aucun offres trouvé");
        }
        offres = offres
                .stream().sorted((d1, d2) -> d2.getDateAjout().compareTo(d1.getDateAjout()))
                .collect(Collectors.toList());
        return offres;
    }

    public Offre update (Offre offre, String codeOffre) {
        Offre o = offreRepository.findByCodeOffre(codeOffre);

       o.setAdresse(offre.getAdresse());
       o.setContact(offre.getContact());
       o.setDateDisponibilite(offre.getDateDisponibilite());
       o.setNom(offre.getNom());
       o.setQuanite(offre.getQuanite());
       o.setPrenom(offre.getPrenom());
       o.setProduit(offre.getProduit());
       o.setUniteConventionnelle(offre.getUniteConventionnelle());
       o.setPrix(offre.getPrix());
       

        return offreRepository.save(o);
    }

     public ResponseEntity<String> enableOffre(String codeOffre) throws Exception {
        Optional<Offre> e = Optional.ofNullable(offreRepository.findByCodeOffre(codeOffre));
        if (e.isPresent()) {
            e.get().setStatut(true);
            offreRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeOffre, HttpStatus.BAD_REQUEST);
        }
    }
    
     public ResponseEntity<String> disableOffre(String codeOffre) throws Exception {
        Optional<Offre> e = Optional.ofNullable(offreRepository.findByCodeOffre(codeOffre));
        if (e.isPresent()) {
            e.get().setStatut(false);
            offreRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeOffre, HttpStatus.BAD_REQUEST);
        }
    }


    public String deleteOffre(String codeOffre){
        Offre o = offreRepository.findByCodeOffre(codeOffre);

        offreRepository.delete(o);
        return "Supprimé avec success";
    }
}
