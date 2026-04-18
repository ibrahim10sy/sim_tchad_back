package sim.SimTchad.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.persistence.EntityNotFoundException;
import sim.SimTchad.model.Magasin;
import sim.SimTchad.model.Marche;
import sim.SimTchad.model.PrixMarche;
import sim.SimTchad.model.Validation;
import sim.SimTchad.repository.MarcheRepository;

@Service
public class MarcheService {

    @Autowired
    MarcheRepository mRepository;
    @Autowired
    CodeGenerator codeGenerator;

    public Marche createMarche(Marche marche) {

        if (marche.getCodeMarche() != null) {
            Marche a = mRepository.findByCodeMarche(marche.getCodeMarche());
            if (a != null) {
                throw new IllegalArgumentException("Un marche existe déjà avec le même code");
            }
        }

        Long newId = mRepository.findMaxIdMarche() + 1;
        marche.setDateAjout(codeGenerator.genereateDate());
        return mRepository.save(marche);
    }

    public Marche updateMarche(Marche marche, String codeMarche) {

        Marche r = mRepository.findByCodeMarche(codeMarche);
        r.setNomMarche(marche.getNomMarche());
        r.setLatitude(marche.getLatitude());
        r.setLongitude(marche.getLongitude());
        r.setTypeMarche(marche.getTypeMarche());
        r.setDateModif(codeGenerator.genereateDate());
        r.setCommune(marche.getCommune());
        r.setObservation(marche.getObservation());
        r.setJourMarche(marche.getJourMarche());
        r.setEnqueteur(marche.getEnqueteur());
        r.setActeur(marche.getActeur());
        r.setDistanceKm(marche.getDistanceKm());
        r.setLocalite(marche.getLocalite());
        
        return mRepository.save(r);
    }

    public Marche getId(String codeMarche) {
        Marche r = mRepository.findByCodeMarche(codeMarche);
        return r;
    }

    public Page<Marche> getMarcheByCritere(String localite, String typeMarche, Pageable pageable) {
        Page<Marche> m = mRepository.findMarcheByCritere(localite, typeMarche, pageable);

        if (m.isEmpty()) {
            new IllegalStateException("Aucun marche trouvee avec ces criteres");
        }
        return m;
    }

    public List<Marche> getAllmarches() {
        List<Marche> marches = mRepository.findAll();

        if (marches.isEmpty()) {
            new IllegalStateException("Marche non trouvé");
        }

        marches = marches
                .stream()
                .sorted((s1, s2) -> s2.getNomMarche().compareTo(s1.getNomMarche()))
                .collect(Collectors.toList());
        return marches;
    }

    // public List<Marche> getMarcheByEnqueteur(String code) {
    //     List<Marche> magasinList = mRepository.findByEnqueteurCodeEnqueteur(code);
    //     if (magasinList.isEmpty()) {
    //         new IllegalStateException("Aucun magasin trouvé");
    //     }
    //     magasinList = magasinList.
    //             stream().sorted((m1, m2) -> m2.getNomMarche().compareTo(m1.getNomMarche()))
    //             .collect(Collectors.toList());
    //     return magasinList;
    // }
    // public List<Marche> getMarcheByCodeActeur(String codeActeur) {
    //     List<Marche> magasinList = mRepository.findByActeurCodeActeur(codeActeur);
    //     if (magasinList.isEmpty()) {
    //         new IllegalStateException("Aucun magasin trouvé");
    //     }
    //     magasinList = magasinList.
    //             stream().sorted((m1, m2) -> m2.getNomMarche().compareTo(m1.getNomMarche()))
    //             .collect(Collectors.toList());
    //     return magasinList;
    // }

    // public List<Marche> getAllByRegion(String nom) {
    //     List<Marche> m = mRepository.findByCommune_Arrondissement_Departement_Region_Nom(nom);

    //     if (m.isEmpty()) {
    //         new IllegalStateException("Prix Marche non trouvé");
    //     }

    //     return m;
    // }
    public List<Marche> getAllByRegion(String nom) {
        if (nom != null) {
            return mRepository.findByCommune_Departement_Province_Nom(nom);
        }
        return new ArrayList<>();
    }

    public List<Marche> getMarcheByCodeEnqueteur(String codeEnqueteur) {
        List<Marche> marcheList = mRepository.findByEnqueteurCodeEnqueteur(codeEnqueteur);

        if (marcheList.isEmpty()) {
            new IllegalStateException("Aucun magasin trouvé");
        }
        marcheList = marcheList.
                stream().sorted((m1, m2) -> m2.getNomMarche().compareTo(m1.getNomMarche()))
                .collect(Collectors.toList());
        return marcheList;
    }

    public ResponseEntity<String> enableMarche(String codeMarche) throws Exception {
        Optional<Marche> e = Optional.ofNullable(mRepository.findByCodeMarche(codeMarche));
        if (e.isPresent()) {
            e.get().setStatut(true);
            mRepository.save(e.get());
            return new ResponseEntity<>("Activé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeMarche, HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<String> disableMarche(String codeMarche) throws Exception {
        Optional<Marche> e = Optional.ofNullable(mRepository.findByCodeMarche(codeMarche));
        if (e.isPresent()) {
            e.get().setStatut(false);
            mRepository.save(e.get());
            return new ResponseEntity<>("Desactivé avec succès", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Non trouvé avec l'ID " + codeMarche, HttpStatus.BAD_REQUEST);
        }
    }

    public String deleteByIdMarche(String codeMarche) {
        Marche Marche = mRepository.findByCodeMarche(codeMarche);
        if (Marche == null) {
            new IllegalStateException("Marche à supprimer n'existe pas");
        }
        mRepository.delete(Marche);
        return "Marche supprimé avec succèss";
    }

}
