package sn.clombe.gateway.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;
import static sn.clombe.gateway.domain.ProprietaireAsserts.*;
import static sn.clombe.gateway.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import sn.clombe.gateway.IntegrationTest;
import sn.clombe.gateway.domain.Proprietaire;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.repository.EntityManager;
import sn.clombe.gateway.repository.ProprietaireRepository;
import sn.clombe.gateway.repository.UserRepository;
import sn.clombe.gateway.service.ProprietaireService;
import sn.clombe.gateway.service.dto.ProprietaireDTO;
import sn.clombe.gateway.service.mapper.ProprietaireMapper;

/**
 * Integration tests for the {@link ProprietaireResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class ProprietaireResourceIT {

    private static final String DEFAULT_NINEA = "AAAAAAAAAA";
    private static final String UPDATED_NINEA = "BBBBBBBBBB";

    private static final String DEFAULT_ADRESSE = "AAAAAAAAAA";
    private static final String UPDATED_ADRESSE = "BBBBBBBBBB";

    private static final String DEFAULT_TELEPHONE = "AAAAAAAAAA";
    private static final String UPDATED_TELEPHONE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/proprietaires";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ProprietaireRepository proprietaireRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ProprietaireRepository proprietaireRepositoryMock;

    @Autowired
    private ProprietaireMapper proprietaireMapper;

    @Mock
    private ProprietaireService proprietaireServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Proprietaire proprietaire;

    private Proprietaire insertedProprietaire;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Proprietaire createEntity(EntityManager em) {
        Proprietaire proprietaire = new Proprietaire().ninea(DEFAULT_NINEA).adresse(DEFAULT_ADRESSE).telephone(DEFAULT_TELEPHONE);
        // Add required entity
        User user = em.insert(UserResourceIT.createEntity()).block();
        proprietaire.setUser(user);
        return proprietaire;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Proprietaire createUpdatedEntity(EntityManager em) {
        Proprietaire updatedProprietaire = new Proprietaire().ninea(UPDATED_NINEA).adresse(UPDATED_ADRESSE).telephone(UPDATED_TELEPHONE);
        // Add required entity
        User user = em.insert(UserResourceIT.createEntity()).block();
        updatedProprietaire.setUser(user);
        return updatedProprietaire;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Proprietaire.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
        UserResourceIT.deleteEntities(em);
    }

    @BeforeEach
    void setupCsrf() {
        webTestClient = webTestClient.mutateWith(csrf());
    }

    @BeforeEach
    void initTest() {
        proprietaire = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedProprietaire != null) {
            proprietaireRepository.delete(insertedProprietaire).block();
            insertedProprietaire = null;
        }
        deleteEntities(em);
        userRepository.deleteAllUserAuthorities().block();
        userRepository.deleteAll().block();
    }

    @Test
    void createProprietaire() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);
        var returnedProprietaireDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ProprietaireDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Proprietaire in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedProprietaire = proprietaireMapper.toEntity(returnedProprietaireDTO);
        assertProprietaireUpdatableFieldsEquals(returnedProprietaire, getPersistedProprietaire(returnedProprietaire));

        insertedProprietaire = returnedProprietaire;
    }

    @Test
    void createProprietaireWithExistingId() throws Exception {
        // Create the Proprietaire with an existing ID
        proprietaire.setId(1L);
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkNineaIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        proprietaire.setNinea(null);

        // Create the Proprietaire, which fails.
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllProprietaires() {
        // Initialize the database
        insertedProprietaire = proprietaireRepository.save(proprietaire).block();

        // Get all the proprietaireList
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
            .value(hasItem(proprietaire.getId().intValue()))
            .jsonPath("$.[*].ninea")
            .value(hasItem(DEFAULT_NINEA))
            .jsonPath("$.[*].adresse")
            .value(hasItem(DEFAULT_ADRESSE))
            .jsonPath("$.[*].telephone")
            .value(hasItem(DEFAULT_TELEPHONE));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProprietairesWithEagerRelationshipsIsEnabled() {
        when(proprietaireServiceMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(proprietaireServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProprietairesWithEagerRelationshipsIsNotEnabled() {
        when(proprietaireServiceMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(proprietaireRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getProprietaire() {
        // Initialize the database
        insertedProprietaire = proprietaireRepository.save(proprietaire).block();

        // Get the proprietaire
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, proprietaire.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(proprietaire.getId().intValue()))
            .jsonPath("$.ninea")
            .value(is(DEFAULT_NINEA))
            .jsonPath("$.adresse")
            .value(is(DEFAULT_ADRESSE))
            .jsonPath("$.telephone")
            .value(is(DEFAULT_TELEPHONE));
    }

    @Test
    void getNonExistingProprietaire() {
        // Get the proprietaire
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingProprietaire() throws Exception {
        // Initialize the database
        insertedProprietaire = proprietaireRepository.save(proprietaire).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the proprietaire
        Proprietaire updatedProprietaire = proprietaireRepository.findById(proprietaire.getId()).block();
        updatedProprietaire.ninea(UPDATED_NINEA).adresse(UPDATED_ADRESSE).telephone(UPDATED_TELEPHONE);
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(updatedProprietaire);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, proprietaireDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProprietaireToMatchAllProperties(updatedProprietaire);
    }

    @Test
    void putNonExistingProprietaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        proprietaire.setId(longCount.incrementAndGet());

        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, proprietaireDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchProprietaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        proprietaire.setId(longCount.incrementAndGet());

        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamProprietaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        proprietaire.setId(longCount.incrementAndGet());

        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateProprietaireWithPatch() throws Exception {
        // Initialize the database
        insertedProprietaire = proprietaireRepository.save(proprietaire).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the proprietaire using partial update
        Proprietaire partialUpdatedProprietaire = new Proprietaire();
        partialUpdatedProprietaire.setId(proprietaire.getId());

        partialUpdatedProprietaire.telephone(UPDATED_TELEPHONE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedProprietaire.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedProprietaire))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Proprietaire in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProprietaireUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedProprietaire, proprietaire),
            getPersistedProprietaire(proprietaire)
        );
    }

    @Test
    void fullUpdateProprietaireWithPatch() throws Exception {
        // Initialize the database
        insertedProprietaire = proprietaireRepository.save(proprietaire).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the proprietaire using partial update
        Proprietaire partialUpdatedProprietaire = new Proprietaire();
        partialUpdatedProprietaire.setId(proprietaire.getId());

        partialUpdatedProprietaire.ninea(UPDATED_NINEA).adresse(UPDATED_ADRESSE).telephone(UPDATED_TELEPHONE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedProprietaire.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedProprietaire))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Proprietaire in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProprietaireUpdatableFieldsEquals(partialUpdatedProprietaire, getPersistedProprietaire(partialUpdatedProprietaire));
    }

    @Test
    void patchNonExistingProprietaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        proprietaire.setId(longCount.incrementAndGet());

        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, proprietaireDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchProprietaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        proprietaire.setId(longCount.incrementAndGet());

        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamProprietaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        proprietaire.setId(longCount.incrementAndGet());

        // Create the Proprietaire
        ProprietaireDTO proprietaireDTO = proprietaireMapper.toDto(proprietaire);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(proprietaireDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Proprietaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteProprietaire() {
        // Initialize the database
        insertedProprietaire = proprietaireRepository.save(proprietaire).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the proprietaire
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, proprietaire.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return proprietaireRepository.count().block();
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

    protected Proprietaire getPersistedProprietaire(Proprietaire proprietaire) {
        return proprietaireRepository.findById(proprietaire.getId()).block();
    }

    protected void assertPersistedProprietaireToMatchAllProperties(Proprietaire expectedProprietaire) {
        // Test fails because reactive api returns an empty object instead of null
        // assertProprietaireAllPropertiesEquals(expectedProprietaire, getPersistedProprietaire(expectedProprietaire));
        assertProprietaireUpdatableFieldsEquals(expectedProprietaire, getPersistedProprietaire(expectedProprietaire));
    }

    protected void assertPersistedProprietaireToMatchUpdatableProperties(Proprietaire expectedProprietaire) {
        // Test fails because reactive api returns an empty object instead of null
        // assertProprietaireAllUpdatablePropertiesEquals(expectedProprietaire, getPersistedProprietaire(expectedProprietaire));
        assertProprietaireUpdatableFieldsEquals(expectedProprietaire, getPersistedProprietaire(expectedProprietaire));
    }
}
