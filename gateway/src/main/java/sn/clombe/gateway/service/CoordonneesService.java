package sn.clombe.gateway.service;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.service.dto.CoordonneesDTO;

/**
 * Service Interface for managing {@link sn.clombe.gateway.domain.Coordonnees}.
 */
public interface CoordonneesService {
    /**
     * Save a coordonnees.
     *
     * @param coordonneesDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<CoordonneesDTO> save(CoordonneesDTO coordonneesDTO);

    /**
     * Updates a coordonnees.
     *
     * @param coordonneesDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<CoordonneesDTO> update(CoordonneesDTO coordonneesDTO);

    /**
     * Partially updates a coordonnees.
     *
     * @param coordonneesDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<CoordonneesDTO> partialUpdate(CoordonneesDTO coordonneesDTO);

    /**
     * Get all the coordonnees.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<CoordonneesDTO> findAll(Pageable pageable);

    /**
     * Get all the CoordonneesDTO where Client is {@code null}.
     *
     * @return the {@link Flux} of entities.
     */
    Flux<CoordonneesDTO> findAllWhereClientIsNull();

    /**
     * Returns the number of coordonnees available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" coordonnees.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<CoordonneesDTO> findOne(Long id);

    /**
     * Delete the "id" coordonnees.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
