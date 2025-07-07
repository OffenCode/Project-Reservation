package sn.clombe.gateway.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;
import static sn.clombe.gateway.domain.AdminAsserts.*;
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
import sn.clombe.gateway.domain.Admin;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.repository.AdminRepository;
import sn.clombe.gateway.repository.EntityManager;
import sn.clombe.gateway.repository.UserRepository;
import sn.clombe.gateway.service.AdminService;
import sn.clombe.gateway.service.dto.AdminDTO;
import sn.clombe.gateway.service.mapper.AdminMapper;

/**
 * Integration tests for the {@link AdminResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class AdminResourceIT {

    private static final String DEFAULT_ORGANISATION = "AAAAAAAAAA";
    private static final String UPDATED_ORGANISATION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/admins";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private AdminRepository adminRepositoryMock;

    @Autowired
    private AdminMapper adminMapper;

    @Mock
    private AdminService adminServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Admin admin;

    private Admin insertedAdmin;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Admin createEntity(EntityManager em) {
        Admin admin = new Admin().organisation(DEFAULT_ORGANISATION);
        // Add required entity
        User user = em.insert(UserResourceIT.createEntity()).block();
        admin.setUser(user);
        return admin;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Admin createUpdatedEntity(EntityManager em) {
        Admin updatedAdmin = new Admin().organisation(UPDATED_ORGANISATION);
        // Add required entity
        User user = em.insert(UserResourceIT.createEntity()).block();
        updatedAdmin.setUser(user);
        return updatedAdmin;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Admin.class).block();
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
        admin = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedAdmin != null) {
            adminRepository.delete(insertedAdmin).block();
            insertedAdmin = null;
        }
        deleteEntities(em);
        userRepository.deleteAllUserAuthorities().block();
        userRepository.deleteAll().block();
    }

    @Test
    void createAdmin() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);
        var returnedAdminDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(AdminDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Admin in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAdmin = adminMapper.toEntity(returnedAdminDTO);
        assertAdminUpdatableFieldsEquals(returnedAdmin, getPersistedAdmin(returnedAdmin));

        insertedAdmin = returnedAdmin;
    }

    @Test
    void createAdminWithExistingId() throws Exception {
        // Create the Admin with an existing ID
        admin.setId(1L);
        AdminDTO adminDTO = adminMapper.toDto(admin);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void getAllAdmins() {
        // Initialize the database
        insertedAdmin = adminRepository.save(admin).block();

        // Get all the adminList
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
            .value(hasItem(admin.getId().intValue()))
            .jsonPath("$.[*].organisation")
            .value(hasItem(DEFAULT_ORGANISATION));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAdminsWithEagerRelationshipsIsEnabled() {
        when(adminServiceMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(adminServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAdminsWithEagerRelationshipsIsNotEnabled() {
        when(adminServiceMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(adminRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getAdmin() {
        // Initialize the database
        insertedAdmin = adminRepository.save(admin).block();

        // Get the admin
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, admin.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(admin.getId().intValue()))
            .jsonPath("$.organisation")
            .value(is(DEFAULT_ORGANISATION));
    }

    @Test
    void getNonExistingAdmin() {
        // Get the admin
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingAdmin() throws Exception {
        // Initialize the database
        insertedAdmin = adminRepository.save(admin).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the admin
        Admin updatedAdmin = adminRepository.findById(admin.getId()).block();
        updatedAdmin.organisation(UPDATED_ORGANISATION);
        AdminDTO adminDTO = adminMapper.toDto(updatedAdmin);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, adminDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAdminToMatchAllProperties(updatedAdmin);
    }

    @Test
    void putNonExistingAdmin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        admin.setId(longCount.incrementAndGet());

        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, adminDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchAdmin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        admin.setId(longCount.incrementAndGet());

        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamAdmin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        admin.setId(longCount.incrementAndGet());

        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateAdminWithPatch() throws Exception {
        // Initialize the database
        insertedAdmin = adminRepository.save(admin).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the admin using partial update
        Admin partialUpdatedAdmin = new Admin();
        partialUpdatedAdmin.setId(admin.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAdmin.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedAdmin))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Admin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAdminUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAdmin, admin), getPersistedAdmin(admin));
    }

    @Test
    void fullUpdateAdminWithPatch() throws Exception {
        // Initialize the database
        insertedAdmin = adminRepository.save(admin).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the admin using partial update
        Admin partialUpdatedAdmin = new Admin();
        partialUpdatedAdmin.setId(admin.getId());

        partialUpdatedAdmin.organisation(UPDATED_ORGANISATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAdmin.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedAdmin))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Admin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAdminUpdatableFieldsEquals(partialUpdatedAdmin, getPersistedAdmin(partialUpdatedAdmin));
    }

    @Test
    void patchNonExistingAdmin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        admin.setId(longCount.incrementAndGet());

        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, adminDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchAdmin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        admin.setId(longCount.incrementAndGet());

        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamAdmin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        admin.setId(longCount.incrementAndGet());

        // Create the Admin
        AdminDTO adminDTO = adminMapper.toDto(admin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(adminDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Admin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteAdmin() {
        // Initialize the database
        insertedAdmin = adminRepository.save(admin).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the admin
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, admin.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return adminRepository.count().block();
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

    protected Admin getPersistedAdmin(Admin admin) {
        return adminRepository.findById(admin.getId()).block();
    }

    protected void assertPersistedAdminToMatchAllProperties(Admin expectedAdmin) {
        // Test fails because reactive api returns an empty object instead of null
        // assertAdminAllPropertiesEquals(expectedAdmin, getPersistedAdmin(expectedAdmin));
        assertAdminUpdatableFieldsEquals(expectedAdmin, getPersistedAdmin(expectedAdmin));
    }

    protected void assertPersistedAdminToMatchUpdatableProperties(Admin expectedAdmin) {
        // Test fails because reactive api returns an empty object instead of null
        // assertAdminAllUpdatablePropertiesEquals(expectedAdmin, getPersistedAdmin(expectedAdmin));
        assertAdminUpdatableFieldsEquals(expectedAdmin, getPersistedAdmin(expectedAdmin));
    }
}
