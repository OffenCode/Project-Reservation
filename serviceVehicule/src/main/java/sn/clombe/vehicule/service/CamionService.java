package sn.clombe.vehicule.service;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sn.clombe.vehicule.service.dto.CamionDTO;

/**
 * Service Interface for managing {@link sn.clombe.vehicule.domain.Camion}.
 */
public interface CamionService {
    /**
     * Save a camion.
     *
     * @param camionDTO the entity to save.
     * @return the persisted entity.
     */
    CamionDTO save(CamionDTO camionDTO);

    /**
     * Updates a camion.
     *
     * @param camionDTO the entity to update.
     * @return the persisted entity.
     */
    CamionDTO update(CamionDTO camionDTO);

    /**
     * Partially updates a camion.
     *
     * @param camionDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<CamionDTO> partialUpdate(CamionDTO camionDTO);

    /**
     * Get all the camions.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<CamionDTO> findAll(Pageable pageable);

    /**
     * Get the "id" camion.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<CamionDTO> findOne(Long id);

    /**
     * Delete the "id" camion.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
