package sn.clombe.vehicule.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.clombe.vehicule.domain.CamionAsserts.*;
import static sn.clombe.vehicule.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.clombe.vehicule.IntegrationTest;
import sn.clombe.vehicule.domain.Camion;
import sn.clombe.vehicule.domain.Vehicule;
import sn.clombe.vehicule.domain.enumeration.TypeCamion;
import sn.clombe.vehicule.repository.CamionRepository;
import sn.clombe.vehicule.service.dto.CamionDTO;
import sn.clombe.vehicule.service.mapper.CamionMapper;

/**
 * Integration tests for the {@link CamionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CamionResourceIT {

    private static final Integer DEFAULT_NB_ESSIEUX = 1;
    private static final Integer UPDATED_NB_ESSIEUX = 2;

    private static final Integer DEFAULT_LONGUEUR = 1;
    private static final Integer UPDATED_LONGUEUR = 2;

    private static final Integer DEFAULT_HAUTEUR = 1;
    private static final Integer UPDATED_HAUTEUR = 2;

    private static final TypeCamion DEFAULT_TYPE = TypeCamion.PLATEAU;
    private static final TypeCamion UPDATED_TYPE = TypeCamion.REMORQUE;

    private static final String ENTITY_API_URL = "/api/camions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CamionRepository camionRepository;

    @Autowired
    private CamionMapper camionMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCamionMockMvc;

    private Camion camion;

    private Camion insertedCamion;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Camion createEntity(EntityManager em) {
        Camion camion = new Camion().nbEssieux(DEFAULT_NB_ESSIEUX).longueur(DEFAULT_LONGUEUR).hauteur(DEFAULT_HAUTEUR).type(DEFAULT_TYPE);
        // Add required entity
        Vehicule vehicule;
        if (TestUtil.findAll(em, Vehicule.class).isEmpty()) {
            vehicule = VehiculeResourceIT.createEntity();
            em.persist(vehicule);
            em.flush();
        } else {
            vehicule = TestUtil.findAll(em, Vehicule.class).get(0);
        }
        camion.setVehicule(vehicule);
        return camion;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Camion createUpdatedEntity(EntityManager em) {
        Camion updatedCamion = new Camion()
            .nbEssieux(UPDATED_NB_ESSIEUX)
            .longueur(UPDATED_LONGUEUR)
            .hauteur(UPDATED_HAUTEUR)
            .type(UPDATED_TYPE);
        // Add required entity
        Vehicule vehicule;
        if (TestUtil.findAll(em, Vehicule.class).isEmpty()) {
            vehicule = VehiculeResourceIT.createUpdatedEntity();
            em.persist(vehicule);
            em.flush();
        } else {
            vehicule = TestUtil.findAll(em, Vehicule.class).get(0);
        }
        updatedCamion.setVehicule(vehicule);
        return updatedCamion;
    }

    @BeforeEach
    void initTest() {
        camion = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCamion != null) {
            camionRepository.delete(insertedCamion);
            insertedCamion = null;
        }
    }

    @Test
    @Transactional
    void createCamion() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);
        var returnedCamionDTO = om.readValue(
            restCamionMockMvc
                .perform(post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(camionDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CamionDTO.class
        );

        // Validate the Camion in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCamion = camionMapper.toEntity(returnedCamionDTO);
        assertCamionUpdatableFieldsEquals(returnedCamion, getPersistedCamion(returnedCamion));

        insertedCamion = returnedCamion;
    }

    @Test
    @Transactional
    void createCamionWithExistingId() throws Exception {
        // Create the Camion with an existing ID
        camion.setId(1L);
        CamionDTO camionDTO = camionMapper.toDto(camion);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCamionMockMvc
            .perform(post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(camionDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllCamions() throws Exception {
        // Initialize the database
        insertedCamion = camionRepository.saveAndFlush(camion);

        // Get all the camionList
        restCamionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(camion.getId().intValue())))
            .andExpect(jsonPath("$.[*].nbEssieux").value(hasItem(DEFAULT_NB_ESSIEUX)))
            .andExpect(jsonPath("$.[*].longueur").value(hasItem(DEFAULT_LONGUEUR)))
            .andExpect(jsonPath("$.[*].hauteur").value(hasItem(DEFAULT_HAUTEUR)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())));
    }

    @Test
    @Transactional
    void getCamion() throws Exception {
        // Initialize the database
        insertedCamion = camionRepository.saveAndFlush(camion);

        // Get the camion
        restCamionMockMvc
            .perform(get(ENTITY_API_URL_ID, camion.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(camion.getId().intValue()))
            .andExpect(jsonPath("$.nbEssieux").value(DEFAULT_NB_ESSIEUX))
            .andExpect(jsonPath("$.longueur").value(DEFAULT_LONGUEUR))
            .andExpect(jsonPath("$.hauteur").value(DEFAULT_HAUTEUR))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingCamion() throws Exception {
        // Get the camion
        restCamionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCamion() throws Exception {
        // Initialize the database
        insertedCamion = camionRepository.saveAndFlush(camion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the camion
        Camion updatedCamion = camionRepository.findById(camion.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCamion are not directly saved in db
        em.detach(updatedCamion);
        updatedCamion.nbEssieux(UPDATED_NB_ESSIEUX).longueur(UPDATED_LONGUEUR).hauteur(UPDATED_HAUTEUR).type(UPDATED_TYPE);
        CamionDTO camionDTO = camionMapper.toDto(updatedCamion);

        restCamionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, camionDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(camionDTO))
            )
            .andExpect(status().isOk());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCamionToMatchAllProperties(updatedCamion);
    }

    @Test
    @Transactional
    void putNonExistingCamion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        camion.setId(longCount.incrementAndGet());

        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCamionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, camionDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(camionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCamion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        camion.setId(longCount.incrementAndGet());

        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCamionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(camionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCamion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        camion.setId(longCount.incrementAndGet());

        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCamionMockMvc
            .perform(put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(camionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCamionWithPatch() throws Exception {
        // Initialize the database
        insertedCamion = camionRepository.saveAndFlush(camion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the camion using partial update
        Camion partialUpdatedCamion = new Camion();
        partialUpdatedCamion.setId(camion.getId());

        partialUpdatedCamion.nbEssieux(UPDATED_NB_ESSIEUX);

        restCamionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCamion.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCamion))
            )
            .andExpect(status().isOk());

        // Validate the Camion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCamionUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedCamion, camion), getPersistedCamion(camion));
    }

    @Test
    @Transactional
    void fullUpdateCamionWithPatch() throws Exception {
        // Initialize the database
        insertedCamion = camionRepository.saveAndFlush(camion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the camion using partial update
        Camion partialUpdatedCamion = new Camion();
        partialUpdatedCamion.setId(camion.getId());

        partialUpdatedCamion.nbEssieux(UPDATED_NB_ESSIEUX).longueur(UPDATED_LONGUEUR).hauteur(UPDATED_HAUTEUR).type(UPDATED_TYPE);

        restCamionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCamion.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCamion))
            )
            .andExpect(status().isOk());

        // Validate the Camion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCamionUpdatableFieldsEquals(partialUpdatedCamion, getPersistedCamion(partialUpdatedCamion));
    }

    @Test
    @Transactional
    void patchNonExistingCamion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        camion.setId(longCount.incrementAndGet());

        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCamionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, camionDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(camionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCamion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        camion.setId(longCount.incrementAndGet());

        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCamionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(camionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCamion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        camion.setId(longCount.incrementAndGet());

        // Create the Camion
        CamionDTO camionDTO = camionMapper.toDto(camion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCamionMockMvc
            .perform(
                patch(ENTITY_API_URL).with(csrf()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(camionDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the Camion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCamion() throws Exception {
        // Initialize the database
        insertedCamion = camionRepository.saveAndFlush(camion);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the camion
        restCamionMockMvc
            .perform(delete(ENTITY_API_URL_ID, camion.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return camionRepository.count();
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

    protected Camion getPersistedCamion(Camion camion) {
        return camionRepository.findById(camion.getId()).orElseThrow();
    }

    protected void assertPersistedCamionToMatchAllProperties(Camion expectedCamion) {
        assertCamionAllPropertiesEquals(expectedCamion, getPersistedCamion(expectedCamion));
    }

    protected void assertPersistedCamionToMatchUpdatableProperties(Camion expectedCamion) {
        assertCamionAllUpdatablePropertiesEquals(expectedCamion, getPersistedCamion(expectedCamion));
    }
}
