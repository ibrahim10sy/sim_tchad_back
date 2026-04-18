package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Personnel;

@Repository
public interface PersonnelRepository extends JpaRepository<Personnel,Long> {

    Personnel findByEmail(String email);

    Personnel findByCodePersonnel(String codePersonnel);
    
    
      @Query("SELECT COALESCE(MAX(e.idPersonnel), 0) FROM Personnel e")
    Long findMaxIdPersonnel();
}
