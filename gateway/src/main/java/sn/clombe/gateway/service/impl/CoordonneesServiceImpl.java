package sn.clombe.gateway.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.repository.CoordonneesRepository;
import sn.clombe.gateway.service.CoordonneesService;
import sn.clombe.gateway.service.dto.CoordonneesDTO;
import sn.clombe.gateway.service.mapper.CoordonneesMapper;

/**
 * Service Implementation for managing {@link sn.clombe.gateway.domain.Coordonnees}.
 */
@Service
@Transactional
public class CoordonneesServiceImpl implements CoordonneesService {

    private static final Logger LOG = LoggerFactory.getLogger(CoordonneesServiceImpl.class);

    private final CoordonneesRepository coordonneesRepository;

    private final CoordonneesMapper coordonneesMapper;

    public CoordonneesServiceImpl(CoordonneesRepository coordonneesRepository, CoordonneesMapper coordonneesMapper) {
        this.coordonneesRepository = coordonneesRepository;
        this.coordonneesMapper = coordonneesMapper;
    }

    @Override
    public Mono<CoordonneesDTO> save(CoordonneesDTO coordonneesDTO) {
        LOG.debug("Request to save Coordonnees : {}", coordonneesDTO);
        return coordonneesRepository.save(coordonneesMapper.toEntity(coordonneesDTO)).map(coordonneesMapper::toDto);
    }

    @Override
    public Mono<CoordonneesDTO> update(CoordonneesDTO coordonneesDTO) {
        LOG.debug("Request to update Coordonnees : {}", coordonneesDTO);
        return coordonneesRepository.save(coordonneesMapper.toEntity(coordonneesDTO)).map(coordonneesMapper::toDto);
    }

    @Override
    public Mono<CoordonneesDTO> partialUpdate(CoordonneesDTO coordonneesDTO) {
        LOG.debug("Request to partially update Coordonnees : {}", coordonneesDTO);

        return coordonneesRepository
            .findById(coordonneesDTO.getId())
            .map(existingCoordonnees -> {
                coordonneesMapper.partialUpdate(existingCoordonnees, coordonneesDTO);

                return existingCoordonnees;
            })
            .flatMap(coordonneesRepository::save)
            .map(coordonneesMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<CoordonneesDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Coordonnees");
        return coordonneesRepository.findAllBy(pageable).map(coordonneesMapper::toDto);
    }

    /**
     *  Get all the coordonnees where Client is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<CoordonneesDTO> findAllWhereClientIsNull() {
        LOG.debug("Request to get all coordonnees where Client is null");
        return coordonneesRepository.findAllWhereClientIsNull().map(coordonneesMapper::toDto);
    }

    public Mono<Long> countAll() {
        return coordonneesRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<CoordonneesDTO> findOne(Long id) {
        LOG.debug("Request to get Coordonnees : {}", id);
        return coordonneesRepository.findById(id).map(coordonneesMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Coordonnees : {}", id);
        return coordonneesRepository.deleteById(id);
    }
}
