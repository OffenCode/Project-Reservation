package sn.clombe.vehicule.service.impl;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.clombe.vehicule.domain.Camion;
import sn.clombe.vehicule.repository.CamionRepository;
import sn.clombe.vehicule.service.CamionService;
import sn.clombe.vehicule.service.dto.CamionDTO;
import sn.clombe.vehicule.service.mapper.CamionMapper;

/**
 * Service Implementation for managing {@link sn.clombe.vehicule.domain.Camion}.
 */
@Service
@Transactional
public class CamionServiceImpl implements CamionService {

    private static final Logger LOG = LoggerFactory.getLogger(CamionServiceImpl.class);

    private final CamionRepository camionRepository;

    private final CamionMapper camionMapper;

    public CamionServiceImpl(CamionRepository camionRepository, CamionMapper camionMapper) {
        this.camionRepository = camionRepository;
        this.camionMapper = camionMapper;
    }

    @Override
    public CamionDTO save(CamionDTO camionDTO) {
        LOG.debug("Request to save Camion : {}", camionDTO);
        Camion camion = camionMapper.toEntity(camionDTO);
        camion = camionRepository.save(camion);
        return camionMapper.toDto(camion);
    }

    @Override
    public CamionDTO update(CamionDTO camionDTO) {
        LOG.debug("Request to update Camion : {}", camionDTO);
        Camion camion = camionMapper.toEntity(camionDTO);
        camion = camionRepository.save(camion);
        return camionMapper.toDto(camion);
    }

    @Override
    public Optional<CamionDTO> partialUpdate(CamionDTO camionDTO) {
        LOG.debug("Request to partially update Camion : {}", camionDTO);

        return camionRepository
            .findById(camionDTO.getId())
            .map(existingCamion -> {
                camionMapper.partialUpdate(existingCamion, camionDTO);

                return existingCamion;
            })
            .map(camionRepository::save)
            .map(camionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CamionDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Camions");
        return camionRepository.findAll(pageable).map(camionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CamionDTO> findOne(Long id) {
        LOG.debug("Request to get Camion : {}", id);
        return camionRepository.findById(id).map(camionMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Camion : {}", id);
        camionRepository.deleteById(id);
    }
}
