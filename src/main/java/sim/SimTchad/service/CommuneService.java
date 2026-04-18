package sim.SimTchad.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Commune;
import sim.SimTchad.repository.CommuneRepository;

@Service
public class CommuneService {
    
    @Autowired
    private CommuneRepository rRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public Commune createCommune(Commune commune){
        Commune communes = rRepository.findByNom(commune.getNom());

        if(communes != null)
            new IllegalStateException("Commune existe déjà");
        
        if(commune.getCodeCommune() != null){
            Commune a = rRepository.findByCodeCommune(commune.getCodeCommune());
            if(a != null){
                throw new IllegalArgumentException("Une commune existe déjà avec le même code");
            }

        }

        Long newId = rRepository.findMaxIdCommune() + 1;
        // String codes = codeGenerator.genererCode();
        
        return rRepository.save(commune);
    }

    public Commune updateCommune(Commune commune, String codeCommune){

        Commune r= rRepository.findByCodeCommune(codeCommune);
        r.setNom(commune.getNom());
        r.setDescription(commune.getDescription());
        r.setDepartement(commune.getDepartement());
       
    return rRepository.save(r);
    }

    public Commune getId(String codeCommune){
        Commune r= rRepository.findByCodeCommune(codeCommune);
        return r;
    }
    
    public List<Commune> getEnqueteur(String codeEnqueteur){
        List<Commune> r= rRepository.findCommunesByEnqueteur(codeEnqueteur);
        return r;
    }

    public List<Commune> getEnqueteurMagasin(String codeActeur){
        List<Commune> r= rRepository.findCommunesByEnqueteurMagasin(codeActeur);
        return r;
    }

    public List<Commune> getAllcommune() {
        List<Commune> commune = rRepository.findAll();

        if (commune.isEmpty()) {
            new IllegalStateException("Commune non trouvé");
        }

        commune = commune
            .stream()
            .sorted((s1, s2) -> s2.getNom().compareTo(s1.getNom()))
            .collect(Collectors.toList());
        return commune;
    }
    public List<Commune> getAllByDepartement(String code) {
        List<Commune> commune = rRepository.findByDepartementCodeDepartement(code);

        if (commune.isEmpty()) {
            new IllegalStateException("Commune non trouvé");
        }

        commune = commune
            .stream()
            .sorted((s1, s2) -> s2.getNom().compareTo(s1.getNom()))
            .collect(Collectors.toList());
        return commune;
    }

    public String deleteByIdCommune(String codeCommune){
        Commune Commune = rRepository.findByCodeCommune(codeCommune);
        if(Commune == null){
            new IllegalStateException("Commune à supprimer n'existe pas");
        }
        rRepository.delete(Commune);
        return "Commune supprimé avec succèss";
    }
    
}
