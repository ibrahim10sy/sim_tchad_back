package sim.SimTchad.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Produit;
import sim.SimTchad.model.Province;
import sim.SimTchad.repository.ProvinceRepository;

@Service
public class ProvincesService {
    
    @Autowired
    private ProvinceRepository rRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public Province createprovince(Province province){
        Province pref = rRepository.findByNom(province.getNom());

        if(pref != null){

            throw new IllegalArgumentException("Une province existe déjà avec le même nom");
        }
        
        if(province.getCodeProvince() != null){
            Province a = rRepository.findByCodeProvince(province.getCodeProvince());
            if(a != null){
                throw new IllegalArgumentException("Une province existe déjà avec le même code");
            }
        }
        
        return rRepository.save(province);
    }

    public Province updateprovince(Province province, String codeProvince) {
        // Vérifier si la région à modifier existe
        Province r = rRepository.findByCodeProvince(codeProvince);
        if (r == null) {
            throw new IllegalArgumentException("Aucune province trouvée avec le code fourni : " + codeProvince);
        }
    
    
        // Mise à jour des autres champs
        r.setNom(province.getNom());
        r.setDescription(province.getDescription());
    
        return rRepository.save(r);
    }
    

    public Province getId(String code){
        Province r= rRepository.findByCodeProvince(code);
        return r;
    }

    public List<Province> getAllProvince() {
        List<Province> province = rRepository.findAll();

        if (province.isEmpty()) {
            new IllegalStateException("province non trouvé");
        }

        province = province
            .stream()
            .sorted((s1, s2) -> s2.getNom().compareTo(s1.getNom()))
            .collect(Collectors.toList());
        return province;
    }

    public String deleteByIdProvince(String code){
        Province province = rRepository.findByCodeProvince(code);
        if(province == null){
            new IllegalStateException("province à supprimer n'existe pas");
        }
        rRepository.delete(province);
        return "province supprimé avec succèss";
    }

}
