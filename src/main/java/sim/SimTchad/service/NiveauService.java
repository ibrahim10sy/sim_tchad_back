package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.model.Campagne;
import sim.SimTchad.model.Marche;
import sim.SimTchad.model.NiveauApprovisionnement;
import sim.SimTchad.repository.NiveauRepository;

@Service
public class NiveauService {
    
    @Autowired
    private NiveauRepository nRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public NiveauApprovisionnement createNiveauApprovisionnement(NiveauApprovisionnement niveau){
        NiveauApprovisionnement niveaux = nRepository.findByLibelle(niveau.getLibelle());

        if(niveaux != null)
            new IllegalStateException("NiveauApprovisionnement existe déjà");
        
        if(niveau.getCodeNiveau() != null){
            NiveauApprovisionnement a = nRepository.findByCodeNiveau(niveau.getCodeNiveau());

            if(a != null){
                throw new IllegalArgumentException("Un niveau existe déjà avec le même code");
            }
        }
        
       
        niveau.setDateAjout(codeGenerator.genereateDate());
        return nRepository.save(niveau);
    }

    public NiveauApprovisionnement updateNiveauApprovisionnement(NiveauApprovisionnement niveau, String codeNiveau){

        NiveauApprovisionnement niveaux = nRepository.findByCodeNiveau(codeNiveau);
        niveaux.setLibelle(niveau.getLibelle());
        niveaux.setDescription(niveau.getDescription());
        niveaux.setDateModif(codeGenerator.genereateDate());
       
    return nRepository.save(niveaux);
    }

    public NiveauApprovisionnement getByIdNiveau(String codeNiveau){
        NiveauApprovisionnement n = nRepository.findByCodeNiveau(codeNiveau);
        return n;
    }

    public List<NiveauApprovisionnement> getAll() {
        List<NiveauApprovisionnement> niveaux = nRepository.findAll();

        if (niveaux.isEmpty()) {
            new IllegalStateException("NiveauApprovisionnement non trouvé");
        }

        niveaux = niveaux
            .stream()
            .sorted((s1, s2) -> s2.getLibelle().compareTo(s1.getLibelle()))
            .collect(Collectors.toList());

        return niveaux;
    }

     public ResponseEntity<String> enableNiveau(String codeNiveau) throws Exception {
        Optional<NiveauApprovisionnement> e = Optional.ofNullable(nRepository.findByCodeNiveau(codeNiveau));

        if (e.isPresent()) {
            e.get().setStatut(true);
            nRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeNiveau, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<String> disableNiveau(String codeNiveau) throws Exception {
        Optional<NiveauApprovisionnement> e = Optional.ofNullable(nRepository.findByCodeNiveau(codeNiveau));

        if (e.isPresent()) {
            e.get().setStatut(false);
            nRepository.save(e.get());
            return new ResponseEntity<>("Désactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeNiveau, HttpStatus.BAD_REQUEST);
        }

    }

    public String deleteByIdNiveau(String codeNiveau){
        NiveauApprovisionnement n = nRepository.findByCodeNiveau(codeNiveau);
        if(n == null){
            new IllegalStateException("Aucun donnée trouvée");
        }
        nRepository.delete(n);
        return "Supprimé avec succèss";
    }
}
