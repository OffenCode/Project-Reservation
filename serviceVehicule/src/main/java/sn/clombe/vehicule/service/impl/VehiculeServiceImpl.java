package sn.clombe.vehicule.service.impl;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.clombe.vehicule.domain.Vehicule;
import sn.clombe.vehicule.repository.VehiculeRepository;
import sn.clombe.vehicule.service.VehiculeService;
import sn.clombe.vehicule.service.dto.VehiculeDTO;
import sn.clombe.vehicule.service.mapper.VehiculeMapper;

/**
 * Service Implementation for managing {@link sn.clombe.vehicule.domain.Vehicule}.
 */
@Service
@Transactional
public class VehiculeServiceImpl implements VehiculeService {

    private static final Logger LOG = LoggerFactory.getLogger(VehiculeServiceImpl.class);

    private final VehiculeRepository vehiculeRepository;

    private final VehiculeMapper vehiculeMapper;

    public VehiculeServiceImpl(VehiculeRepository vehiculeRepository, VehiculeMapper vehiculeMapper) {
        this.vehiculeRepository = vehiculeRepository;
        this.vehiculeMapper = vehiculeMapper;
    }

    @Override
    public VehiculeDTO save(VehiculeDTO vehiculeDTO) {
        LOG.debug("Request to save Vehicule : {}", vehiculeDTO);
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        vehicule = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public VehiculeDTO update(VehiculeDTO vehiculeDTO) {
        LOG.debug("Request to update Vehicule : {}", vehiculeDTO);
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDTO);
        vehicule = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public Optional<VehiculeDTO> partialUpdate(VehiculeDTO vehiculeDTO) {
        LOG.debug("Request to partially update Vehicule : {}", vehiculeDTO);

        return vehiculeRepository
            .findById(vehiculeDTO.getId())
            .map(existingVehicule -> {
                vehiculeMapper.partialUpdate(existingVehicule, vehiculeDTO);

                return existingVehicule;
            })
            .map(vehiculeRepository::save)
            .map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Vehicules");
        return vehiculeRepository.findAll(pageable).map(vehiculeMapper::toDto);
    }

    /**
     *  Get all the vehicules where Camion is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAllWhereCamionIsNull() {
        LOG.debug("Request to get all vehicules where Camion is null");
        return StreamSupport.stream(vehiculeRepository.findAll().spliterator(), false)
            .filter(vehicule -> vehicule.getCamion() == null)
            .map(vehiculeMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VehiculeDTO> findOne(Long id) {
        LOG.debug("Request to get Vehicule : {}", id);
        return vehiculeRepository.findById(id).map(vehiculeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Vehicule : {}", id);
        vehiculeRepository.deleteById(id);
    }
}
