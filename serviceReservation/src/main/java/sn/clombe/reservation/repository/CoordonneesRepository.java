package sn.clombe.reservation.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import sn.clombe.reservation.domain.Coordonnees;

/**
 * Spring Data JPA repository for the Coordonnees entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CoordonneesRepository extends JpaRepository<Coordonnees, Long> {}
