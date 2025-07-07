package sn.clombe.reservation.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sn.clombe.reservation.service.dto.CoordonneesDTO;

/**
 * Service Interface for managing {@link sn.clombe.reservation.domain.Coordonnees}.
 */
public interface CoordonneesService {
    /**
     * Save a coordonnees.
     *
     * @param coordonneesDTO the entity to save.
     * @return the persisted entity.
     */
    CoordonneesDTO save(CoordonneesDTO coordonneesDTO);

    /**
     * Updates a coordonnees.
     *
     * @param coordonneesDTO the entity to update.
     * @return the persisted entity.
     */
    CoordonneesDTO update(CoordonneesDTO coordonneesDTO);

    /**
     * Partially updates a coordonnees.
     *
     * @param coordonneesDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<CoordonneesDTO> partialUpdate(CoordonneesDTO coordonneesDTO);

    /**
     * Get all the coordonnees.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<CoordonneesDTO> findAll(Pageable pageable);

    /**
     * Get all the CoordonneesDTO where Zone is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<CoordonneesDTO> findAllWhereZoneIsNull();

    /**
     * Get the "id" coordonnees.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<CoordonneesDTO> findOne(Long id);

    /**
     * Delete the "id" coordonnees.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
