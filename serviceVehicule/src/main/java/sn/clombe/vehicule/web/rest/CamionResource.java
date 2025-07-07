package sn.clombe.vehicule.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import sn.clombe.vehicule.repository.CamionRepository;
import sn.clombe.vehicule.service.CamionService;
import sn.clombe.vehicule.service.dto.CamionDTO;
import sn.clombe.vehicule.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.clombe.vehicule.domain.Camion}.
 */
@RestController
@RequestMapping("/api/camions")
public class CamionResource {

    private static final Logger LOG = LoggerFactory.getLogger(CamionResource.class);

    private static final String ENTITY_NAME = "serviceVehiculeCamion";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CamionService camionService;

    private final CamionRepository camionRepository;

    public CamionResource(CamionService camionService, CamionRepository camionRepository) {
        this.camionService = camionService;
        this.camionRepository = camionRepository;
    }

    /**
     * {@code POST  /camions} : Create a new camion.
     *
     * @param camionDTO the camionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new camionDTO, or with status {@code 400 (Bad Request)} if the camion has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CamionDTO> createCamion(@Valid @RequestBody CamionDTO camionDTO) throws URISyntaxException {
        LOG.debug("REST request to save Camion : {}", camionDTO);
        if (camionDTO.getId() != null) {
            throw new BadRequestAlertException("A new camion cannot already have an ID", ENTITY_NAME, "idexists");
        }
        camionDTO = camionService.save(camionDTO);
        return ResponseEntity.created(new URI("/api/camions/" + camionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, camionDTO.getId().toString()))
            .body(camionDTO);
    }

    /**
     * {@code PUT  /camions/:id} : Updates an existing camion.
     *
     * @param id the id of the camionDTO to save.
     * @param camionDTO the camionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated camionDTO,
     * or with status {@code 400 (Bad Request)} if the camionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the camionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CamionDTO> updateCamion(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CamionDTO camionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Camion : {}, {}", id, camionDTO);
        if (camionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, camionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!camionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        camionDTO = camionService.update(camionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, camionDTO.getId().toString()))
            .body(camionDTO);
    }

    /**
     * {@code PATCH  /camions/:id} : Partial updates given fields of an existing camion, field will ignore if it is null
     *
     * @param id the id of the camionDTO to save.
     * @param camionDTO the camionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated camionDTO,
     * or with status {@code 400 (Bad Request)} if the camionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the camionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the camionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CamionDTO> partialUpdateCamion(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CamionDTO camionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Camion partially : {}, {}", id, camionDTO);
        if (camionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, camionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!camionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CamionDTO> result = camionService.partialUpdate(camionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, camionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /camions} : get all the camions.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of camions in body.
     */
    @GetMapping("")
    public ResponseEntity<List<CamionDTO>> getAllCamions(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of Camions");
        Page<CamionDTO> page = camionService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /camions/:id} : get the "id" camion.
     *
     * @param id the id of the camionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the camionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CamionDTO> getCamion(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Camion : {}", id);
        Optional<CamionDTO> camionDTO = camionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(camionDTO);
    }

    /**
     * {@code DELETE  /camions/:id} : delete the "id" camion.
     *
     * @param id the id of the camionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCamion(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Camion : {}", id);
        camionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
