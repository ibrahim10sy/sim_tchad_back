package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import sim.SimTchad.model.TypeMarche;

public interface TypeMarcheRepository extends JpaRepository<TypeMarche, Long> {
    
    TypeMarche findByIdTypeMarche(Long idTypeMarche);

    TypeMarche findByLibelle(String libelle);

    TypeMarche findByCodeTypeMarche(String codeTypeMarche);
    
    
      @Query("SELECT COALESCE(MAX(e.idTypeMarche), 0) FROM TypeMarche e")
    Long findMaxIdTypeMarche();
}
