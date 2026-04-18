package sim.SimTchad.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import sim.SimTchad.model.Province;
import sim.SimTchad.service.ProvincesService;

@RestController
@RequestMapping("/api/provinces")
public class ProvinceController {

    @Autowired
    private ProvincesService provinceService;

    // ========================= CREATION =========================
    @PostMapping
    @Operation(summary = "Créer une province")
    public ResponseEntity<Province> createProvince(@RequestBody Province province) throws Exception {
        return ResponseEntity.ok(provinceService.createprovince(province));
    }

    // ========================= MODIFICATION =========================
    @PutMapping("/{codeProvince}")
    @Operation(summary = "Modifier une province")
    public ResponseEntity<Province> updateProvince(
            @PathVariable String codeProvince,
            @RequestBody Province province
    ) throws Exception {
        return ResponseEntity.ok(provinceService.updateprovince(province, codeProvince));
    }

    // ========================= RECUPERATION =========================
    @GetMapping
    @Operation(summary = "Récupérer toutes les provinces")
    public ResponseEntity<List<Province>> getAllProvinces() {
        return ResponseEntity.ok(provinceService.getAllProvince());
    }

    @GetMapping("/{codeProvince}")
    @Operation(summary = "Récupérer une province par code")
    public ResponseEntity<Province> getProvinceById(@PathVariable String codeProvince) {
        return ResponseEntity.ok(provinceService.getId(codeProvince));
    }

    // ========================= SUPPRESSION =========================
    @DeleteMapping("/{codeProvince}")
    @Operation(summary = "Supprimer une province")
    public ResponseEntity<String> deleteProvince(@PathVariable String codeProvince) {
        return ResponseEntity.ok(provinceService.deleteByIdProvince(codeProvince));
    }
}