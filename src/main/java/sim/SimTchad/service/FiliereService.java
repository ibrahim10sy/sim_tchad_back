package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Filiere;
import sim.SimTchad.model.Produit;
import sim.SimTchad.repository.FiliereRepository;


@Service
public class FiliereService {
    
    @Autowired
    FiliereRepository filiereRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public Filiere createFiliere(Filiere filiere){
    Filiere filieres = filiereRepository.findByLibelle(filiere.getLibelle());
        
    if(filieres != null)
        new IllegalStateException("Ce filiere existe déjà");
    
    if(filiere.getCodeFiliere() != null){
        Filiere a = filiereRepository.findByCodeFiliere(filiere.getCodeFiliere());
     
            if(a != null){
                throw new IllegalArgumentException("Une filiere existe déjà avec le même code");
            }
    }
    // String codes = codeGenerator.genererCode();
   
    filiere.setDateAjout(codeGenerator.genereateDate());
    return filiereRepository.save(filiere);
    }


    public Filiere updateFiliere(Filiere filiere, String codeFiliere){

    Filiere filieres = filiereRepository.findByCodeFiliere(codeFiliere);

    filieres.setDescription(filiere.getDescription());
    filieres.setLibelle(filiere.getLibelle());
    filieres.setDateAjout(filieres.getDateAjout());
    filieres.setDateModif(codeGenerator.genereateDate());
   
    return filiereRepository.save(filieres);
    }

    public Filiere getById(String codeFiliere){
        Filiere f = filiereRepository.findByCodeFiliere(codeFiliere);
        return f;
    }

    public List<Filiere> getAllfiliere(){
    List<Filiere> filiereList = filiereRepository.findAll();

    if(filiereList.isEmpty())
        new IllegalStateException("Aucun filiere trouvé");

        filiereList = filiereList
                .stream().sorted((d1, d2) -> d2.getLibelle().compareTo(d1.getLibelle()))
                .collect(Collectors.toList());
    return filiereList;
    }

    public ResponseEntity<String> enableFiliere(String codeFiliere) throws Exception {
                Optional<Filiere> e = Optional.ofNullable(filiereRepository.findByCodeFiliere(codeFiliere));
                if (e.isPresent()) {
                    e.get().setStatut(true);
                    filiereRepository.save(e.get());
                    return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
                } else {
                    return new ResponseEntity<>("Non trouvé avec l'ID " + codeFiliere, HttpStatus.BAD_REQUEST);
                }
            }
    public ResponseEntity<String> disableFiliere(String codeFiliere) throws Exception {
                Optional<Filiere> e = Optional.ofNullable(filiereRepository.findByCodeFiliere(codeFiliere));
                if (e.isPresent()) {
                    e.get().setStatut(false);
                    filiereRepository.save(e.get());
                    return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
                } else {
                    return new ResponseEntity<>("Non trouvé avec l'ID " + codeFiliere, HttpStatus.BAD_REQUEST);
                }
            }

    public String DeleteFiliere(String codeFiliere){
    Filiere filiere = filiereRepository.findByCodeFiliere(codeFiliere);

    filiereRepository.delete(filiere);

    return "Supprimer avec succèss";
    } 

}
