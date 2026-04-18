package sim.SimTchad.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Commune;
import sim.SimTchad.model.Departement;
import sim.SimTchad.repository.DepartementRepository;

@Service
public class DepartementService {
    
    @Autowired
    private DepartementRepository rRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public Departement createDepartement(Departement departement){
        Departement departements = rRepository.findByNom(departement.getNom());

        if(departements != null)
            new IllegalStateException("Departement existe déjà");
        
        if(departement.getCodeDepartement() != null){
            Departement a = rRepository.findByCodeDepartement(departement.getCodeDepartement());
            if(a != null){
                throw new IllegalArgumentException("Une departement existe déjà avec le même code");
            }

        }

        Long newId = rRepository.findMaxIdDepartement() + 1;
        
        return rRepository.save(departement);
    }

    public Departement updateDepartement(Departement departement, String codeDepartement){

        Departement r= rRepository.findByCodeDepartement(codeDepartement);
        r.setNom(departement.getNom());
        r.setDescription(departement.getDescription());
        r.setProvince(departement.getProvince());
        
       
    return rRepository.save(r);
    }
 
    public Departement getId(String codeDepartement){
        Departement r= rRepository.findByCodeDepartement(codeDepartement);
        return r;
    }
    
    public List<Departement> getByRegion(String code) {
        List<Departement> departements = rRepository.findByProvinceCodeProvince(code);

        if (departements.isEmpty()) {
            new IllegalStateException("Departement non trouvé");
        }
        departements = departements
            .stream()
            .sorted((s1, s2) -> s2.getNom().compareTo(s1.getNom()))
            .collect(Collectors.toList());
        return departements;
    }

    public List<Departement> getAlldepartements() {
        List<Departement> departements = rRepository.findAll();

        if (departements.isEmpty()) {
            new IllegalStateException("Departement non trouvé");
        }

        departements = departements
            .stream()
            .sorted((s1, s2) -> s2.getNom().compareTo(s1.getNom()))
            .collect(Collectors.toList());
        return departements;
    }

    public String deleteByIdDepartement(String codeDepartement){
        Departement departement = rRepository.findByCodeDepartement(codeDepartement);
        if(departement == null){
            new IllegalStateException("Departement à supprimer n'existe pas");
        }

        rRepository.delete(departement);
        return "Departement supprimé avec succèss";
    }
}
