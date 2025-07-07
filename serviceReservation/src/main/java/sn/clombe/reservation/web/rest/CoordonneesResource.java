package sn.clombe.reservation.web.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import sn.clombe.reservation.repository.CoordonneesRepository;
import sn.clombe.reservation.service.CoordonneesService;
import sn.clombe.reservation.service.dto.CoordonneesDTO;
import sn.clombe.reservation.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.clombe.reservation.domain.Coordonnees}.
 */
@RestController
@RequestMapping("/api/coordonnees")
public class CoordonneesResource {

    private static final Logger LOG = LoggerFactory.getLogger(CoordonneesResource.class);

    private static final String ENTITY_NAME = "serviceReservationCoordonnees";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CoordonneesService coordonneesService;

    private final CoordonneesRepository coordonneesRepository;

    public CoordonneesResource(CoordonneesService coordonneesService, CoordonneesRepository coordonneesRepository) {
        this.coordonneesService = coordonneesService;
        this.coordonneesRepository = coordonneesRepository;
    }

    /**
     * {@code POST  /coordonnees} : Create a new coordonnees.
     *
     * @param coordonneesDTO the coordonneesDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new coordonneesDTO, or with status {@code 400 (Bad Request)} if the coordonnees has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CoordonneesDTO> createCoordonnees(@RequestBody CoordonneesDTO coordonneesDTO) throws URISyntaxException {
        LOG.debug("REST request to save Coordonnees : {}", coordonneesDTO);
        if (coordonneesDTO.getId() != null) {
            throw new BadRequestAlertException("A new coordonnees cannot already have an ID", ENTITY_NAME, "idexists");
        }
        coordonneesDTO = coordonneesService.save(coordonneesDTO);
        return ResponseEntity.created(new URI("/api/coordonnees/" + coordonneesDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, coordonneesDTO.getId().toString()))
            .body(coordonneesDTO);
    }

    /**
     * {@code PUT  /coordonnees/:id} : Updates an existing coordonnees.
     *
     * @param id the id of the coordonneesDTO to save.
     * @param coordonneesDTO the coordonneesDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated coordonneesDTO,
     * or with status {@code 400 (Bad Request)} if the coordonneesDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the coordonneesDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CoordonneesDTO> updateCoordonnees(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody CoordonneesDTO coordonneesDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Coordonnees : {}, {}", id, coordonneesDTO);
        if (coordonneesDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, coordonneesDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!coordonneesRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        coordonneesDTO = coordonneesService.update(coordonneesDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, coordonneesDTO.getId().toString()))
            .body(coordonneesDTO);
    }

    /**
     * {@code PATCH  /coordonnees/:id} : Partial updates given fields of an existing coordonnees, field will ignore if it is null
     *
     * @param id the id of the coordonneesDTO to save.
     * @param coordonneesDTO the coordonneesDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated coordonneesDTO,
     * or with status {@code 400 (Bad Request)} if the coordonneesDTO is not valid,
     * or with status {@code 404 (Not Found)} if the coordonneesDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the coordonneesDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CoordonneesDTO> partialUpdateCoordonnees(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody CoordonneesDTO coordonneesDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Coordonnees partially : {}, {}", id, coordonneesDTO);
        if (coordonneesDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, coordonneesDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!coordonneesRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CoordonneesDTO> result = coordonneesService.partialUpdate(coordonneesDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, coordonneesDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /coordonnees} : get all the coordonnees.
     *
     * @param pageable the pagination information.
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of coordonnees in body.
     */
    @GetMapping("")
    public ResponseEntity<List<CoordonneesDTO>> getAllCoordonnees(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "filter", required = false) String filter
    ) {
        if ("zone-is-null".equals(filter)) {
            LOG.debug("REST request to get all Coordonneess where zone is null");
            return new ResponseEntity<>(coordonneesService.findAllWhereZoneIsNull(), HttpStatus.OK);
        }
        LOG.debug("REST request to get a page of Coordonnees");
        Page<CoordonneesDTO> page = coordonneesService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /coordonnees/:id} : get the "id" coordonnees.
     *
     * @param id the id of the coordonneesDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the coordonneesDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CoordonneesDTO> getCoordonnees(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Coordonnees : {}", id);
        Optional<CoordonneesDTO> coordonneesDTO = coordonneesService.findOne(id);
        return ResponseUtil.wrapOrNotFound(coordonneesDTO);
    }

    /**
     * {@code DELETE  /coordonnees/:id} : delete the "id" coordonnees.
     *
     * @param id the id of the coordonneesDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoordonnees(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Coordonnees : {}", id);
        coordonneesService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
