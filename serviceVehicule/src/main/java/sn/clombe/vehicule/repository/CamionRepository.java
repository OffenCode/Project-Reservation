package sn.clombe.vehicule.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import sn.clombe.vehicule.domain.Camion;

/**
 * Spring Data JPA repository for the Camion entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CamionRepository extends JpaRepository<Camion, Long> {}
