package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.Exception.ResourceNotFoundException;
import sim.SimTchad.model.Province;
import sim.SimTchad.model.TypeActeur;
import sim.SimTchad.repository.TypeActeurRepository;

@Service
public class TypeActeurService {

    @Autowired
    private TypeActeurRepository typeActeurRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public TypeActeur createTypeActeur(TypeActeur typeActeur){
        TypeActeur typeActeurs = typeActeurRepository.findByLibelle(typeActeur.getLibelle());

        if(typeActeurs != null)
            new IllegalStateException("cet TypeActeur existe déjà");

        if(typeActeur.getCodeTypeActeur() != null){
            TypeActeur a = typeActeurRepository.findByCodeTypeActeur(typeActeur.getCodeTypeActeur());
            if(a != null){
                new IllegalStateException("Un typeacteur existe déjà avec le même code");
            }
        }

        typeActeur.setDateAjout(codeGenerator.genereateDate());
        return typeActeurRepository.save(typeActeur);
    }

    public TypeActeur updateTypeActeur(TypeActeur typeActeur, String codeTypeActeur){

        TypeActeur typeActeurExistant= typeActeurRepository.findByCodeTypeActeur(codeTypeActeur);
        typeActeurExistant.setLibelle(typeActeur.getLibelle());
        typeActeurExistant.setDescriptionTypeActeur(typeActeur.getDescriptionTypeActeur());
        typeActeurExistant.setDateModif(LocalDateTime.now().toString());
        typeActeurExistant.setCodeTypeActeur(typeActeur.getCodeTypeActeur());
        
       
    return typeActeurRepository.save(typeActeurExistant);
    }

    public TypeActeur getId(String codeTypeActeur){
        TypeActeur typeActeurExistant= typeActeurRepository.findByCodeTypeActeur(codeTypeActeur);
        return typeActeurExistant;
    }

    public List<TypeActeur> getAllTypeActeurs() {
        List<TypeActeur> typeActeurs = typeActeurRepository.findAll();

        if (typeActeurs.isEmpty()) {
            new IllegalStateException("TypeActeur non trouvé");
        }

        typeActeurs = typeActeurs
            .stream()
            .sorted((s1, s2) -> s2.getLibelle().compareTo(s1.getLibelle()))
            .collect(Collectors.toList());

        return typeActeurs;
    }

    public String deleteByIdTypeActeur(String codeTypeActeur){
        TypeActeur typeActeur = typeActeurRepository.findByCodeTypeActeur(codeTypeActeur);
        if(typeActeur == null){
            new IllegalStateException("Désolé le type d'acteur à supprimer n'existe pas");
        }
        typeActeurRepository.delete(typeActeur);
        return "Type Acteur supprimé avec succèss";
    }
}
