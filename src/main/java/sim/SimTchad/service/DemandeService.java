package sim.SimTchad.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Demande;
import sim.SimTchad.model.Marche;
import sim.SimTchad.repository.DemandeRepository;

@Service
public class DemandeService {
    
    @Autowired
    DemandeRepository demandeRepository;
   @Autowired
    CodeGenerator codeGenerator;

    public Demande createDemande(Demande demande){

        if(demande.getCodeDemande() != null){
            Demande a = demandeRepository.findByCodeDemande(demande.getCodeDemande());

            if(a != null){
                throw new IllegalArgumentException("Une Demande existe déjà avec le même code");
            }

        }
            return demandeRepository.save(demande);
    }
    
    public Demande getById(String codeDemande){
        Demande f = demandeRepository.findByCodeDemande(codeDemande);
        return f;
    }

    public List<Demande> getAllDemande(){
        List<Demande> Demandes = demandeRepository.findAll();

        if(Demandes.isEmpty()){
            new IllegalStateException("Aucun Demandes trouvé");
        }
        return Demandes;
    }

    public Demande update (Demande demande, String codeDemande) {
        Demande o = demandeRepository.findByCodeDemande(codeDemande);

       o.setAdresse(demande.getAdresse());
       o.setContact(demande.getContact());
       o.setDateDemande(demande.getDateDemande());
       o.setNom(demande.getNom());
       o.setQuanite(demande.getQuanite());
       o.setPrenom(demande.getPrenom());
       o.setProduit(demande.getProduit());

        if(demande.getCodeDemande() != null && !demande.getCodeDemande().equals(codeDemande)){
            Demande a = demandeRepository.findByCodeDemande(demande.getCodeDemande());
            
            if(a != null){
                throw new IllegalArgumentException("Une demande existe déjà avec le même code");
            }
            o.setCodeDemande(demande.getCodeDemande());
        }
        return demandeRepository.save(o);
    }

    public ResponseEntity<String> enableDemande(String codeDemande) throws Exception {
        Optional<Demande> e = Optional.ofNullable(demandeRepository.findByCodeDemande(codeDemande));
        if (e.isPresent()) {
            e.get().setStatut(true);
            demandeRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeDemande, HttpStatus.BAD_REQUEST);
        }
    }
   
    public ResponseEntity<String> disableDemande(String codeDemande) throws Exception {
        Optional<Demande> e = Optional.ofNullable(demandeRepository.findByCodeDemande(codeDemande));
        if (e.isPresent()) {
            e.get().setStatut(false);
            demandeRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeDemande, HttpStatus.BAD_REQUEST);
        }
    }

    public String deleteDemande(String codeDemande){
        Demande o = demandeRepository.findByCodeDemande(codeDemande);

    demandeRepository.delete(o);
        return "Supprimé avec success";
    }
}
