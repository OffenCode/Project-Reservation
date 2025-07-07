package sn.clombe.gateway.web.rest;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.ForwardedHeaderUtils;
import reactor.core.publisher.Mono;
import sn.clombe.gateway.repository.CoordonneesRepository;
import sn.clombe.gateway.service.CoordonneesService;
import sn.clombe.gateway.service.dto.CoordonneesDTO;
import sn.clombe.gateway.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link sn.clombe.gateway.domain.Coordonnees}.
 */
@RestController
@RequestMapping("/api/coordonnees")
public class CoordonneesResource {

    private static final Logger LOG = LoggerFactory.getLogger(CoordonneesResource.class);

    private static final String ENTITY_NAME = "coordonnees";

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
    public Mono<ResponseEntity<CoordonneesDTO>> createCoordonnees(@RequestBody CoordonneesDTO coordonneesDTO) throws URISyntaxException {
        LOG.debug("REST request to save Coordonnees : {}", coordonneesDTO);
        if (coordonneesDTO.getId() != null) {
            throw new BadRequestAlertException("A new coordonnees cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return coordonneesService
            .save(coordonneesDTO)
            .map(result -> {
                try {
                    return ResponseEntity.created(new URI("/api/coordonnees/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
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
    public Mono<ResponseEntity<CoordonneesDTO>> updateCoordonnees(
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

        return coordonneesRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return coordonneesService
                    .update(coordonneesDTO)
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(result ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                            .body(result)
                    );
            });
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
    public Mono<ResponseEntity<CoordonneesDTO>> partialUpdateCoordonnees(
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

        return coordonneesRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<CoordonneesDTO> result = coordonneesService.partialUpdate(coordonneesDTO);

                return result
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(res ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, res.getId().toString()))
                            .body(res)
                    );
            });
    }

    /**
     * {@code GET  /coordonnees} : get all the coordonnees.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of coordonnees in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<CoordonneesDTO>>> getAllCoordonnees(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(name = "filter", required = false) String filter
    ) {
        if ("client-is-null".equals(filter)) {
            LOG.debug("REST request to get all Coordonneess where client is null");
            return coordonneesService.findAllWhereClientIsNull().collectList().map(ResponseEntity::ok);
        }
        LOG.debug("REST request to get a page of Coordonnees");
        return coordonneesService
            .countAll()
            .zipWith(coordonneesService.findAll(pageable).collectList())
            .map(countWithEntities ->
                ResponseEntity.ok()
                    .headers(
                        PaginationUtil.generatePaginationHttpHeaders(
                            ForwardedHeaderUtils.adaptFromForwardedHeaders(request.getURI(), request.getHeaders()),
                            new PageImpl<>(countWithEntities.getT2(), pageable, countWithEntities.getT1())
                        )
                    )
                    .body(countWithEntities.getT2())
            );
    }

    /**
     * {@code GET  /coordonnees/:id} : get the "id" coordonnees.
     *
     * @param id the id of the coordonneesDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the coordonneesDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<CoordonneesDTO>> getCoordonnees(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Coordonnees : {}", id);
        Mono<CoordonneesDTO> coordonneesDTO = coordonneesService.findOne(id);
        return ResponseUtil.wrapOrNotFound(coordonneesDTO);
    }

    /**
     * {@code DELETE  /coordonnees/:id} : delete the "id" coordonnees.
     *
     * @param id the id of the coordonneesDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteCoordonnees(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Coordonnees : {}", id);
        return coordonneesService
            .delete(id)
            .then(
                Mono.just(
                    ResponseEntity.noContent()
                        .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
                        .build()
                )
            );
    }
}
