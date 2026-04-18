package sim.SimTchad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sim.SimTchad.model.Messages;

@Repository
public interface MessageRepository extends JpaRepository<Messages, Long>{

    Messages findByIdMessage(Long idMessage);
}
