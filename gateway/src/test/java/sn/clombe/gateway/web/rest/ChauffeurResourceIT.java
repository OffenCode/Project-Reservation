package sn.clombe.gateway.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;
import static sn.clombe.gateway.domain.ChauffeurAsserts.*;
import static sn.clombe.gateway.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.ZoneId;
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
import sn.clombe.gateway.domain.Chauffeur;
import sn.clombe.gateway.domain.Proprietaire;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.repository.ChauffeurRepository;
import sn.clombe.gateway.repository.EntityManager;
import sn.clombe.gateway.repository.UserRepository;
import sn.clombe.gateway.service.ChauffeurService;
import sn.clombe.gateway.service.dto.ChauffeurDTO;
import sn.clombe.gateway.service.mapper.ChauffeurMapper;

/**
 * Integration tests for the {@link ChauffeurResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class ChauffeurResourceIT {

    private static final String DEFAULT_NUMERO_PERMIS = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO_PERMIS = "BBBBBBBBBB";

    private static final String DEFAULT_ADRESSE = "AAAAAAAAAA";
    private static final String UPDATED_ADRESSE = "BBBBBBBBBB";

    private static final String DEFAULT_TELEPHONE = "AAAAAAAAAA";
    private static final String UPDATED_TELEPHONE = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_NAISSANCE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_NAISSANCE = LocalDate.now(ZoneId.systemDefault());

    private static final String ENTITY_API_URL = "/api/chauffeurs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ChauffeurRepository chauffeurRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ChauffeurRepository chauffeurRepositoryMock;

    @Autowired
    private ChauffeurMapper chauffeurMapper;

    @Mock
    private ChauffeurService chauffeurServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Chauffeur chauffeur;

    private Chauffeur insertedChauffeur;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Chauffeur createEntity(EntityManager em) {
        Chauffeur chauffeur = new Chauffeur()
            .numeroPermis(DEFAULT_NUMERO_PERMIS)
            .adresse(DEFAULT_ADRESSE)
            .telephone(DEFAULT_TELEPHONE)
            .dateNaissance(DEFAULT_DATE_NAISSANCE);
        // Add required entity
        User user = em.insert(UserResourceIT.createEntity()).block();
        chauffeur.setUser(user);
        // Add required entity
        Proprietaire proprietaire;
        proprietaire = em.insert(ProprietaireResourceIT.createEntity(em)).block();
        chauffeur.setProprietaire(proprietaire);
        return chauffeur;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Chauffeur createUpdatedEntity(EntityManager em) {
        Chauffeur updatedChauffeur = new Chauffeur()
            .numeroPermis(UPDATED_NUMERO_PERMIS)
            .adresse(UPDATED_ADRESSE)
            .telephone(UPDATED_TELEPHONE)
            .dateNaissance(UPDATED_DATE_NAISSANCE);
        // Add required entity
        User user = em.insert(UserResourceIT.createEntity()).block();
        updatedChauffeur.setUser(user);
        // Add required entity
        Proprietaire proprietaire;
        proprietaire = em.insert(ProprietaireResourceIT.createUpdatedEntity(em)).block();
        updatedChauffeur.setProprietaire(proprietaire);
        return updatedChauffeur;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Chauffeur.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
        UserResourceIT.deleteEntities(em);
        ProprietaireResourceIT.deleteEntities(em);
    }

    @BeforeEach
    void setupCsrf() {
        webTestClient = webTestClient.mutateWith(csrf());
    }

    @BeforeEach
    void initTest() {
        chauffeur = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedChauffeur != null) {
            chauffeurRepository.delete(insertedChauffeur).block();
            insertedChauffeur = null;
        }
        deleteEntities(em);
        userRepository.deleteAllUserAuthorities().block();
        userRepository.deleteAll().block();
    }

    @Test
    void createChauffeur() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);
        var returnedChauffeurDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ChauffeurDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Chauffeur in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedChauffeur = chauffeurMapper.toEntity(returnedChauffeurDTO);
        assertChauffeurUpdatableFieldsEquals(returnedChauffeur, getPersistedChauffeur(returnedChauffeur));

        insertedChauffeur = returnedChauffeur;
    }

    @Test
    void createChauffeurWithExistingId() throws Exception {
        // Create the Chauffeur with an existing ID
        chauffeur.setId(1L);
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkNumeroPermisIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        chauffeur.setNumeroPermis(null);

        // Create the Chauffeur, which fails.
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllChauffeurs() {
        // Initialize the database
        insertedChauffeur = chauffeurRepository.save(chauffeur).block();

        // Get all the chauffeurList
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
            .value(hasItem(chauffeur.getId().intValue()))
            .jsonPath("$.[*].numeroPermis")
            .value(hasItem(DEFAULT_NUMERO_PERMIS))
            .jsonPath("$.[*].adresse")
            .value(hasItem(DEFAULT_ADRESSE))
            .jsonPath("$.[*].telephone")
            .value(hasItem(DEFAULT_TELEPHONE))
            .jsonPath("$.[*].dateNaissance")
            .value(hasItem(DEFAULT_DATE_NAISSANCE.toString()));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllChauffeursWithEagerRelationshipsIsEnabled() {
        when(chauffeurServiceMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(chauffeurServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllChauffeursWithEagerRelationshipsIsNotEnabled() {
        when(chauffeurServiceMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(chauffeurRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getChauffeur() {
        // Initialize the database
        insertedChauffeur = chauffeurRepository.save(chauffeur).block();

        // Get the chauffeur
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, chauffeur.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(chauffeur.getId().intValue()))
            .jsonPath("$.numeroPermis")
            .value(is(DEFAULT_NUMERO_PERMIS))
            .jsonPath("$.adresse")
            .value(is(DEFAULT_ADRESSE))
            .jsonPath("$.telephone")
            .value(is(DEFAULT_TELEPHONE))
            .jsonPath("$.dateNaissance")
            .value(is(DEFAULT_DATE_NAISSANCE.toString()));
    }

    @Test
    void getNonExistingChauffeur() {
        // Get the chauffeur
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingChauffeur() throws Exception {
        // Initialize the database
        insertedChauffeur = chauffeurRepository.save(chauffeur).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chauffeur
        Chauffeur updatedChauffeur = chauffeurRepository.findById(chauffeur.getId()).block();
        updatedChauffeur
            .numeroPermis(UPDATED_NUMERO_PERMIS)
            .adresse(UPDATED_ADRESSE)
            .telephone(UPDATED_TELEPHONE)
            .dateNaissance(UPDATED_DATE_NAISSANCE);
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(updatedChauffeur);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, chauffeurDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedChauffeurToMatchAllProperties(updatedChauffeur);
    }

    @Test
    void putNonExistingChauffeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chauffeur.setId(longCount.incrementAndGet());

        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, chauffeurDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchChauffeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chauffeur.setId(longCount.incrementAndGet());

        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamChauffeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chauffeur.setId(longCount.incrementAndGet());

        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateChauffeurWithPatch() throws Exception {
        // Initialize the database
        insertedChauffeur = chauffeurRepository.save(chauffeur).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chauffeur using partial update
        Chauffeur partialUpdatedChauffeur = new Chauffeur();
        partialUpdatedChauffeur.setId(chauffeur.getId());

        partialUpdatedChauffeur.numeroPermis(UPDATED_NUMERO_PERMIS).telephone(UPDATED_TELEPHONE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedChauffeur.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedChauffeur))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Chauffeur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChauffeurUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedChauffeur, chauffeur),
            getPersistedChauffeur(chauffeur)
        );
    }

    @Test
    void fullUpdateChauffeurWithPatch() throws Exception {
        // Initialize the database
        insertedChauffeur = chauffeurRepository.save(chauffeur).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the chauffeur using partial update
        Chauffeur partialUpdatedChauffeur = new Chauffeur();
        partialUpdatedChauffeur.setId(chauffeur.getId());

        partialUpdatedChauffeur
            .numeroPermis(UPDATED_NUMERO_PERMIS)
            .adresse(UPDATED_ADRESSE)
            .telephone(UPDATED_TELEPHONE)
            .dateNaissance(UPDATED_DATE_NAISSANCE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedChauffeur.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedChauffeur))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Chauffeur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChauffeurUpdatableFieldsEquals(partialUpdatedChauffeur, getPersistedChauffeur(partialUpdatedChauffeur));
    }

    @Test
    void patchNonExistingChauffeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chauffeur.setId(longCount.incrementAndGet());

        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, chauffeurDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchChauffeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chauffeur.setId(longCount.incrementAndGet());

        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamChauffeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        chauffeur.setId(longCount.incrementAndGet());

        // Create the Chauffeur
        ChauffeurDTO chauffeurDTO = chauffeurMapper.toDto(chauffeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(chauffeurDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Chauffeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteChauffeur() {
        // Initialize the database
        insertedChauffeur = chauffeurRepository.save(chauffeur).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the chauffeur
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, chauffeur.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return chauffeurRepository.count().block();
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

    protected Chauffeur getPersistedChauffeur(Chauffeur chauffeur) {
        return chauffeurRepository.findById(chauffeur.getId()).block();
    }

    protected void assertPersistedChauffeurToMatchAllProperties(Chauffeur expectedChauffeur) {
        // Test fails because reactive api returns an empty object instead of null
        // assertChauffeurAllPropertiesEquals(expectedChauffeur, getPersistedChauffeur(expectedChauffeur));
        assertChauffeurUpdatableFieldsEquals(expectedChauffeur, getPersistedChauffeur(expectedChauffeur));
    }

    protected void assertPersistedChauffeurToMatchUpdatableProperties(Chauffeur expectedChauffeur) {
        // Test fails because reactive api returns an empty object instead of null
        // assertChauffeurAllUpdatablePropertiesEquals(expectedChauffeur, getPersistedChauffeur(expectedChauffeur));
        assertChauffeurUpdatableFieldsEquals(expectedChauffeur, getPersistedChauffeur(expectedChauffeur));
    }
}
