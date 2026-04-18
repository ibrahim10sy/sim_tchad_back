package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Enqueteur;

@Repository
public interface EnqueteurRepository extends JpaRepository<Enqueteur, Long> {

    Enqueteur findByIdEnqueteur(Long id);

    Enqueteur findByEmail(String email);

    Enqueteur findByWhatsApp(String whatsApp);
    Enqueteur findByCodeEnqueteur(String code);
    
    @Query("SELECT COALESCE(MAX(e.idEnqueteur), 0) FROM Enqueteur e")
    Long findMaxIdEnqueteur();
}
