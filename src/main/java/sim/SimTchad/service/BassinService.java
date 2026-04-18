package sim.SimTchad.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.BassinProduction;
import sim.SimTchad.model.Campagne;
import sim.SimTchad.model.CategorieProduit;
import sim.SimTchad.model.Filiere;
import sim.SimTchad.model.Variete;
import sim.SimTchad.repository.BassinRepository;
import sim.SimTchad.repository.CategorieProduitRepository;
import sim.SimTchad.repository.FiliereRepository;

@Service
public class BassinService {

    @Autowired
    BassinRepository vRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public BassinProduction createBasinProduction(BassinProduction b) {

        if (b.getCodeBassin() != null) {
            BassinProduction a = vRepository.findByCodeBassin(b.getCodeBassin());

            if (a != null) {
                new IllegalStateException("Existe déjà avec le même code");
            }
        }

        b.setDateAjout(codeGenerator.genereateDate());
        return vRepository.save(b);
    }

    public BassinProduction updateBasinProduction(BassinProduction b, String codeBassin) {
        BassinProduction var = vRepository.findByCodeBassin(codeBassin);

        var.setLibelle(b.getLibelle());
        var.setLatitude(b.getLatitude());
        var.setLongitude(b.getLongitude());
        var.setObservation(b.getObservation());
        var.setFiliere(b.getFiliere());
        var.setDateModif(codeGenerator.genereateDate());

          if(b.getCodeBassin() != null && !b.getCodeBassin().equals(codeBassin)){
            BassinProduction c = vRepository.findByCodeBassin(b.getCodeBassin());

            if(c != null){
                throw new IllegalArgumentException("Un bassin existe déjà avec cette code");
            }
             var.setCodeBassin(b.getCodeBassin());

        }

        return vRepository.save(var);
    }

    public BassinProduction getById(String codeBassin) {
        BassinProduction BasinProduction = vRepository.findByCodeBassin(codeBassin);
        if (BasinProduction == null) {
            new IllegalStateException("Basin production non trouvé");
        }
        return BasinProduction;
    }

    public ResponseEntity<String> enableBasinProduction(String codeBassin) throws Exception {
        Optional<BassinProduction> e = Optional.ofNullable(vRepository.findByCodeBassin(codeBassin));

        if (e.isPresent()) {
            e.get().setStatut(true);
            vRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeBassin, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<String> disableBasinProduction(String codeBassin) throws Exception {
        Optional<BassinProduction> e = Optional.ofNullable(vRepository.findByCodeBassin(codeBassin));

        if (e.isPresent()) {
            e.get().setStatut(false);
            vRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeBassin, HttpStatus.BAD_REQUEST);
        }

    }

    public List<BassinProduction> getAllBasinProductions() {
        List<BassinProduction> BasinProductionList = vRepository.findAll();

        if (BasinProductionList.isEmpty()) {
            throw new ResourceNotFoundException("Liste vide");
        }

        return BasinProductionList;
    }

    public String deleteBasinProduction(String codeBassin) {
        BassinProduction basinProduction = vRepository.findByCodeBassin(codeBassin);
        vRepository.delete(basinProduction);
        return "Supprimé avec success";
    }
}
