package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Province;

@Repository
public interface ProvinceRepository extends JpaRepository<Province,Long> {

    Province findByNom(String nom);

    Province findByCodeProvince(String CodeProvince);
    
    
      @Query("SELECT COALESCE(MAX(e.idProvince), 1) FROM Province e")
    Long findMaxIdProvince();
    
}
