package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.model.CategorieProduit;
import sim.SimTchad.model.Filiere;
import sim.SimTchad.repository.CategorieProduitRepository;
import sim.SimTchad.repository.FiliereRepository;


@Service
public class CategorieService {
    
    @Autowired
    CategorieProduitRepository categorieProduitRepository;
    @Autowired
    FiliereRepository filiereRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public CategorieProduit createCategorie(CategorieProduit categorieProduit){
        CategorieProduit categorieProduits = categorieProduitRepository.findBylibelle(categorieProduit.getLibelle());
        Filiere filiere  = filiereRepository.findByIdFiliere(categorieProduit.getFiliere().getIdFiliere());

        if(categorieProduits != null)
            throw new IllegalArgumentException("Cette catégorie existe déjà");
        
        if(filiere == null)
            throw new EntityNotFoundException("Ce filiere n'existe pas");
        
        if(categorieProduit.getCodeCategorie() != null){
            CategorieProduit c = categorieProduitRepository.findByCodeCategorie(categorieProduit.getCodeCategorie());
            if(c != null){
                throw new IllegalArgumentException("Une catégorie existe déjà avec cette code");
            }
        }
           
        categorieProduit.setDateAjout(codeGenerator.genereateDate());

        return categorieProduitRepository.save(categorieProduit);
    }

    public CategorieProduit updateCategorie(CategorieProduit categorieProduit, String codeCategorie){
        CategorieProduit categorieProduits = categorieProduitRepository.findByCodeCategorie(codeCategorie);

        categorieProduits.setDescription(categorieProduit.getDescription());
        categorieProduits.setLibelle(categorieProduit.getLibelle());
        categorieProduits.setFiliere(categorieProduit.getFiliere());
        
        categorieProduits.setDateModif(codeGenerator.genereateDate());

    

        return categorieProduitRepository.save(categorieProduits);
    }

    public List<CategorieProduit> getAllCategorie() {
        List<CategorieProduit> categorieProduitList = categorieProduitRepository.findAll();
    
        if (categorieProduitList.isEmpty())
            new IllegalStateException("Aucune catégorie trouvée");
    
        categorieProduitList.sort(Comparator.comparing(CategorieProduit::getLibelle));

        return categorieProduitList;
    }

    public List<CategorieProduit> getAllCategorieByIdFiliere(String code){
        List<CategorieProduit> categorieProduitList = categorieProduitRepository.findByFiliereCodeFiliere(code);

        if(categorieProduitList.isEmpty())
            new IllegalStateException("Aucun categorie  trouvé");

            categorieProduitList = categorieProduitList
                .stream().sorted((d1, d2) -> d2.getLibelle().compareTo(d1.getLibelle()))
                .collect(Collectors.toList());
        return categorieProduitList;
    }

    public CategorieProduit getById(String codeCategorie){
        CategorieProduit c = categorieProduitRepository.findByCodeCategorie(codeCategorie);
        return c;
    }

    public List<CategorieProduit> getAllCategorieByLibelle(String libelle){
        List<CategorieProduit> categorieProduitList = categorieProduitRepository.findByFiliereLibelle(libelle);

        if(categorieProduitList.isEmpty())
            new IllegalStateException("Aucun categorie  trouvé");

            categorieProduitList = categorieProduitList
                .stream().sorted((d1, d2) -> d2.getLibelle().compareTo(d1.getLibelle()))
                .collect(Collectors.toList());
        return categorieProduitList;
    }

    public String deleteCategorie(String codeCategorie){
        CategorieProduit categorieProduit = categorieProduitRepository.findByCodeCategorie(codeCategorie);

        categorieProduitRepository.delete(categorieProduit); 
        return "Supprimé avec succèss";
    }

}