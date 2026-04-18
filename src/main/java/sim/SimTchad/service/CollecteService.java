package sim.SimTchad.service;

import org.springframework.stereotype.Service;

import sim.SimTchad.model.AvantDernierPrixMarche;
import sim.SimTchad.model.AvantDerniereCollecte;
import sim.SimTchad.model.DernierPrixMarche;
import sim.SimTchad.model.DerniereCollecte;
import sim.SimTchad.repository.AvantDernierPrixMarcheRepository;
import sim.SimTchad.repository.AvantDerniereCollecteRepository;
import sim.SimTchad.repository.DernierPrixMarcheRepository;
import sim.SimTchad.repository.DerniereCollecteRepository;

import java.util.List;

@Service
public class CollecteService {

    private final DerniereCollecteRepository derniereRepo;
    private final AvantDerniereCollecteRepository avantRepo;
    private final DernierPrixMarcheRepository dernierRepo;
    private final AvantDernierPrixMarcheRepository avantPrixRepo;

    public CollecteService(
        DerniereCollecteRepository derniereRepo,
        AvantDerniereCollecteRepository avantRepo,
        DernierPrixMarcheRepository dernierRepo,
        AvantDernierPrixMarcheRepository avantPrixRepo
    ) {
        this.derniereRepo = derniereRepo;
        this.avantRepo = avantRepo;
        this.dernierRepo = dernierRepo;
        this.avantPrixRepo = avantPrixRepo;
    }

    public List<DerniereCollecte> getDernieresCollectes() {
        return derniereRepo.findAll();
    }

    public List<AvantDerniereCollecte> getAvantDernieresCollectes() {
        return avantRepo.findAll();
    }

     public List<DernierPrixMarche> getDerniersPrix() {
        return dernierRepo.findAll();
    }

    public List<AvantDernierPrixMarche> getAvantDerniersPrix() {
        return avantPrixRepo.findAll();
    }
}