package sim.SimTchad.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import sim.SimTchad.model.Commune;
import sim.SimTchad.model.Enqueteur;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.repository.CommuneRepository;
import sim.SimTchad.repository.MagasinRepository;

@Service
public class MagasinService {

    @Autowired
    MagasinRepository magasinRepository;
    @Autowired
    CodeGenerator codeGenerator;
    @Autowired
    CommuneRepository communeRepository;

    public Magasin createMagasin(Magasin magasin) throws Exception {
        Commune co = communeRepository.findById(magasin.getCommune().getIdCommune()).orElseThrow(() -> new RuntimeException("Commune obligatoire"));

        if (magasin.getCodeMagasin() != null) {
            Magasin a = magasinRepository.findByCodeMagasin(magasin.getCodeMagasin());

            if (a != null) {
                throw new IllegalArgumentException("Un magasin existe déjà avec le même code");
            }

        }

        
        magasin.setDateAjout(codeGenerator.genereateDate());

        return magasinRepository.save(magasin);
    }

    public Magasin updateMagasin(Magasin magasin, String codeMagasin) throws Exception {

        Magasin mag = magasinRepository.findByCodeMagasin(codeMagasin);

        mag.setContactMagasin(magasin.getContactMagasin());
        mag.setLatitude(magasin.getLatitude());
        mag.setLongitude(magasin.getLongitude());
        mag.setLocalite(magasin.getLocalite());
        mag.setNomMagasin(magasin.getNomMagasin());
        mag.setActeur(magasin.getActeur());
        mag.setDateModif(codeGenerator.genereateDate());
        mag.setCommune(magasin.getCommune());
        mag.setObservation(magasin.getObservation());
        mag.setActeur(magasin.getActeur());
        mag.setDistanceKm(magasin.getDistanceKm());
        mag.setCapacite(magasin.getCapacite());

        
        return magasinRepository.save(mag);
    }

    public List<Magasin> getMagasin() {
        List<Magasin> magasinList = magasinRepository.findAll();

        if (magasinList.isEmpty()) {
            new IllegalStateException("Aucun magasin trouvé");
        }

        magasinList = magasinList.
                stream().sorted((m1, m2) -> m2.getNomMagasin().compareTo(m1.getNomMagasin()))
                .collect(Collectors.toList());

        return magasinList;
    }

    public Magasin getMagasinById(String codeMagasin) {
        Magasin magasinList = magasinRepository.findByCodeMagasin(codeMagasin);

        if (magasinList == null) {
            new IllegalStateException("Aucun magasin trouvé");
        }

        return magasinList;
    }

    // public List<Magasin> getMagasinByEnqueteur(String code) {
    //     List<Magasin> magasinList = magasinRepository.findByEnqueteurCodeEnqueteur(code);
    //     if(magasinList.isEmpty())
    //         new IllegalStateException("Aucun magasin trouvé");
    //     magasinList = magasinList.
    //     stream().sorted((m1,m2) -> m2.getNomMagasin().compareTo(m1.getNomMagasin()))
    //     .collect(Collectors.toList());
    //     return magasinList;
    // }
    public List<Magasin> getMagasinByCodeActeur(String codeActeur) {
        List<Magasin> magasinList = magasinRepository.findByActeurCodeActeur(codeActeur);

        if (magasinList.isEmpty()) {
            new IllegalStateException("Aucun marché trouvé");
        }

        magasinList = magasinList.
                stream().sorted((m1, m2) -> m2.getNomMagasin().compareTo(m1.getNomMagasin()))
                .collect(Collectors.toList());

        return magasinList;
    }
    public List<Magasin> getMagasinByCodeActeurCommune(String codeActeur,Long idCommune) {
        List<Magasin> magasinList = magasinRepository.findByActeurCodeActeurAndCommuneIdCommune(codeActeur,idCommune);

        if (magasinList.isEmpty()) {
            new IllegalStateException("Aucun marché trouvé");
        }

        magasinList = magasinList.
                stream().sorted((m1, m2) -> m2.getNomMagasin().compareTo(m1.getNomMagasin()))
                .collect(Collectors.toList());

        return magasinList;
    }

    public List<Magasin> getMagasinByProduit(String nomProduit) {
        List<Magasin> magasinList = magasinRepository.findByPrixMagasin_Produit_NomProduit(nomProduit)
        ;

        if (magasinList.isEmpty()) {
            new IllegalStateException("Aucun magasin trouvé");
        }

        magasinList = magasinList.
                stream().sorted((m1, m2) -> m2.getNomMagasin().compareTo(m1.getNomMagasin()))
                .collect(Collectors.toList());

        return magasinList;
    }
    // public List<Magasin> getMagasinByCodeEnqueteur(String code) {
    //     List<Magasin> magasinList = magasinRepository.findByEnqueteurCodeEnqueteur(code);

    //     if(magasinList.isEmpty())
    //         new IllegalStateException("Aucun magasin trouvé");
    //     magasinList = magasinList.
    //     stream().sorted((m1,m2) -> m2.getNomMagasin().compareTo(m1.getNomMagasin()))
    //     .collect(Collectors.toList());
    //     return magasinList;
    // }
    public ResponseEntity<String> disableMagasin(String codeMagasin) throws Exception {
        Optional<Magasin> e = Optional.ofNullable(magasinRepository.findByCodeMagasin(codeMagasin));
        if (e.isPresent()) {
            e.get().setStatut(false);
            magasinRepository.save(e.get());
            return new ResponseEntity<>("Désactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeMagasin, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<String> enableMagasin(String codeMagasin) throws Exception {
        Optional<Magasin> e = Optional.ofNullable(magasinRepository.findByCodeMagasin(codeMagasin));
        if (e.isPresent()) {
            e.get().setStatut(true);
            magasinRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeMagasin, HttpStatus.BAD_REQUEST);
        }
    }

    public String supprimerMagagin(String codeMagasin) {
        Magasin magasin = magasinRepository.findByCodeMagasin(codeMagasin);

        magasinRepository.delete(magasin);
        return "supprimé avec success";
    }
}
