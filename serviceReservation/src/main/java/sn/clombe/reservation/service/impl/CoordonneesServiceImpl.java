package sn.clombe.reservation.service.impl;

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
import sn.clombe.reservation.domain.Coordonnees;
import sn.clombe.reservation.repository.CoordonneesRepository;
import sn.clombe.reservation.service.CoordonneesService;
import sn.clombe.reservation.service.dto.CoordonneesDTO;
import sn.clombe.reservation.service.mapper.CoordonneesMapper;

/**
 * Service Implementation for managing {@link sn.clombe.reservation.domain.Coordonnees}.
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
    public CoordonneesDTO save(CoordonneesDTO coordonneesDTO) {
        LOG.debug("Request to save Coordonnees : {}", coordonneesDTO);
        Coordonnees coordonnees = coordonneesMapper.toEntity(coordonneesDTO);
        coordonnees = coordonneesRepository.save(coordonnees);
        return coordonneesMapper.toDto(coordonnees);
    }

    @Override
    public CoordonneesDTO update(CoordonneesDTO coordonneesDTO) {
        LOG.debug("Request to update Coordonnees : {}", coordonneesDTO);
        Coordonnees coordonnees = coordonneesMapper.toEntity(coordonneesDTO);
        coordonnees = coordonneesRepository.save(coordonnees);
        return coordonneesMapper.toDto(coordonnees);
    }

    @Override
    public Optional<CoordonneesDTO> partialUpdate(CoordonneesDTO coordonneesDTO) {
        LOG.debug("Request to partially update Coordonnees : {}", coordonneesDTO);

        return coordonneesRepository
            .findById(coordonneesDTO.getId())
            .map(existingCoordonnees -> {
                coordonneesMapper.partialUpdate(existingCoordonnees, coordonneesDTO);

                return existingCoordonnees;
            })
            .map(coordonneesRepository::save)
            .map(coordonneesMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CoordonneesDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Coordonnees");
        return coordonneesRepository.findAll(pageable).map(coordonneesMapper::toDto);
    }

    /**
     *  Get all the coordonnees where Zone is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<CoordonneesDTO> findAllWhereZoneIsNull() {
        LOG.debug("Request to get all coordonnees where Zone is null");
        return StreamSupport.stream(coordonneesRepository.findAll().spliterator(), false)
            .filter(coordonnees -> coordonnees.getZone() == null)
            .map(coordonneesMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CoordonneesDTO> findOne(Long id) {
        LOG.debug("Request to get Coordonnees : {}", id);
        return coordonneesRepository.findById(id).map(coordonneesMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Coordonnees : {}", id);
        coordonneesRepository.deleteById(id);
    }
}
