package sn.clombe.gateway.service;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.service.dto.ProprietaireDTO;

/**
 * Service Interface for managing {@link sn.clombe.gateway.domain.Proprietaire}.
 */
public interface ProprietaireService {
    /**
     * Save a proprietaire.
     *
     * @param proprietaireDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ProprietaireDTO> save(ProprietaireDTO proprietaireDTO);

    /**
     * Updates a proprietaire.
     *
     * @param proprietaireDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ProprietaireDTO> update(ProprietaireDTO proprietaireDTO);

    /**
     * Partially updates a proprietaire.
     *
     * @param proprietaireDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ProprietaireDTO> partialUpdate(ProprietaireDTO proprietaireDTO);

    /**
     * Get all the proprietaires.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ProprietaireDTO> findAll(Pageable pageable);

    /**
     * Get all the proprietaires with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ProprietaireDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Returns the number of proprietaires available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" proprietaire.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ProprietaireDTO> findOne(Long id);

    /**
     * Delete the "id" proprietaire.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
