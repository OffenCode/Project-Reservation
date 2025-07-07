package sn.clombe.vehicule.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import sn.clombe.vehicule.domain.Coordonnees;

/**
 * Spring Data JPA repository for the Coordonnees entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CoordonneesRepository extends JpaRepository<Coordonnees, Long> {}
