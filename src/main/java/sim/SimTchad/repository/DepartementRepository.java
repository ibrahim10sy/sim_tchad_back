package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import sim.SimTchad.model.Departement;

public interface DepartementRepository extends JpaRepository<Departement,Long> {

    Departement findByNom(String nom);
    
    List<Departement> findByProvinceIdProvince(Long id);

    Departement findByCodeDepartement(String codeDepartement);
    
    @Query("SELECT COALESCE(MAX(e.idDepartement), 0) FROM Departement e")
    Long findMaxIdDepartement();

    List<Departement> findByProvinceCodeProvince(String code);

    Departement findByIdDepartement(Long idDepartement);
}
