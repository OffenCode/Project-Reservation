package sn.clombe.gateway.service;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.service.dto.ChauffeurDTO;

/**
 * Service Interface for managing {@link sn.clombe.gateway.domain.Chauffeur}.
 */
public interface ChauffeurService {
    /**
     * Save a chauffeur.
     *
     * @param chauffeurDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ChauffeurDTO> save(ChauffeurDTO chauffeurDTO);

    /**
     * Updates a chauffeur.
     *
     * @param chauffeurDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ChauffeurDTO> update(ChauffeurDTO chauffeurDTO);

    /**
     * Partially updates a chauffeur.
     *
     * @param chauffeurDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ChauffeurDTO> partialUpdate(ChauffeurDTO chauffeurDTO);

    /**
     * Get all the chauffeurs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ChauffeurDTO> findAll(Pageable pageable);

    /**
     * Get all the chauffeurs with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ChauffeurDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Returns the number of chauffeurs available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" chauffeur.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ChauffeurDTO> findOne(Long id);

    /**
     * Delete the "id" chauffeur.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
