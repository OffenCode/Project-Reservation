package sn.clombe.gateway.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
import sn.clombe.gateway.repository.ChauffeurRepository;
import sn.clombe.gateway.service.ChauffeurService;
import sn.clombe.gateway.service.dto.ChauffeurDTO;
import sn.clombe.gateway.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link sn.clombe.gateway.domain.Chauffeur}.
 */
@RestController
@RequestMapping("/api/chauffeurs")
public class ChauffeurResource {

    private static final Logger LOG = LoggerFactory.getLogger(ChauffeurResource.class);

    private static final String ENTITY_NAME = "chauffeur";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ChauffeurService chauffeurService;

    private final ChauffeurRepository chauffeurRepository;

    public ChauffeurResource(ChauffeurService chauffeurService, ChauffeurRepository chauffeurRepository) {
        this.chauffeurService = chauffeurService;
        this.chauffeurRepository = chauffeurRepository;
    }

    /**
     * {@code POST  /chauffeurs} : Create a new chauffeur.
     *
     * @param chauffeurDTO the chauffeurDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new chauffeurDTO, or with status {@code 400 (Bad Request)} if the chauffeur has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<ChauffeurDTO>> createChauffeur(@Valid @RequestBody ChauffeurDTO chauffeurDTO) throws URISyntaxException {
        LOG.debug("REST request to save Chauffeur : {}", chauffeurDTO);
        if (chauffeurDTO.getId() != null) {
            throw new BadRequestAlertException("A new chauffeur cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return chauffeurService
            .save(chauffeurDTO)
            .map(result -> {
                try {
                    return ResponseEntity.created(new URI("/api/chauffeurs/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /chauffeurs/:id} : Updates an existing chauffeur.
     *
     * @param id the id of the chauffeurDTO to save.
     * @param chauffeurDTO the chauffeurDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chauffeurDTO,
     * or with status {@code 400 (Bad Request)} if the chauffeurDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the chauffeurDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<ChauffeurDTO>> updateChauffeur(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ChauffeurDTO chauffeurDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Chauffeur : {}, {}", id, chauffeurDTO);
        if (chauffeurDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chauffeurDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return chauffeurRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return chauffeurService
                    .update(chauffeurDTO)
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(result ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                            .body(result)
                    );
            });
    }

    /**
     * {@code PATCH  /chauffeurs/:id} : Partial updates given fields of an existing chauffeur, field will ignore if it is null
     *
     * @param id the id of the chauffeurDTO to save.
     * @param chauffeurDTO the chauffeurDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated chauffeurDTO,
     * or with status {@code 400 (Bad Request)} if the chauffeurDTO is not valid,
     * or with status {@code 404 (Not Found)} if the chauffeurDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the chauffeurDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<ChauffeurDTO>> partialUpdateChauffeur(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ChauffeurDTO chauffeurDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Chauffeur partially : {}, {}", id, chauffeurDTO);
        if (chauffeurDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, chauffeurDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return chauffeurRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<ChauffeurDTO> result = chauffeurService.partialUpdate(chauffeurDTO);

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
     * {@code GET  /chauffeurs} : get all the chauffeurs.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of chauffeurs in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<ChauffeurDTO>>> getAllChauffeurs(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of Chauffeurs");
        return chauffeurService
            .countAll()
            .zipWith(chauffeurService.findAll(pageable).collectList())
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
     * {@code GET  /chauffeurs/:id} : get the "id" chauffeur.
     *
     * @param id the id of the chauffeurDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the chauffeurDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ChauffeurDTO>> getChauffeur(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Chauffeur : {}", id);
        Mono<ChauffeurDTO> chauffeurDTO = chauffeurService.findOne(id);
        return ResponseUtil.wrapOrNotFound(chauffeurDTO);
    }

    /**
     * {@code DELETE  /chauffeurs/:id} : delete the "id" chauffeur.
     *
     * @param id the id of the chauffeurDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteChauffeur(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Chauffeur : {}", id);
        return chauffeurService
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
