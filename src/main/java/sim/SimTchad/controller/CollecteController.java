package sim.SimTchad.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.AvantDernierPrixMarche;
import sim.SimTchad.model.AvantDerniereCollecte;
import sim.SimTchad.model.DernierPrixMarche;
import sim.SimTchad.model.DerniereCollecte;
import sim.SimTchad.service.CollecteService;

@RestController
@RequestMapping("/api/collecte")
public class CollecteController {
    
    private final CollecteService service;

    public CollecteController(CollecteService service) {
        this.service = service;
    }

    // 🔹 Dernières collectes
    @GetMapping("/derniere")
     @Operation(summary = "Derniere collecte")
    public List<DerniereCollecte> getDernieresCollectes() {
        return service.getDernieresCollectes();
    }

    // 🔹 Avant dernières collectes
    @GetMapping("/avant-derniere")
    @Operation(summary = "Avant derniere collecte")
    public List<AvantDerniereCollecte> getAvantDernieresCollectes() {
        return service.getAvantDernieresCollectes();
    }

      @GetMapping("/dernier-collecte")
      @Operation(summary = "Dernier prix marche")
    public List<DernierPrixMarche> getDerniersPrix() {
        return service.getDerniersPrix();
    }

    // 🔹 Avant derniers prix
    @GetMapping("/avant-dernier-prix")
    @Operation(summary = "Avant dernier collecte prix")
    public List<AvantDernierPrixMarche> getAvantDerniersPrix() {
        return service.getAvantDerniersPrix();
    }
}
