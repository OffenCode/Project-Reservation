package sn.clombe.gateway.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;
import static sn.clombe.gateway.domain.CoordonneesAsserts.*;
import static sn.clombe.gateway.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import sn.clombe.gateway.IntegrationTest;
import sn.clombe.gateway.domain.Coordonnees;
import sn.clombe.gateway.repository.CoordonneesRepository;
import sn.clombe.gateway.repository.EntityManager;
import sn.clombe.gateway.service.dto.CoordonneesDTO;
import sn.clombe.gateway.service.mapper.CoordonneesMapper;

/**
 * Integration tests for the {@link CoordonneesResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class CoordonneesResourceIT {

    private static final Double DEFAULT_LATITUDE = 1D;
    private static final Double UPDATED_LATITUDE = 2D;

    private static final Double DEFAULT_LONGITUDE = 1D;
    private static final Double UPDATED_LONGITUDE = 2D;

    private static final Instant DEFAULT_TIMESTAMP = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TIMESTAMP = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/coordonnees";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CoordonneesRepository coordonneesRepository;

    @Autowired
    private CoordonneesMapper coordonneesMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Coordonnees coordonnees;

    private Coordonnees insertedCoordonnees;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Coordonnees createEntity() {
        return new Coordonnees().latitude(DEFAULT_LATITUDE).longitude(DEFAULT_LONGITUDE).timestamp(DEFAULT_TIMESTAMP);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Coordonnees createUpdatedEntity() {
        return new Coordonnees().latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE).timestamp(UPDATED_TIMESTAMP);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Coordonnees.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void setupCsrf() {
        webTestClient = webTestClient.mutateWith(csrf());
    }

    @BeforeEach
    void initTest() {
        coordonnees = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCoordonnees != null) {
            coordonneesRepository.delete(insertedCoordonnees).block();
            insertedCoordonnees = null;
        }
        deleteEntities(em);
    }

    @Test
    void createCoordonnees() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);
        var returnedCoordonneesDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(CoordonneesDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Coordonnees in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCoordonnees = coordonneesMapper.toEntity(returnedCoordonneesDTO);
        assertCoordonneesUpdatableFieldsEquals(returnedCoordonnees, getPersistedCoordonnees(returnedCoordonnees));

        insertedCoordonnees = returnedCoordonnees;
    }

    @Test
    void createCoordonneesWithExistingId() throws Exception {
        // Create the Coordonnees with an existing ID
        coordonnees.setId(1L);
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllCoordonnees() {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.save(coordonnees).block();

        // Get all the coordonneesList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(coordonnees.getId().intValue()))
            .jsonPath("$.[*].latitude")
            .value(hasItem(DEFAULT_LATITUDE))
            .jsonPath("$.[*].longitude")
            .value(hasItem(DEFAULT_LONGITUDE))
            .jsonPath("$.[*].timestamp")
            .value(hasItem(DEFAULT_TIMESTAMP.toString()));
    }

    @Test
    void getCoordonnees() {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.save(coordonnees).block();

        // Get the coordonnees
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, coordonnees.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(coordonnees.getId().intValue()))
            .jsonPath("$.latitude")
            .value(is(DEFAULT_LATITUDE))
            .jsonPath("$.longitude")
            .value(is(DEFAULT_LONGITUDE))
            .jsonPath("$.timestamp")
            .value(is(DEFAULT_TIMESTAMP.toString()));
    }

    @Test
    void getNonExistingCoordonnees() {
        // Get the coordonnees
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingCoordonnees() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.save(coordonnees).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the coordonnees
        Coordonnees updatedCoordonnees = coordonneesRepository.findById(coordonnees.getId()).block();
        updatedCoordonnees.latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE).timestamp(UPDATED_TIMESTAMP);
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(updatedCoordonnees);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, coordonneesDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCoordonneesToMatchAllProperties(updatedCoordonnees);
    }

    @Test
    void putNonExistingCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, coordonneesDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateCoordonneesWithPatch() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.save(coordonnees).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the coordonnees using partial update
        Coordonnees partialUpdatedCoordonnees = new Coordonnees();
        partialUpdatedCoordonnees.setId(coordonnees.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCoordonnees.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedCoordonnees))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Coordonnees in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCoordonneesUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCoordonnees, coordonnees),
            getPersistedCoordonnees(coordonnees)
        );
    }

    @Test
    void fullUpdateCoordonneesWithPatch() throws Exception {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.save(coordonnees).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the coordonnees using partial update
        Coordonnees partialUpdatedCoordonnees = new Coordonnees();
        partialUpdatedCoordonnees.setId(coordonnees.getId());

        partialUpdatedCoordonnees.latitude(UPDATED_LATITUDE).longitude(UPDATED_LONGITUDE).timestamp(UPDATED_TIMESTAMP);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCoordonnees.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedCoordonnees))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Coordonnees in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCoordonneesUpdatableFieldsEquals(partialUpdatedCoordonnees, getPersistedCoordonnees(partialUpdatedCoordonnees));
    }

    @Test
    void patchNonExistingCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, coordonneesDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamCoordonnees() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        coordonnees.setId(longCount.incrementAndGet());

        // Create the Coordonnees
        CoordonneesDTO coordonneesDTO = coordonneesMapper.toDto(coordonnees);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(coordonneesDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Coordonnees in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteCoordonnees() {
        // Initialize the database
        insertedCoordonnees = coordonneesRepository.save(coordonnees).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the coordonnees
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, coordonnees.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return coordonneesRepository.count().block();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Coordonnees getPersistedCoordonnees(Coordonnees coordonnees) {
        return coordonneesRepository.findById(coordonnees.getId()).block();
    }

    protected void assertPersistedCoordonneesToMatchAllProperties(Coordonnees expectedCoordonnees) {
        // Test fails because reactive api returns an empty object instead of null
        // assertCoordonneesAllPropertiesEquals(expectedCoordonnees, getPersistedCoordonnees(expectedCoordonnees));
        assertCoordonneesUpdatableFieldsEquals(expectedCoordonnees, getPersistedCoordonnees(expectedCoordonnees));
    }

    protected void assertPersistedCoordonneesToMatchUpdatableProperties(Coordonnees expectedCoordonnees) {
        // Test fails because reactive api returns an empty object instead of null
        // assertCoordonneesAllUpdatablePropertiesEquals(expectedCoordonnees, getPersistedCoordonnees(expectedCoordonnees));
        assertCoordonneesUpdatableFieldsEquals(expectedCoordonnees, getPersistedCoordonnees(expectedCoordonnees));
    }
}
