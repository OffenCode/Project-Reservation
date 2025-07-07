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
import sn.clombe.gateway.repository.ProprietaireRepository;
import sn.clombe.gateway.service.ProprietaireService;
import sn.clombe.gateway.service.dto.ProprietaireDTO;
import sn.clombe.gateway.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link sn.clombe.gateway.domain.Proprietaire}.
 */
@RestController
@RequestMapping("/api/proprietaires")
public class ProprietaireResource {

    private static final Logger LOG = LoggerFactory.getLogger(ProprietaireResource.class);

    private static final String ENTITY_NAME = "proprietaire";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ProprietaireService proprietaireService;

    private final ProprietaireRepository proprietaireRepository;

    public ProprietaireResource(ProprietaireService proprietaireService, ProprietaireRepository proprietaireRepository) {
        this.proprietaireService = proprietaireService;
        this.proprietaireRepository = proprietaireRepository;
    }

    /**
     * {@code POST  /proprietaires} : Create a new proprietaire.
     *
     * @param proprietaireDTO the proprietaireDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new proprietaireDTO, or with status {@code 400 (Bad Request)} if the proprietaire has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<ProprietaireDTO>> createProprietaire(@Valid @RequestBody ProprietaireDTO proprietaireDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save Proprietaire : {}", proprietaireDTO);
        if (proprietaireDTO.getId() != null) {
            throw new BadRequestAlertException("A new proprietaire cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return proprietaireService
            .save(proprietaireDTO)
            .map(result -> {
                try {
                    return ResponseEntity.created(new URI("/api/proprietaires/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /proprietaires/:id} : Updates an existing proprietaire.
     *
     * @param id the id of the proprietaireDTO to save.
     * @param proprietaireDTO the proprietaireDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated proprietaireDTO,
     * or with status {@code 400 (Bad Request)} if the proprietaireDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the proprietaireDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<ProprietaireDTO>> updateProprietaire(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ProprietaireDTO proprietaireDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Proprietaire : {}, {}", id, proprietaireDTO);
        if (proprietaireDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, proprietaireDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return proprietaireRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return proprietaireService
                    .update(proprietaireDTO)
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(result ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                            .body(result)
                    );
            });
    }

    /**
     * {@code PATCH  /proprietaires/:id} : Partial updates given fields of an existing proprietaire, field will ignore if it is null
     *
     * @param id the id of the proprietaireDTO to save.
     * @param proprietaireDTO the proprietaireDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated proprietaireDTO,
     * or with status {@code 400 (Bad Request)} if the proprietaireDTO is not valid,
     * or with status {@code 404 (Not Found)} if the proprietaireDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the proprietaireDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<ProprietaireDTO>> partialUpdateProprietaire(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ProprietaireDTO proprietaireDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Proprietaire partially : {}, {}", id, proprietaireDTO);
        if (proprietaireDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, proprietaireDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return proprietaireRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<ProprietaireDTO> result = proprietaireService.partialUpdate(proprietaireDTO);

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
     * {@code GET  /proprietaires} : get all the proprietaires.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of proprietaires in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<ProprietaireDTO>>> getAllProprietaires(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of Proprietaires");
        return proprietaireService
            .countAll()
            .zipWith(proprietaireService.findAll(pageable).collectList())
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
     * {@code GET  /proprietaires/:id} : get the "id" proprietaire.
     *
     * @param id the id of the proprietaireDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the proprietaireDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ProprietaireDTO>> getProprietaire(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Proprietaire : {}", id);
        Mono<ProprietaireDTO> proprietaireDTO = proprietaireService.findOne(id);
        return ResponseUtil.wrapOrNotFound(proprietaireDTO);
    }

    /**
     * {@code DELETE  /proprietaires/:id} : delete the "id" proprietaire.
     *
     * @param id the id of the proprietaireDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteProprietaire(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Proprietaire : {}", id);
        return proprietaireService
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
