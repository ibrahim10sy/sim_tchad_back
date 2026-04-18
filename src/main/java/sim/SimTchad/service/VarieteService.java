package sim.SimTchad.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.BassinProduction;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.model.Variete;
import sim.SimTchad.repository.VarieteRepository;

import java.util.List;
import java.util.Optional;

@Service
public class VarieteService {

    @Autowired
    VarieteRepository vRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public Variete createVariete(Variete v) {

        if (v.getCodeVariete() != null) {
            Variete a = vRepository.findByCodeVariete(v.getCodeVariete());

            if (a != null) {
                new IllegalStateException("Une variete existe déjà avec le même code");
            }
        }
        v.setDateAjout(codeGenerator.genereateDate());
        return vRepository.save(v);
    }

    public Variete updateVariete(Variete v, String codeVariete) {
        Variete var = vRepository.findByCodeVariete(codeVariete);

        var.setLibelle(v.getLibelle());
        var.setObservation(v.getObservation());
        var.setFiliere(v.getFiliere());
        var.setDateModif(codeGenerator.genereateDate());

        return vRepository.save(var);
    }

    public Variete getById(String codeVariete) {
        Variete variete = vRepository.findByCodeVariete(codeVariete);
        if (variete == null) {
            new IllegalStateException("Variete non trouvé ");
        }
        return variete;
    }

    public ResponseEntity<String> enableVariete(String codeVariete) throws Exception {
        Optional<Variete> e = Optional.ofNullable(vRepository.findByCodeVariete(codeVariete));
        if (e.isPresent()) {
            e.get().setStatut(true);
            vRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeVariete, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<String> disableVariete(String codeVariete) throws Exception {
        Optional<Variete> e = Optional.ofNullable(vRepository.findByCodeVariete(codeVariete));
        if (e.isPresent()) {
            e.get().setStatut(false);
            vRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeVariete, HttpStatus.BAD_REQUEST);
        }
    }

    public List<Variete> getAllVarietes() {
        List<Variete> varieteList = vRepository.findAll();

        if (varieteList.isEmpty()) {
            throw new ResourceNotFoundException("Liste vide");
        }

        return varieteList;
    }

    public String deleteVariete(String codeVariete) {
        Variete variete = vRepository.findByCodeVariete(codeVariete);
        vRepository.delete(variete);
        return "Supprimé avec success";
    }
}
