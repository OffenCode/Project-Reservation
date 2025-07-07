package sn.clombe.gateway.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.repository.ProprietaireRepository;
import sn.clombe.gateway.service.ProprietaireService;
import sn.clombe.gateway.service.dto.ProprietaireDTO;
import sn.clombe.gateway.service.mapper.ProprietaireMapper;

/**
 * Service Implementation for managing {@link sn.clombe.gateway.domain.Proprietaire}.
 */
@Service
@Transactional
public class ProprietaireServiceImpl implements ProprietaireService {

    private static final Logger LOG = LoggerFactory.getLogger(ProprietaireServiceImpl.class);

    private final ProprietaireRepository proprietaireRepository;

    private final ProprietaireMapper proprietaireMapper;

    public ProprietaireServiceImpl(ProprietaireRepository proprietaireRepository, ProprietaireMapper proprietaireMapper) {
        this.proprietaireRepository = proprietaireRepository;
        this.proprietaireMapper = proprietaireMapper;
    }

    @Override
    public Mono<ProprietaireDTO> save(ProprietaireDTO proprietaireDTO) {
        LOG.debug("Request to save Proprietaire : {}", proprietaireDTO);
        return proprietaireRepository.save(proprietaireMapper.toEntity(proprietaireDTO)).map(proprietaireMapper::toDto);
    }

    @Override
    public Mono<ProprietaireDTO> update(ProprietaireDTO proprietaireDTO) {
        LOG.debug("Request to update Proprietaire : {}", proprietaireDTO);
        return proprietaireRepository.save(proprietaireMapper.toEntity(proprietaireDTO)).map(proprietaireMapper::toDto);
    }

    @Override
    public Mono<ProprietaireDTO> partialUpdate(ProprietaireDTO proprietaireDTO) {
        LOG.debug("Request to partially update Proprietaire : {}", proprietaireDTO);

        return proprietaireRepository
            .findById(proprietaireDTO.getId())
            .map(existingProprietaire -> {
                proprietaireMapper.partialUpdate(existingProprietaire, proprietaireDTO);

                return existingProprietaire;
            })
            .flatMap(proprietaireRepository::save)
            .map(proprietaireMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ProprietaireDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Proprietaires");
        return proprietaireRepository.findAllBy(pageable).map(proprietaireMapper::toDto);
    }

    public Flux<ProprietaireDTO> findAllWithEagerRelationships(Pageable pageable) {
        return proprietaireRepository.findAllWithEagerRelationships(pageable).map(proprietaireMapper::toDto);
    }

    public Mono<Long> countAll() {
        return proprietaireRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ProprietaireDTO> findOne(Long id) {
        LOG.debug("Request to get Proprietaire : {}", id);
        return proprietaireRepository.findOneWithEagerRelationships(id).map(proprietaireMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Proprietaire : {}", id);
        return proprietaireRepository.deleteById(id);
    }
}
