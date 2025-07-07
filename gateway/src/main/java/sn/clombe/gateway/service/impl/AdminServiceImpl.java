package sn.clombe.gateway.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.repository.AdminRepository;
import sn.clombe.gateway.service.AdminService;
import sn.clombe.gateway.service.dto.AdminDTO;
import sn.clombe.gateway.service.mapper.AdminMapper;

/**
 * Service Implementation for managing {@link sn.clombe.gateway.domain.Admin}.
 */
@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private static final Logger LOG = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final AdminRepository adminRepository;

    private final AdminMapper adminMapper;

    public AdminServiceImpl(AdminRepository adminRepository, AdminMapper adminMapper) {
        this.adminRepository = adminRepository;
        this.adminMapper = adminMapper;
    }

    @Override
    public Mono<AdminDTO> save(AdminDTO adminDTO) {
        LOG.debug("Request to save Admin : {}", adminDTO);
        return adminRepository.save(adminMapper.toEntity(adminDTO)).map(adminMapper::toDto);
    }

    @Override
    public Mono<AdminDTO> update(AdminDTO adminDTO) {
        LOG.debug("Request to update Admin : {}", adminDTO);
        return adminRepository.save(adminMapper.toEntity(adminDTO)).map(adminMapper::toDto);
    }

    @Override
    public Mono<AdminDTO> partialUpdate(AdminDTO adminDTO) {
        LOG.debug("Request to partially update Admin : {}", adminDTO);

        return adminRepository
            .findById(adminDTO.getId())
            .map(existingAdmin -> {
                adminMapper.partialUpdate(existingAdmin, adminDTO);

                return existingAdmin;
            })
            .flatMap(adminRepository::save)
            .map(adminMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<AdminDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Admins");
        return adminRepository.findAllBy(pageable).map(adminMapper::toDto);
    }

    public Flux<AdminDTO> findAllWithEagerRelationships(Pageable pageable) {
        return adminRepository.findAllWithEagerRelationships(pageable).map(adminMapper::toDto);
    }

    public Mono<Long> countAll() {
        return adminRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<AdminDTO> findOne(Long id) {
        LOG.debug("Request to get Admin : {}", id);
        return adminRepository.findOneWithEagerRelationships(id).map(adminMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Admin : {}", id);
        return adminRepository.deleteById(id);
    }
}
