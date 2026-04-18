package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.model.TypeActeur;
import sim.SimTchad.model.TypeMarche;
import sim.SimTchad.repository.TypeMarcheRepository;

@Service
public class TypeMarcheService {
    
    @Autowired
    private TypeMarcheRepository typeMarcheRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public TypeMarche createTypeMarche(TypeMarche typeMarche){
        TypeMarche typeMarches = typeMarcheRepository.findByLibelle(typeMarche.getLibelle());

        if(typeMarches != null)
            new IllegalStateException("cet TypeMarche existe déjà");
        
       if(typeMarche.getCodeTypeMarche() != null){
        TypeMarche a = typeMarcheRepository.findByCodeTypeMarche(typeMarche.getCodeTypeMarche());

            if(a != null){
                throw new IllegalArgumentException("Un type marche existe déjà avec le même code");
            }
        }
       
        typeMarche.setDateAjout(codeGenerator.genereateDate());
        return typeMarcheRepository.save(typeMarche);
    }

    public TypeMarche updateTypeMarche(TypeMarche typeMarche, String code){

        TypeMarche typeMarcheExistant= typeMarcheRepository.findByCodeTypeMarche(code);
        typeMarcheExistant.setLibelle(typeMarche.getLibelle());
        typeMarcheExistant.setDescription(typeMarche.getDescription());
        typeMarcheExistant.setDateModif(LocalDateTime.now().toString());
        
        return typeMarcheRepository.save(typeMarcheExistant);
    }

    public List<TypeMarche> getAllTypeMarches() {
        List<TypeMarche> typeMarches = typeMarcheRepository.findAll();

        if (typeMarches.isEmpty()) {
            new IllegalStateException("TypeMarche non trouvé");
        }

        typeMarches = typeMarches
            .stream()
            .sorted((s1, s2) -> s2.getLibelle().compareTo(s1.getLibelle()))
            .collect(Collectors.toList());

        return typeMarches;
    }

    public TypeMarche getById(String code) {
        TypeMarche typeMarches = typeMarcheRepository.findByCodeTypeMarche(code);
        return typeMarches;
    }

    public String deleteByIdTypeMarche(String code){
        TypeMarche typeMarche = typeMarcheRepository.findByCodeTypeMarche(code);
        if(typeMarche == null){
            new IllegalStateException("Désolé le type d'Marche à supprimer n'existe pas");
        }
        typeMarcheRepository.delete(typeMarche);
        return "Type Marche supprimé avec succèss";
    }
}
