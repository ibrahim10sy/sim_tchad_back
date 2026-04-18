package sim.SimTchad.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Correspondant;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface CorrespondantRepository extends JpaRepository<Correspondant, Long> {

    @Query(value = "SELECT DISTINCT Telephone " +
               "FROM correspondant " +
               "LIMIT 10",
       nativeQuery = true)
    List<String> findDistinctPhoneNumbers();

    @Query(
    value = "SELECT DISTINCT contact " +
            "FROM correspondant " +
            "WHERE region = :region",
    nativeQuery = true
    )
    List<String> findDistinctPhoneNumbersByRegion(@Param("region") String region);

}
