package sn.clombe.gateway.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.repository.ChauffeurRepository;
import sn.clombe.gateway.service.ChauffeurService;
import sn.clombe.gateway.service.dto.ChauffeurDTO;
import sn.clombe.gateway.service.mapper.ChauffeurMapper;

/**
 * Service Implementation for managing {@link sn.clombe.gateway.domain.Chauffeur}.
 */
@Service
@Transactional
public class ChauffeurServiceImpl implements ChauffeurService {

    private static final Logger LOG = LoggerFactory.getLogger(ChauffeurServiceImpl.class);

    private final ChauffeurRepository chauffeurRepository;

    private final ChauffeurMapper chauffeurMapper;

    public ChauffeurServiceImpl(ChauffeurRepository chauffeurRepository, ChauffeurMapper chauffeurMapper) {
        this.chauffeurRepository = chauffeurRepository;
        this.chauffeurMapper = chauffeurMapper;
    }

    @Override
    public Mono<ChauffeurDTO> save(ChauffeurDTO chauffeurDTO) {
        LOG.debug("Request to save Chauffeur : {}", chauffeurDTO);
        return chauffeurRepository.save(chauffeurMapper.toEntity(chauffeurDTO)).map(chauffeurMapper::toDto);
    }

    @Override
    public Mono<ChauffeurDTO> update(ChauffeurDTO chauffeurDTO) {
        LOG.debug("Request to update Chauffeur : {}", chauffeurDTO);
        return chauffeurRepository.save(chauffeurMapper.toEntity(chauffeurDTO)).map(chauffeurMapper::toDto);
    }

    @Override
    public Mono<ChauffeurDTO> partialUpdate(ChauffeurDTO chauffeurDTO) {
        LOG.debug("Request to partially update Chauffeur : {}", chauffeurDTO);

        return chauffeurRepository
            .findById(chauffeurDTO.getId())
            .map(existingChauffeur -> {
                chauffeurMapper.partialUpdate(existingChauffeur, chauffeurDTO);

                return existingChauffeur;
            })
            .flatMap(chauffeurRepository::save)
            .map(chauffeurMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ChauffeurDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Chauffeurs");
        return chauffeurRepository.findAllBy(pageable).map(chauffeurMapper::toDto);
    }

    public Flux<ChauffeurDTO> findAllWithEagerRelationships(Pageable pageable) {
        return chauffeurRepository.findAllWithEagerRelationships(pageable).map(chauffeurMapper::toDto);
    }

    public Mono<Long> countAll() {
        return chauffeurRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ChauffeurDTO> findOne(Long id) {
        LOG.debug("Request to get Chauffeur : {}", id);
        return chauffeurRepository.findOneWithEagerRelationships(id).map(chauffeurMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Chauffeur : {}", id);
        return chauffeurRepository.deleteById(id);
    }
}
