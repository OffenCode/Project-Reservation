package sn.clombe.vehicule.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sn.clombe.vehicule.service.dto.VehiculeDTO;

/**
 * Service Interface for managing {@link sn.clombe.vehicule.domain.Vehicule}.
 */
public interface VehiculeService {
    /**
     * Save a vehicule.
     *
     * @param vehiculeDTO the entity to save.
     * @return the persisted entity.
     */
    VehiculeDTO save(VehiculeDTO vehiculeDTO);

    /**
     * Updates a vehicule.
     *
     * @param vehiculeDTO the entity to update.
     * @return the persisted entity.
     */
    VehiculeDTO update(VehiculeDTO vehiculeDTO);

    /**
     * Partially updates a vehicule.
     *
     * @param vehiculeDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<VehiculeDTO> partialUpdate(VehiculeDTO vehiculeDTO);

    /**
     * Get all the vehicules.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<VehiculeDTO> findAll(Pageable pageable);

    /**
     * Get all the VehiculeDTO where Camion is {@code null}.
     *
     * @return the {@link List} of entities.
     */
    List<VehiculeDTO> findAllWhereCamionIsNull();

    /**
     * Get the "id" vehicule.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<VehiculeDTO> findOne(Long id);

    /**
     * Delete the "id" vehicule.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
